package net.mrqx.slashblade.sfx.dmc5.client.music.audio;

import net.minecraft.client.sounds.AudioStream;
import net.minecraft.util.Mth;
import net.mrqx.truepower.api.rank.client.StylishAudioSpectrumBus;

import javax.sound.sampled.AudioFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Low-latency streaming {@link AudioStream} backed by {@link DynamicBattleMusicMixer}.
 * Paired with {@code MixinChannel} and {@link BattleMusicStreamPump} to keep 4 x 80ms OpenAL buffers
 * (~320ms latency) fed in real time regardless of Minecraft's {@code /tick rate}.
 */
public final class BattleMusicAudioStream implements AudioStream {
    public static final int BUFFER_CHUNK_MS = 80;
    public static final int QUEUED_BUFFER_COUNT = 4;
    private static final int BYTES_PER_STEREO_FRAME = 4;
    private static final long PUMP_IN_FLIGHT_STALE_NS = 500_000_000L;
    
    private final DynamicBattleMusicMixer mixer;
    private final AudioFormat format;
    private final int chunkFrames;
    private final int bufferSizeBytes;
    private final float[] mixScratch;
    private final AtomicBoolean pumpInFlight = new AtomicBoolean(false);
    private volatile long pumpStartedNs = 0L;
    private volatile boolean closed = false;
    
    public BattleMusicAudioStream(DynamicBattleMusicMixer mixer) {
        this.mixer = mixer;
        int rate = mixer.getSampleRate();
        this.format = new AudioFormat((float) rate, 16, 2, true, false);
        this.chunkFrames = Math.max(480, (rate * BUFFER_CHUNK_MS) / 1000);
        this.bufferSizeBytes = this.chunkFrames * BYTES_PER_STEREO_FRAME;
        this.mixScratch = new float[this.chunkFrames * 2];
    }
    
    public DynamicBattleMusicMixer getMixer() {
        return this.mixer;
    }
    
    public int getBufferSizeBytes() {
        return this.bufferSizeBytes;
    }
    
    public int getQueuedBufferCount() {
        return QUEUED_BUFFER_COUNT;
    }
    
    public boolean isFinished() {
        return this.closed || this.mixer.isFinished();
    }
    
    public boolean tryBeginPump(long nowNs) {
        if (this.pumpInFlight.compareAndSet(false, true)) {
            this.pumpStartedNs = nowNs;
            return true;
        }
        // Safety valve if SoundEngineExecutor was flushed while a pump task was queued.
        if ((nowNs - this.pumpStartedNs) >= PUMP_IN_FLIGHT_STALE_NS) {
            this.pumpStartedNs = nowNs;
            return true;
        }
        return false;
    }
    
    public void endPump() {
        this.pumpInFlight.set(false);
    }
    
    @Override
    public AudioFormat getFormat() {
        return this.format;
    }
    
    @Override
    public ByteBuffer read(int size) {
        if (this.closed || this.mixer.isFinished()) {
            throw new IllegalStateException();
        }
        int reqFrames = Math.clamp(size / BYTES_PER_STEREO_FRAME, 1, this.chunkFrames);
        int rendered = this.mixer.render(this.mixScratch, reqFrames);
        if (rendered <= 0) {
            throw new IllegalStateException();
        }
        StylishAudioSpectrumBus.pushStereoPcm(this.mixScratch, rendered, this.mixer.getSampleRate(), BUFFER_CHUNK_MS * QUEUED_BUFFER_COUNT);
        ByteBuffer out = ByteBuffer.allocateDirect(rendered * BYTES_PER_STEREO_FRAME).order(ByteOrder.LITTLE_ENDIAN);
        int samples = rendered * 2;
        for (int i = 0; i < samples; i++) {
            short pcm = (short) Mth.clamp(Math.round(this.mixScratch[i] * 32767.0F), Short.MIN_VALUE, Short.MAX_VALUE);
            out.putShort(pcm);
        }
        out.flip();
        return out;
    }
    
    @Override
    public void close() {
        this.closed = true;
        this.pumpInFlight.set(false);
        this.mixer.stopImmediate();
        StylishAudioSpectrumBus.clear();
    }
}
