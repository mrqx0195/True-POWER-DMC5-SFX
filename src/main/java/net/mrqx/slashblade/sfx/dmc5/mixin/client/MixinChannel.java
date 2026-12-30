package net.mrqx.slashblade.sfx.dmc5.mixin.client;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.sounds.AudioStream;
import net.mrqx.slashblade.sfx.dmc5.client.music.audio.BattleMusicAudioStream;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(Channel.class)
public abstract class MixinChannel {
    @Shadow
    @Final
    private int source;
    
    @Shadow
    @Final
    private AtomicBoolean initialized;
    
    @Shadow
    private int streamingBufferSize;
    
    @Shadow
    @Nullable
    private AudioStream stream;
    
    @Unique
    private boolean truePowerDmc5Sfx$explicitlyStopped = false;
    
    @Shadow
    protected abstract int getState();
    
    @Shadow
    public abstract void play();
    
    @Shadow
    public abstract boolean stopped();
    
    @Shadow
    protected abstract void pumpBuffers(int readCount);
    
    @Shadow
    protected abstract int removeProcessedBuffers();
    
    @Inject(method = "attachBufferStream", at = @At("HEAD"), cancellable = true)
    private void truePowerDmc5Sfx$attachLowLatencyBattleMusic(AudioStream audioStream, CallbackInfo ci) {
        if (audioStream instanceof BattleMusicAudioStream battleStream) {
            this.truePowerDmc5Sfx$explicitlyStopped = false;
            this.stream = battleStream;
            this.streamingBufferSize = battleStream.getBufferSizeBytes();
            this.pumpBuffers(battleStream.getQueuedBufferCount());
            ci.cancel();
        }
    }
    
    @Inject(method = "play", at = @At("HEAD"))
    private void truePowerDmc5Sfx$onPlay(CallbackInfo ci) {
        this.truePowerDmc5Sfx$explicitlyStopped = false;
    }
    
    @Inject(method = "stop", at = @At("HEAD"))
    private void truePowerDmc5Sfx$onStop(CallbackInfo ci) {
        this.truePowerDmc5Sfx$explicitlyStopped = true;
    }
    
    @Inject(method = "destroy", at = @At("HEAD"))
    private void truePowerDmc5Sfx$onDestroy(CallbackInfo ci) {
        this.truePowerDmc5Sfx$explicitlyStopped = true;
    }
    
    @Inject(method = "updateStream", at = @At("HEAD"), cancellable = true)
    private void truePowerDmc5Sfx$updateBattleMusicStream(CallbackInfo ci) {
        if (!(this.stream instanceof BattleMusicAudioStream battleStream)) {
            return;
        }
        ci.cancel();
        if (!this.initialized.get()) {
            return;
        }
        int state = this.getState();
        if ((state == AL10.AL_PAUSED) || (state == AL10.AL_INITIAL)) {
            return;
        }
        this.removeProcessedBuffers();
        if (this.truePowerDmc5Sfx$explicitlyStopped || battleStream.isFinished()) {
            return;
        }
        int queued = AL10.alGetSourcei(this.source, AL10.AL_BUFFERS_QUEUED);
        int missing = battleStream.getQueuedBufferCount() - queued;
        if (missing > 0) {
            this.pumpBuffers(missing);
        }
        // If OpenAL suffered a buffer underrun (e.g. severe hitch or slow /tick rate) while the stream
        // is still active and unpaused, resume playback immediately so ChannelAccess does not kill it.
        if (this.stopped() && (AL10.alGetSourcei(this.source, AL10.AL_BUFFERS_QUEUED) > 0)) {
            this.play();
        }
    }
}
