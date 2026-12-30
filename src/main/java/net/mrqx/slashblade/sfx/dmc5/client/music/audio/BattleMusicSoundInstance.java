package net.mrqx.slashblade.sfx.dmc5.client.music.audio;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;

import java.util.concurrent.CompletableFuture;

/**
 * Streaming {@link AbstractTickableSoundInstance} playing a {@link BattleMusicAudioStream}
 * on the {@link SoundSource#MUSIC} channel.
 */
public final class BattleMusicSoundInstance extends AbstractTickableSoundInstance {
    private final BattleMusicAudioStream audioStream;
    private final Sound syntheticSound;

    public BattleMusicSoundInstance(ResourceLocation trackId, BattleMusicAudioStream audioStream, float initialVolume) {
        super(SoundEvent.createVariableRangeEvent(trackId), SoundSource.MUSIC, RandomSource.create());
        this.audioStream = audioStream;
        this.syntheticSound = new Sound(
            trackId,
            ConstantFloat.of(1.0F),
            ConstantFloat.of(1.0F),
            1,
            Sound.Type.FILE,
            true,
            false,
            16
        );
        this.sound = this.syntheticSound;
        this.looping = false;
        this.delay = 0;
        this.volume = Math.max(0.0F, initialVolume);
        this.pitch = 1.0F;
        this.x = 0.0D;
        this.y = 0.0D;
        this.z = 0.0D;
        this.relative = true;
        this.attenuation = Attenuation.NONE;
    }

    public BattleMusicAudioStream getAudioStream() {
        return this.audioStream;
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0.0F, volume);
    }

    public void stopNow() {
        this.audioStream.close();
        this.stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        this.sound = this.syntheticSound;
        return new WeighedSoundEvents(this.location, null);
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        return CompletableFuture.completedFuture(this.audioStream);
    }

    @Override
    public void tick() {
        if (this.audioStream.isFinished()) {
            this.stop();
        }
    }
}
