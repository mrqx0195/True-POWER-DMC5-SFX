package net.mrqx.slashblade.sfx.dmc5.client.music.audio;

import it.unimi.dsi.fastutil.floats.FloatConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicDefinition;

import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Decodes and caches OGG Vorbis battle music sources into interleaved 16-bit stereo PCM
 * for the currently active track, with low-priority background prefetching.
 */
public final class OggPcmCache implements PcmClipProvider {
    public static final OggPcmCache INSTANCE = new OggPcmCache();
    
    private static final String[] PREFETCH_BRANCH_ORDER = new String[]{
        "on", "lead", "lead2", "low", "high", "bridge", "riser", "outro"
    };
    
    private static final ExecutorService DECODE_EXECUTOR = Executors.newFixedThreadPool(2, runnable -> {
        Thread t = new Thread(runnable, "DMC5-BattleMusic-Decoder");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });
    public static final short[] EMPTY_SHORTS = new short[0];
    
    private final Map<ResourceLocation, CompletableFuture<short[]>> cache = new ConcurrentHashMap<>();
    private final AtomicInteger generation = new AtomicInteger(0);
    @Nullable
    private volatile ResourceLocation activeTrackId;
    private volatile int activeSampleRate = 48000;
    
    public synchronized void prepareTrack(ResourceLocation trackId, BattleMusicDefinition definition) {
        if (trackId.equals(this.activeTrackId) && (this.activeSampleRate == definition.sampleRate()) && !this.cache.isEmpty()) {
            return;
        }
        this.generation.incrementAndGet();
        this.cache.clear();
        this.activeTrackId = trackId;
        this.activeSampleRate = definition.sampleRate();
        int gen = this.generation.get();
        
        Set<ResourceLocation> orderedSources = collectOrderedSources(definition);
        for (ResourceLocation source : orderedSources) {
            this.ensureDecoding(source, definition.sampleRate(), gen);
        }
    }
    
    public synchronized void clear() {
        this.generation.incrementAndGet();
        this.cache.clear();
        this.activeTrackId = null;
    }
    
    @Nullable
    @Override
    public short[] getStereoPcm(ResourceLocation source) {
        int gen = this.generation.get();
        CompletableFuture<short[]> future = this.ensureDecoding(source, this.activeSampleRate, gen);
        try {
            return future.join();
        } catch (Exception e) {
            TruePowerDmc5Sfx.LOGGER.error("Failed awaiting decoded battle music clip {}", source, e);
            return null;
        }
    }
    
    private CompletableFuture<short[]> ensureDecoding(ResourceLocation source, int targetSampleRate, int expectedGen) {
        return this.cache.computeIfAbsent(source, key ->
            CompletableFuture.supplyAsync(() -> {
                if (this.generation.get() != expectedGen) {
                    return EMPTY_SHORTS;
                }
                return decodeResource(key, targetSampleRate);
            }, DECODE_EXECUTOR)
        );
    }
    
    private static Set<ResourceLocation> collectOrderedSources(BattleMusicDefinition def) {
        Set<ResourceLocation> sources = new LinkedHashSet<>();
        for (String branchKey : PREFETCH_BRANCH_ORDER) {
            def.getBranchTarget(branchKey).ifPresent(targetId -> {
                List<BattleMusicDefinition.PlaylistNode> nodes = def.playlists().get(targetId);
                if (nodes != null) {
                    for (BattleMusicDefinition.PlaylistNode node : nodes) {
                        if (!node.segment().isEmpty()) {
                            collectSegmentSources(def, node.segment(), sources);
                        }
                    }
                } else {
                    collectSegmentSources(def, targetId, sources);
                }
            });
        }
        // Any remaining segments not reached above
        for (String segId : def.segments().keySet()) {
            collectSegmentSources(def, segId, sources);
        }
        return sources;
    }
    
    private static void collectSegmentSources(BattleMusicDefinition def, String segId, Set<ResourceLocation> out) {
        BattleMusicDefinition.Segment seg = def.segments().get(segId);
        if (seg == null) {
            return;
        }
        for (BattleMusicDefinition.Track track : seg.tracks()) {
            for (BattleMusicDefinition.Clip clip : track.clips()) {
                out.add(clip.source());
            }
        }
    }
    
    private static short[] decodeResource(ResourceLocation source, int targetSampleRate) {
        ResourceLocation fileLoc = ResourceLocation.fromNamespaceAndPath(
            source.getNamespace(),
            "battle_music/" + source.getPath() + ".ogg"
        );
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
        Optional<Resource> resourceOpt = resourceManager.getResource(fileLoc);
        if (resourceOpt.isEmpty()) {
            TruePowerDmc5Sfx.LOGGER.warn("Missing battle music OGG resource: {}", fileLoc);
            return EMPTY_SHORTS;
        }
        try (InputStream raw = new BufferedInputStream(resourceOpt.get().open(), 32768)) {
            try (JOrbisAudioStream stream = new JOrbisAudioStream(raw)) {
                AudioFormat format = stream.getFormat();
                int channels = Math.max(1, format.getChannels());
                int srcRate = Math.max(1, Math.round(format.getSampleRate()));
                ShortPcmSink sink = new ShortPcmSink(channels == 1);
                //noinspection StatementWithEmptyBody
                while (stream.readChunk(sink)) {
                    // continue decoding
                }
                short[] stereo = sink.toArray();
                if (channels > 2) {
                    stereo = downmixToStereo(stereo, channels);
                }
                if ((srcRate != targetSampleRate) && (stereo.length >= 2)) {
                    stereo = resampleStereo(stereo, srcRate, targetSampleRate);
                }
                return stereo;
            }
        } catch (IOException e) {
            TruePowerDmc5Sfx.LOGGER.error("Failed to decode battle music OGG {}", fileLoc, e);
            return EMPTY_SHORTS;
        }
    }
    
    private static short[] downmixToStereo(short[] multi, int channels) {
        int frames = multi.length / channels;
        short[] stereo = new short[frames * 2];
        for (int i = 0; i < frames; i++) {
            int base = i * channels;
            stereo[i * 2] = multi[base];
            stereo[(i * 2) + 1] = multi[base + 1];
        }
        return stereo;
    }
    
    private static short[] resampleStereo(short[] src, int srcRate, int dstRate) {
        int srcFrames = src.length / 2;
        if (srcFrames <= 1) {
            return src;
        }
        int dstFrames = Math.max(1, (int) Math.round(((double) srcFrames * dstRate) / srcRate));
        short[] dst = new short[dstFrames * 2];
        double step = (double) srcRate / dstRate;
        for (int i = 0; i < dstFrames; i++) {
            double pos = i * step;
            int idx0 = Math.min((int) pos, srcFrames - 1);
            int idx1 = Math.min(idx0 + 1, srcFrames - 1);
            double frac = pos - idx0;
            double l = (src[idx0 * 2] * (1.0 - frac)) + (src[idx1 * 2] * frac);
            double r = (src[(idx0 * 2) + 1] * (1.0 - frac)) + (src[(idx1 * 2) + 1] * frac);
            dst[i * 2] = (short) Mth.clamp((int) Math.round(l), Short.MIN_VALUE, Short.MAX_VALUE);
            dst[(i * 2) + 1] = (short) Mth.clamp((int) Math.round(r), Short.MIN_VALUE, Short.MAX_VALUE);
        }
        return dst;
    }
    
    private static final class ShortPcmSink implements FloatConsumer {
        private final boolean duplicateMono;
        private short[] data = new short[65536];
        private int size = 0;
        
        ShortPcmSink(boolean duplicateMono) {
            this.duplicateMono = duplicateMono;
        }
        
        @Override
        public void accept(float sample) {
            int needed = this.duplicateMono ? 2 : 1;
            if ((this.size + needed) > this.data.length) {
                this.data = Arrays.copyOf(this.data, Math.max(this.data.length * 2, this.size + needed));
            }
            short s = (short) Mth.clamp(Math.round(sample * 32767.0F), Short.MIN_VALUE, Short.MAX_VALUE);
            this.data[this.size++] = s;
            if (this.duplicateMono) {
                this.data[this.size++] = s;
            }
        }
        
        short[] toArray() {
            return Arrays.copyOf(this.data, this.size);
        }
    }
}
