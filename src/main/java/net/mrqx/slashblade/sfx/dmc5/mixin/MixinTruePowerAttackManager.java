package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.mrqx.truepower.util.TruePowerAttackManager$1")
public abstract class MixinTruePowerAttackManager {
    @Inject(method = "getSlashSound()Lnet/minecraft/sounds/SoundEvent;", at = @At("RETURN"), cancellable = true, remap = false)
    private void injectGetSlashSound(CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(SoundEvents.EMPTY);
    }
    
    @WrapOperation(method = "tryDespawn()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private void wrapTryDespawnSound(Level instance, Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, Operation<Void> original) {
        original.call(instance, player, x, y, z, Dmc5Sounds.SPEACE_SLASH_END_BST.get(), category, 1f, 1f);
    }
}
