package net.mrqx.slashblade.sfx.dmc5.client.music.audio;

import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.client.music.RankConverter;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicDefinition;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicDefinition.*;

import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Real-time DMC5-style interactive battle music mixer operating in SlashBlade's
 * converted rank value domain.
 */
public final class DynamicBattleMusicMixer {
    private static final int INTERNAL_BLOCK = 480;
    private static final float INV_SHORT_MAX = 1.0F / 32768.0F;
    private static final float FADE_IN_RECOVERY_SECONDS = 0.25F;
    
    private final BattleMusicDefinition definition;
    private final PcmClipProvider pcmProvider;
    private final int sampleRate;
    private final Random rng;
    private final Map<String, List<ResolvedCurvePoint>> resolvedCurves;
    private final Map<String, String> previousRandomChoice = new HashMap<>();
    
    private long clock = 0L;
    private float currentRankLevel;
    private float targetRankLevel;
    private boolean riserEnabled;
    private boolean ending = false;
    private boolean entering = false;
    private boolean finished = false;
    
    // Master suppression fade-out (e.g., blacklist range or disabled)
    private boolean fadingOut = false;
    private float masterFadeGain = 1.0F;
    private float masterFadeStepPerFrame = 0.0F;
    
    @Nullable
    private Voice current;
    @Nullable
    private Voice follow;
    @Nullable
    private PendingTransition pending;
    @Nullable
    private Voice riser;
    @Nullable
    private Voice riserNext;
    @Nullable
    private Long riserStopAt;
    private final List<Voice> tails = new ArrayList<>();
    
    // Reusable scratch buffers to keep audio rendering allocation-free
    private final float[] trackScratch = new float[INTERNAL_BLOCK * 2];
    private final float[] envScratch = new float[INTERNAL_BLOCK];
    private final float[] clipEnvScratch = new float[INTERNAL_BLOCK];
    
    public DynamicBattleMusicMixer(
        BattleMusicDefinition definition,
        PcmClipProvider pcmProvider,
        boolean startInIntro,
        float initialRankLevel,
        boolean riserEnabled,
        long randomSeed
    ) {
        this.definition = definition;
        this.pcmProvider = pcmProvider;
        this.sampleRate = Math.max(8000, definition.sampleRate());
        this.rng = new Random(randomSeed);
        this.resolvedCurves = resolveCurves(definition.curves());
        this.targetRankLevel = Math.max(0.0F, initialRankLevel);
        this.currentRankLevel = this.targetRankLevel;
        this.riserEnabled = riserEnabled;
        
        String startBranch = startInIntro ? "on" : (RankConverter.isHighRank(this.targetRankLevel) ? "high" : "low");
        Voice first = this.createVoice(startBranch, 0L, null, null);
        if (first == null) {
            TruePowerDmc5Sfx.LOGGER.warn("Battle music '{}' could not resolve initial branch '{}'", definition.name(), startBranch);
            this.finished = true;
        } else {
            // Starting from rest: play complete pre-entry
            first.start = 0L;
            this.install(first);
        }
    }
    
    public int getSampleRate() {
        return this.sampleRate;
    }
    
    public synchronized boolean isFinished() {
        return this.finished;
    }
    
    public synchronized boolean isFadingOut() {
        return this.fadingOut;
    }
    
    public synchronized String getCurrentBranchKey() {
        return (this.current != null) ? this.current.key : "";
    }
    
    public synchronized String getCurrentSegmentId() {
        return (this.current != null) ? this.current.segmentId : "";
    }
    
    public synchronized long getClockFrames() {
        return this.clock;
    }
    
    public synchronized float getSmoothedRankLevel() {
        return this.currentRankLevel;
    }
    
    public synchronized float getTargetRankLevel() {
        return this.targetRankLevel;
    }
    
    public synchronized boolean getRiserEnabled() {
        return this.riserEnabled;
    }
    
    public synchronized void setTargetRankLevel(float slashBladeRankLevel) {
        this.targetRankLevel = Math.max(0.0F, slashBladeRankLevel);
    }
    
    public synchronized void setRiserEnabled(boolean enabled) {
        this.riserEnabled = enabled;
    }
    
    public synchronized void engage() {
        if (this.finished || (this.current == null)) {
            return;
        }
        this.ending = false;
        if (!"on".equals(this.current.key)) {
            if ("outro".equals(this.current.key)) {
                this.reengageFromOutro();
            }
            return;
        }
        Optional<String> specialOn = this.definition.branches().specialOn();
        if (specialOn.isPresent() && specialOn.get().equals(this.current.segmentId)) {
            this.entering = true;
            this.plan();
            return;
        }
        boolean high = RankConverter.isHighRank(this.targetRankLevel);
        String ruleName = high ? "direct" : "intro";
        String targetBranch = high ? "high" : "lead";
        Voice next = this.createVoice(targetBranch, this.clock, null, null);
        if (next != null) {
            this.pending = new PendingTransition(ruleName, this.clock, next);
            this.change();
        }
    }
    
    public synchronized void disengage() {
        if (this.finished || (this.current == null)) {
            return;
        }
        this.entering = false;
        this.ending = true;
    }
    
    public synchronized void reengageFromOutro() {
        if (this.finished || (this.current == null)) {
            return;
        }
        this.ending = false;
        if ((this.pending != null) && "end".equals(this.pending.ruleName)) {
            this.pending = null;
        }
        if (!"outro".equals(this.current.key)) {
            return;
        }
        boolean high = RankConverter.isHighRank(this.targetRankLevel);
        String targetBranch = high ? "high" : "low";
        String preferredRule = high ? "outro_high" : "outro_low";
        String ruleName = this.definition.rules().containsKey(preferredRule)
            ? preferredRule
            : (high ? "direct" : "intro");
        Voice next = this.createVoice(targetBranch, this.clock, null, null);
        if (next != null) {
            this.pending = new PendingTransition(ruleName, this.clock, next);
            this.change();
        }
    }
    
    public synchronized void startFadeOut(float fadeSeconds) {
        if (this.finished) {
            return;
        }
        if (fadeSeconds <= 0.001F) {
            this.fadingOut = true;
            this.masterFadeGain = 0.0F;
            this.masterFadeStepPerFrame = 0.0F;
            this.finished = true;
            return;
        }
        if (!this.fadingOut) {
            this.fadingOut = true;
            float frames = fadeSeconds * this.sampleRate;
            this.masterFadeStepPerFrame = -Math.max(this.masterFadeGain, 0.0001F) / frames;
        }
    }
    
    public synchronized void cancelFadeOut() {
        if (!this.fadingOut || this.finished) {
            return;
        }
        this.fadingOut = false;
        float remaining = 1.0F - this.masterFadeGain;
        if (remaining > 0.0001F) {
            this.masterFadeStepPerFrame = remaining / (FADE_IN_RECOVERY_SECONDS * this.sampleRate);
        } else {
            this.masterFadeGain = 1.0F;
            this.masterFadeStepPerFrame = 0.0F;
        }
    }
    
    public synchronized void stopImmediate() {
        this.finished = true;
    }
    
    /**
     * Renders up to {@code requestedFrames} interleaved stereo float frames into {@code outStereo}.
     *
     * @return number of stereo frames actually written (0 if finished).
     */
    public synchronized int render(float[] outStereo, int requestedFrames) {
        if (this.finished || (this.current == null) || (requestedFrames <= 0)) {
            return 0;
        }
        int pos = 0;
        int guardIterations = 0;
        while ((pos < requestedFrames) && !this.finished && (this.current != null)) {
            if (++guardIterations > 1024) {
                TruePowerDmc5Sfx.LOGGER.error("Battle music mixer exceeded step guard for '{}'; stopping safely.", this.definition.name());
                this.finished = true;
                break;
            }
            this.plan();
            this.scheduleRiser();
            
            Voice v = this.current;
            long stop = (this.pending != null)
                ? this.pending.at
                : ("outro".equals(v.key) ? v.end() : v.exit());
            if (stop <= this.clock) {
                if ("outro".equals(v.key) && (this.pending == null)) {
                    this.finished = true;
                } else {
                    this.change();
                }
                continue;
            }
            
            long nLong = Math.min(INTERNAL_BLOCK, Math.min(requestedFrames - pos, stop - this.clock));
            if (this.riser != null) {
                long riserRem = this.riser.exit() - this.clock;
                if (riserRem > 0L) {
                    nLong = Math.min(nLong, riserRem);
                }
                if (this.riserStopAt != null) {
                    long stopRem = this.riserStopAt - this.clock;
                    if (stopRem > 0L) {
                        nLong = Math.min(nLong, stopRem);
                    }
                }
            }
            int n = (int) nLong;
            if (n <= 0) {
                TruePowerDmc5Sfx.LOGGER.error("Non-advancing battle music clock in '{}'; stopping safely.", this.definition.name());
                this.finished = true;
                break;
            }
            
            // Zero destination slice
            int outOffset = pos * 2;
            int outEnd = outOffset + (n * 2);
            for (int i = outOffset; i < outEnd; i++) {
                outStereo[i] = 0.0F;
            }
            
            float dt = (float) n / this.sampleRate;
            float delta = this.targetRankLevel - this.currentRankLevel;
            float maxUp = this.definition.slewUp() * dt;
            float maxDown = -this.definition.slewDown() * dt;
            float nextX = this.currentRankLevel + Math.min(maxUp, Math.max(maxDown, delta));
            
            // Prune finished tails
            this.tails.removeIf(voice -> voice.end() <= this.clock);
            
            Voice upcoming = (this.pending != null) ? this.pending.voice : this.follow;
            boolean skipUpcoming = (this.pending != null) && "down".equals(this.pending.ruleName);
            
            for (Voice tail : this.tails) {
                this.mixVoice(tail, outStereo, outOffset, n, this.currentRankLevel, nextX);
            }
            this.mixVoice(v, outStereo, outOffset, n, this.currentRankLevel, nextX);
            if ((upcoming != null) && !skipUpcoming) {
                this.mixVoice(upcoming, outStereo, outOffset, n, this.currentRankLevel, nextX);
            }
            if (this.riser != null) {
                this.mixVoice(this.riser, outStereo, outOffset, n, this.currentRankLevel, nextX);
            }
            if (this.riserNext != null) {
                this.mixVoice(this.riserNext, outStereo, outOffset, n, this.currentRankLevel, nextX);
            }
            
            this.currentRankLevel = nextX;
            
            // Apply master suppression fade-out / recovery ramp and clamp to [-1, 1]
            if (this.fadingOut || (this.masterFadeGain < 0.9999F)) {
                for (int f = 0; f < n; f++) {
                    float g = this.masterFadeGain;
                    int idx = outOffset + (f * 2);
                    outStereo[idx] = clampUnit(outStereo[idx] * g);
                    outStereo[idx + 1] = clampUnit(outStereo[idx + 1] * g);
                    this.masterFadeGain += this.masterFadeStepPerFrame;
                    if (this.fadingOut && (this.masterFadeGain <= 0.0F)) {
                        this.masterFadeGain = 0.0F;
                        this.masterFadeStepPerFrame = 0.0F;
                        this.finished = true;
                        // Zero any remaining frames in this sub-block
                        for (int rem = idx + 2; rem < outEnd; rem++) {
                            outStereo[rem] = 0.0F;
                        }
                        n = f + 1;
                        break;
                    } else if (!this.fadingOut && (this.masterFadeGain >= 1.0F)) {
                        this.masterFadeGain = 1.0F;
                        this.masterFadeStepPerFrame = 0.0F;
                    }
                }
            } else {
                for (int i = outOffset; i < outEnd; i++) {
                    outStereo[i] = clampUnit(outStereo[i]);
                }
            }
            
            this.clock += n;
            pos += n;
        }
        return pos;
    }
    
    private void install(Voice v) {
        this.current = v;
        this.pending = null;
        this.entering = false;
        if (Stream.of("bridge", "lead", "lead2").anyMatch(s -> s.equals(v.key))) {
            String jumpItem = "bridge".equals(v.key) ? this.definition.branches().jump().orElse(null) : null;
            this.follow = this.createVoice("low", v.exit(), null, jumpItem);
        } else {
            this.follow = this.createVoice(v.key, v.exit(), v.sequence, null);
        }
        if ((this.follow == null) && !"outro".equals(v.key)) {
            // Fallback: restart branch sequence if a finite custom playlist ended
            this.follow = this.createVoice(v.key, v.exit(), null, null);
        }
    }
    
    private void plan() {
        Voice v = this.current;
        if ((v == null) || "outro".equals(v.key)) {
            return;
        }
        boolean high = RankConverter.isHighRank(this.targetRankLevel);
        String request = null;
        if (this.ending) {
            request = "end";
        } else if ("low".equals(v.key) && high) {
            request = "up";
        } else if ("high".equals(v.key) && !high) {
            request = "down";
        } else if (this.entering && "on".equals(v.key)) {
            request = high ? "vm_direct" : "vm_intro";
        } else if ((Stream.of("bridge", "lead", "lead2").anyMatch(s -> s.equals(v.key))) && high) {
            request = ("lead".equals(v.key) && this.definition.rules().containsKey("vm_recover"))
                ? "vm_recover"
                : "recover";
        }
        
        if ((this.pending != null) && !this.pending.ruleName.equals(request)) {
            this.pending = null;
        }
        if ((request == null) || (this.pending != null)) {
            return;
        }
        
        TransitionRule rule = this.getRule(request);
        long at;
        String targetBranch;
        if ("down".equals(request)) {
            Long cueAt = nextCueAfter(v, this.clock);
            if (cueAt == null) {
                return;
            }
            at = cueAt;
            targetBranch = "bridge";
        } else {
            at = v.grid(this.clock, rule.sync(), this.sampleRate);
            if ("end".equals(request)) {
                targetBranch = "outro";
            } else if ("vm_intro".equals(request)) {
                targetBranch = this.definition.branches().lead2().isPresent() ? "lead2" : "lead";
            } else {
                targetBranch = "high";
            }
        }
        Voice nextVoice = this.createVoice(targetBranch, at, null, null);
        if (nextVoice != null) {
            this.pending = new PendingTransition(request, at, nextVoice);
        }
    }
    
    private void change() {
        Voice old = this.current;
        if (old == null) {
            return;
        }
        Voice next;
        if (this.pending != null) {
            TransitionRule rule = this.getRule(this.pending.ruleName);
            next = this.pending.voice;
            next.start = this.clock - next.segment.entry();
            old.fadeLen = rule.fade();
            old.fadeShape = rule.shape();
            if ((old.fadeLen == 0) && (this.clock < old.exit())) {
                old.fadeLen = Math.round(this.sampleRate * 0.008F);
            }
            old.fadeAt = this.clock;
        } else {
            next = this.follow;
        }
        if (old.end() > this.clock) {
            this.tails.add(old);
        }
        if (next == null) {
            this.finished = true;
            this.current = null;
            return;
        }
        this.install(next);
    }
    
    private void scheduleRiser() {
        if ((this.current == null) || this.definition.branches().riser().isEmpty()) {
            return;
        }
        long now = this.clock;
        boolean high = RankConverter.isHighRank(this.targetRankLevel);
        boolean on = this.riserEnabled && !high && !"on".equals(this.current.key) && !"outro".equals(this.current.key);
        if (on && (this.riser == null)) {
            Voice r = this.createVoice("riser", now, null, null);
            if (r != null) {
                r.attackAt = now;
                this.riser = r;
                this.riserNext = this.createVoice("riser", r.exit(), r.sequence, null);
            }
        }
        if (this.riser != null) {
            if (on) {
                this.riserStopAt = null;
            } else if (!this.riserEnabled) {
                this.riserStopAt = now;
            } else if (this.riserStopAt == null) {
                this.riserStopAt = this.riser.grid(now, "Next bar", this.sampleRate);
            }
            if ((this.riserStopAt != null) && (now >= this.riserStopAt)) {
                TransitionRule rout = this.getRule("rout");
                int fadeLen = this.riserEnabled ? rout.fade() : Math.round(0.04F * this.sampleRate);
                this.addRiserTail(this.riser, now, fadeLen, rout.shape());
                this.addRiserTail(this.riserNext, now, fadeLen, rout.shape());
                this.riser = null;
                this.riserNext = null;
                this.riserStopAt = null;
            } else if (now >= this.riser.exit()) {
                if (this.riserNext != null) {
                    this.riserNext.attackAt = this.riser.attackAt;
                    this.riser = this.riserNext;
                    this.riserNext = this.createVoice("riser", this.riser.exit(), this.riser.sequence, null);
                } else {
                    this.riser = null;
                }
            }
        }
    }
    
    private void addRiserTail(@Nullable Voice v, long now, int fadeLen, String shape) {
        if ((v == null) || (v.start >= now)) {
            return;
        }
        v.fadeAt = now;
        v.fadeLen = fadeLen;
        v.fadeShape = shape;
        this.tails.add(v);
    }
    
    private void mixVoice(Voice v, float[] outStereo, int outOffset, int n, float xA, float xB) {
        long at = this.clock - v.start;
        if (((at + n) <= 0L) || (this.clock >= v.end())) {
            return;
        }
        
        boolean hasEnv = false;
        if (v.fadeLen > 0) {
            hasEnv = true;
            float invFade = 1.0F / v.fadeLen;
            long baseOffset = this.clock - v.fadeAt;
            for (int f = 0; f < n; f++) {
                float u = clamp01((baseOffset + f) * invFade);
                this.envScratch[f] = 1.0F - evalShape(u, v.fadeShape);
            }
        }
        if ("riser".equals(v.key)) {
            int rinAttack = this.getRule("rin").attack();
            if ((rinAttack > 0) && (this.clock < (v.attackAt + rinAttack))) {
                float invAttack = 1.0F / rinAttack;
                long baseOffset = this.clock - v.attackAt;
                if (!hasEnv) {
                    hasEnv = true;
                    for (int f = 0; f < n; f++) {
                        this.envScratch[f] = Math.clamp((baseOffset + f) * invAttack, 0.0F, 1.0F);
                    }
                } else {
                    for (int f = 0; f < n; f++) {
                        this.envScratch[f] *= Math.clamp((baseOffset + f) * invAttack, 0.0F, 1.0F);
                    }
                }
            }
        }
        
        for (ResolvedTrack tr : v.tracks) {
            float ga = this.evalCurve(tr.family, xA);
            float gb = this.evalCurve(tr.family, xB);
            if ((ga <= 0.0F) && (gb <= 0.0F)) {
                continue;
            }
            
            // Clear track scratch buffer
            int samples = n * 2;
            for (int i = 0; i < samples; i++) {
                this.trackScratch[i] = 0.0F;
            }
            
            boolean wroteAny = false;
            for (Clip clip : tr.clips) {
                if ((clip.start() < (at + n)) && (clip.stop() > at)) {
                    if (this.mixClip(clip, this.trackScratch, n, at)) {
                        wroteAny = true;
                    }
                }
            }
            if (!wroteAny) {
                continue;
            }
            
            float startGain = tr.baseGain * ga;
            float gainStep = ((tr.baseGain * gb) - startGain) / n;
            if (hasEnv) {
                for (int f = 0; f < n; f++) {
                    float g = (startGain + (gainStep * f)) * this.envScratch[f];
                    int sIdx = f * 2;
                    int dIdx = outOffset + sIdx;
                    outStereo[dIdx] += this.trackScratch[sIdx] * g;
                    outStereo[dIdx + 1] += this.trackScratch[sIdx + 1] * g;
                }
            } else if (Math.abs(gainStep) < 1.0E-9F) {
                for (int i = 0; i < samples; i++) {
                    outStereo[outOffset + i] += this.trackScratch[i] * startGain;
                }
            } else {
                for (int f = 0; f < n; f++) {
                    float g = startGain + (gainStep * f);
                    int sIdx = f * 2;
                    int dIdx = outOffset + sIdx;
                    outStereo[dIdx] += this.trackScratch[sIdx] * g;
                    outStereo[dIdx + 1] += this.trackScratch[sIdx + 1] * g;
                }
            }
        }
    }
    
    private boolean mixClip(Clip clip, float[] destStereo, int destFrames, long at) {
        long a = Math.max(at, clip.start());
        long b = Math.min(at + destFrames, clip.stop());
        if (b <= a) {
            return false;
        }
        short[] src = this.pcmProvider.getStereoPcm(clip.source());
        if ((src == null) || (src.length < 2)) {
            return false;
        }
        int srcFrames = src.length / 2;
        long age = a - clip.start();
        int count = (int) (b - a);
        int dstFrameOffset = (int) (a - at);
        int pos = Math.floorMod(clip.skip() + age, srcFrames);
        
        List<Envelope> envelopes = clip.envelopes();
        if (envelopes.isEmpty()) {
            int idx = pos;
            for (int f = 0; f < count; f++) {
                int s = idx * 2;
                int d = (dstFrameOffset + f) * 2;
                destStereo[d] += src[s] * INV_SHORT_MAX;
                destStereo[d + 1] += src[s + 1] * INV_SHORT_MAX;
                idx++;
                if (idx >= srcFrames) {
                    idx = 0;
                }
            }
            return true;
        }
        
        // Compute combined clip envelope gain per frame
        for (int f = 0; f < count; f++) {
            this.clipEnvScratch[f] = 1.0F;
        }
        for (Envelope env : envelopes) {
            applyEnvelope(env, age, count, this.clipEnvScratch);
        }
        
        int idx = pos;
        for (int f = 0; f < count; f++) {
            float g = this.clipEnvScratch[f] * INV_SHORT_MAX;
            int s = idx * 2;
            int d = (dstFrameOffset + f) * 2;
            destStereo[d] += src[s] * g;
            destStereo[d + 1] += src[s + 1] * g;
            idx++;
            if (idx >= srcFrames) {
                idx = 0;
            }
        }
        return true;
    }
    
    private static void applyEnvelope(Envelope env, long offset, int length, float[] mulOut) {
        List<EnvelopePoint> pts = env.points();
        if (pts.isEmpty()) {
            return;
        }
        boolean isVolumeMode = "Volume".equals(env.mode());
        float firstVal = pts.getFirst().value();
        float lastVal = pts.getLast().value();
        int lastFrame = pts.getLast().frame();
        
        int firstFrame = pts.getFirst().frame();
        int beforeEnd = Math.clamp(firstFrame - offset, 0, length);
        if (beforeEnd > 0) {
            float g = isVolumeMode ? (firstVal + 1.0F) : firstVal;
            for (int f = 0; f < beforeEnd; f++) {
                mulOut[f] *= g;
            }
        }
        
        for (int i = 0; i < (pts.size() - 1); i++) {
            EnvelopePoint p0 = pts.get(i);
            EnvelopePoint p1 = pts.get(i + 1);
            int start = (int) Math.max(0L, p0.frame() - offset);
            int stop = (int) Math.min(length, p1.frame() - offset);
            if (stop <= start) {
                continue;
            }
            float v0 = p0.value();
            float v1 = p1.value();
            if ((v0 == v1) || "Constant".equals(p0.shape())) {
                float g = isVolumeMode ? (v0 + 1.0F) : v0;
                for (int f = start; f < stop; f++) {
                    mulOut[f] *= g;
                }
            } else {
                float invSpan = 1.0F / (p1.frame() - p0.frame());
                float diff = v1 - v0;
                String kind = p0.shape();
                for (int f = start; f < stop; f++) {
                    float u = (float) ((offset + f) - p0.frame()) * invSpan;
                    float val = v0 + (diff * evalShape(u, kind));
                    mulOut[f] *= isVolumeMode ? (val + 1.0F) : val;
                }
            }
        }
        
        int afterStart = (int) Math.max(0L, lastFrame - offset);
        if (afterStart < length) {
            float g = isVolumeMode ? (lastVal + 1.0F) : lastVal;
            for (int f = afterStart; f < length; f++) {
                mulOut[f] *= g;
            }
        }
    }
    
    private float evalCurve(String family, float x) {
        List<ResolvedCurvePoint> pts = this.resolvedCurves.get(family);
        if ((pts == null) || pts.isEmpty()) {
            return 1.0F;
        }
        float y = pts.getLast().y();
        for (int i = 0; i < (pts.size() - 1); i++) {
            ResolvedCurvePoint p0 = pts.get(i);
            ResolvedCurvePoint p1 = pts.get(i + 1);
            if (x < p1.x()) {
                if ("Constant".equals(p0.shape()) || (p1.x() <= p0.x())) {
                    y = p0.y();
                } else {
                    float t = Math.max(0.0F, (x - p0.x()) / (p1.x() - p0.x()));
                    y = p0.y() + ((p1.y() - p0.y()) * evalShape(t, p0.shape()));
                }
                break;
            }
        }
        return Math.max(0.0F, 1.0F + y);
    }
    
    public static float evalShape(float u, String kind) {
        return switch (kind) {
            case "Constant" -> 0.0F;
            case "Sine" -> (float) Math.sin(u * (Math.PI * 0.5D));
            case "Reciprocal sine" -> (float) (1.0D - Math.cos(u * (Math.PI * 0.5D)));
            case "S-curve" -> (float) (0.5D - (0.5D * Math.cos(u * Math.PI)));
            case "Exponential 1" -> u * u;
            case "Exponential 3" -> u * u * u;
            case "Logarithmic 1" -> {
                float inv = 1.0F - u;
                yield 1.0F - (inv * inv);
            }
            default -> u;
        };
    }
    
    private TransitionRule getRule(String ruleName) {
        return this.definition.rules().getOrDefault(ruleName, TransitionRule.IMMEDIATE_ZERO);
    }
    
    @SuppressWarnings("Convert2streamapi")
    @Nullable
    private static Long nextCueAfter(Voice v, long now) {
        for (int cue : v.segment.cues()) {
            long abs = v.start + cue;
            if (abs >= now) {
                return abs;
            }
        }
        return null;
    }
    
    @Nullable
    private Voice createVoice(String branchKey, long when, @Nullable Iterator<String> existingSeq, @Nullable String jumpItem) {
        Iterator<String> seq = (existingSeq != null) ? existingSeq : this.createSequence(branchKey, jumpItem);
        if ((seq == null) || !seq.hasNext()) {
            return null;
        }
        String segId = seq.next();
        Segment seg = this.definition.segments().get(segId);
        if (seg == null) {
            TruePowerDmc5Sfx.LOGGER.warn("Battle music '{}' references missing segment '{}'", this.definition.name(), segId);
            return null;
        }
        List<ResolvedTrack> resolvedTracks = new ArrayList<>(seg.tracks().size());
        for (Track tr : seg.tracks()) {
            int chosenSub = 0;
            if (tr.random() && !tr.clips().isEmpty()) {
                Set<Integer> subs = tr.clips().stream().map(Clip::sub).collect(Collectors.toCollection(TreeSet::new));
                int pick = this.rng.nextInt(subs.size());
                int idx = 0;
                for (int s : subs) {
                    if (idx++ == pick) {
                        chosenSub = s;
                        break;
                    }
                }
            }
            List<Clip> filtered = new ArrayList<>();
            for (Clip c : tr.clips()) {
                if (c.sub() == chosenSub) {
                    filtered.add(c);
                }
            }
            float baseGain = (float) Math.pow(10.0D, tr.db() / 20.0D);
            resolvedTracks.add(new ResolvedTrack(tr.family(), baseGain, filtered));
        }
        return new Voice(branchKey, segId, seg, when - seg.entry(), seq, resolvedTracks);
    }
    
    @Nullable
    private Iterator<String> createSequence(String branchKey, @Nullable String jumpItem) {
        Optional<String> objOpt = this.definition.getBranchTarget(branchKey);
        if (objOpt.isEmpty()) {
            return null;
        }
        String objId = objOpt.get();
        List<PlaylistNode> rows = this.definition.playlists().get(objId);
        if ((rows != null) && !rows.isEmpty()) {
            return new PlaylistIterator(rows, this.rng, this.previousRandomChoice, jumpItem);
        }
        return Collections.singletonList(objId).iterator();
    }
    
    private static Map<String, List<ResolvedCurvePoint>> resolveCurves(Map<String, List<CurvePoint>> raw) {
        Map<String, List<ResolvedCurvePoint>> out = new HashMap<>(raw.size());
        for (Map.Entry<String, List<CurvePoint>> entry : raw.entrySet()) {
            List<ResolvedCurvePoint> resolved = new ArrayList<>(entry.getValue().size());
            for (CurvePoint pt : entry.getValue()) {
                float sbX = RankConverter.toSlashBladeLevel(pt.rank(), pt.progress());
                resolved.add(new ResolvedCurvePoint(sbX, pt.y(), pt.shape()));
            }
            out.put(entry.getKey(), resolved);
        }
        return out;
    }
    
    private static float clampUnit(float value) {
        return (value < -1.0F) ? -1.0F : (Math.min(value, 1.0F));
    }
    
    private static float clamp01(float value) {
        return (value < 0.0F) ? 0.0F : (Math.min(value, 1.0F));
    }
    
    private record ResolvedCurvePoint(float x, float y, String shape) {
    }
    
    private record ResolvedTrack(String family, float baseGain, List<Clip> clips) {
    }
    
    private record PendingTransition(String ruleName, long at, Voice voice) {
    }
    
    private static final class Voice {
        final String key;
        final String segmentId;
        final Segment segment;
        long start;
        final Iterator<String> sequence;
        final List<ResolvedTrack> tracks;
        long attackAt = 0L;
        long fadeAt = 0L;
        int fadeLen = 0;
        String fadeShape = "Linear";
        
        Voice(String key, String segmentId, Segment segment, long start, Iterator<String> sequence, List<ResolvedTrack> tracks) {
            this.key = key;
            this.segmentId = segmentId;
            this.segment = segment;
            this.start = start;
            this.sequence = sequence;
            this.tracks = tracks;
        }
        
        long entry() {
            return this.start + this.segment.entry();
        }
        
        long exit() {
            return this.start + this.segment.exit();
        }
        
        long end() {
            long limit = this.start + this.segment.duration();
            return (this.fadeLen > 0) ? Math.min(limit, this.fadeAt + this.fadeLen) : limit;
        }
        
        long grid(long now, String sync, int sampleRate) {
            if ("Immediate".equals(sync)) {
                return now;
            }
            double bpm = (this.segment.bpm() > 0.0D) ? this.segment.bpm() : 120.0D;
            double interval = (sampleRate * 60.0D) / bpm;
            if ("Next bar".equals(sync)) {
                interval *= Math.max(1, this.segment.bar());
            }
            long entryPos = this.entry();
            long index = Math.max(0L, (long) Math.floor(((now - entryPos) + 0.5D) / interval) + 1L);
            return Math.min(this.exit(), entryPos + Math.round(interval * index));
        }
    }
    
    /**
     * Iterative stack-based interpreter for Wwise-style continuous sequence and step-random playlists.
     */
    private static final class PlaylistIterator implements Iterator<String> {
        private final Map<String, List<PlaylistNode>> children = new HashMap<>();
        private final Random rng;
        private final Map<String, String> previous;
        private final Deque<Frame> stack = new ArrayDeque<>();
        @Nullable
        private String nextSegment;
        
        PlaylistIterator(List<PlaylistNode> rows, Random rng, Map<String, String> previous, @Nullable String jumpItem) {
            this.rng = rng;
            this.previous = previous;
            String targetPath = null;
            for (PlaylistNode row : rows) {
                if (!"root".equals(row.path())) {
                    int slash = row.path().lastIndexOf('/');
                    String parent = (slash > 0) ? row.path().substring(0, slash) : "root";
                    this.children.computeIfAbsent(parent, k -> new ArrayList<>()).add(row);
                }
                if ((jumpItem != null) && !jumpItem.isEmpty() && jumpItem.equals(row.item())) {
                    targetPath = row.path();
                }
            }
            this.stack.push(new Frame(rows.getFirst(), targetPath));
            this.advance();
        }
        
        @Override
        public boolean hasNext() {
            return this.nextSegment != null;
        }
        
        @Override
        public String next() {
            String result = this.nextSegment;
            this.advance();
            if (result != null) {
                return result;
            }
            throw new NoSuchElementException();
        }
        
        private void advance() {
            this.nextSegment = null;
            int guard = 0;
            while (!this.stack.isEmpty() && (++guard < 4096)) {
                Frame top = this.stack.peek();
                PlaylistNode node = top.node;
                
                // Check if current loop iteration is complete
                if (!top.inIteration) {
                    if ((node.loops() > 0) && (top.loopDone >= node.loops())) {
                        this.stack.pop();
                        continue;
                    }
                    top.inIteration = true;
                    top.loopDone++;
                    if (!node.segment().isEmpty()) {
                        top.inIteration = false;
                        top.dst = null;
                        this.nextSegment = node.segment();
                        return;
                    }
                    List<PlaylistNode> kids = this.children.getOrDefault(node.path(), List.of());
                    if (kids.isEmpty()) {
                        this.stack.pop();
                        continue;
                    }
                    int firstIndex = 0;
                    if (top.dst != null) {
                        for (int i = 0; i < kids.size(); i++) {
                            String cp = kids.get(i).path();
                            if (top.dst.equals(cp) || top.dst.startsWith(cp + "/")) {
                                firstIndex = i;
                                break;
                            }
                        }
                    }
                    if ("Step random".equals(node.mode())) {
                        PlaylistNode selected;
                        if (top.dst != null) {
                            selected = kids.get(firstIndex);
                        } else {
                            selected = this.pickRandom(node, kids);
                        }
                        this.previous.put(node.item(), selected.item());
                        String passDst = top.dst;
                        top.dst = null;
                        top.inIteration = false;
                        this.stack.push(new Frame(selected, passDst));
                    } else {
                        // Continuous sequence
                        top.seqChildren = kids;
                        top.seqIndex = firstIndex;
                    }
                } else {
                    // Stepping through Continuous sequence children
                    if ((top.seqChildren == null) || (top.seqIndex >= top.seqChildren.size())) {
                        top.inIteration = false;
                        top.dst = null;
                        continue;
                    }
                    PlaylistNode child = top.seqChildren.get(top.seqIndex++);
                    String passDst = top.dst;
                    top.dst = null;
                    this.stack.push(new Frame(child, passDst));
                }
            }
        }
        
        private PlaylistNode pickRandom(PlaylistNode parent, List<PlaylistNode> kids) {
            String prevItem = this.previous.get(parent.item());
            List<PlaylistNode> pool = new ArrayList<>(kids.size());
            for (PlaylistNode c : kids) {
                if (!parent.avoidRepeat() || !c.item().equals(prevItem)) {
                    pool.add(c);
                }
            }
            if (pool.isEmpty()) {
                pool = kids;
            }
            int totalWeight = pool.stream().mapToInt(c -> parent.weighted() ? Math.max(1, c.weight()) : 1).sum();
            int pick = this.rng.nextInt(Math.max(1, totalWeight));
            int acc = 0;
            for (PlaylistNode c : pool) {
                acc += parent.weighted() ? Math.max(1, c.weight()) : 1;
                if (pick < acc) {
                    return c;
                }
            }
            return pool.getLast();
        }
        
        private static final class Frame {
            final PlaylistNode node;
            @Nullable
            String dst;
            int loopDone = 0;
            boolean inIteration = false;
            @Nullable
            List<PlaylistNode> seqChildren;
            int seqIndex = 0;
            
            Frame(PlaylistNode node, @Nullable String dst) {
                this.node = node;
                this.dst = dst;
            }
        }
    }
}
