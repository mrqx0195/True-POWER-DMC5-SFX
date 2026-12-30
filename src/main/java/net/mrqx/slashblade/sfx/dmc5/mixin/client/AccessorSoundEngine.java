package net.mrqx.slashblade.sfx.dmc5.mixin.client;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(SoundEngine.class)
public interface AccessorSoundEngine {
    @Accessor("loaded")
    boolean truePowerDmc5Sfx$isLoaded();

    @Accessor("instanceToChannel")
    Map<SoundInstance, ChannelAccess.ChannelHandle> truePowerDmc5Sfx$getInstanceToChannel();
}
