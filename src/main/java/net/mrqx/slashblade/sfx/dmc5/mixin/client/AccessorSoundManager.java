package net.mrqx.slashblade.sfx.dmc5.mixin.client;

import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundManager.class)
public interface AccessorSoundManager {
    @Accessor("soundEngine")
    SoundEngine truePowerDmc5Sfx$getSoundEngine();
}
