package net.mrqx.slashblade.sfx.dmc5.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.mrqx.sbr_core.utils.JustSlashArtManager;
import net.mrqx.slashblade.sfx.dmc5.event.TickHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JustSlashArtManager.class)
public abstract class MixinJustSlashArtManager {
    @Inject(method = "resetJustCount(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("RETURN"), remap = false)
    private static void injectResetJustCount(LivingEntity livingEntity, CallbackInfo ci) {
        livingEntity.getPersistentData().putBoolean(TickHandler.CHARGED_SOUND_FLAG_KEY, false);
    }
}
