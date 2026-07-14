package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ComboStateRegistry.class)
public abstract class MixinComboStateRegistry {
    @WrapOperation(method = "lambda$static$197", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapAerialCleave(Level instance, Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, Operation<Void> original) {
        // Do nothing
    }
    
    @WrapOperation(method = "lambda$static$214", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapRapidSlash(Level instance, Player player, double x, double y, double z, Holder<SoundEvent> sound, SoundSource category, float volume, float pitch, Operation<Void> original) {
        // Do nothing
    }
    
    @WrapOperation(method = "lambda$static$230", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private static void wrapJudgementCut(LivingEntity instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original) {
        // Do nothing
    }
}
