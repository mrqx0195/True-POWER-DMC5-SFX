package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import mods.flammpfeil.slashblade.ability.SummonedSwordArts;
import mods.flammpfeil.slashblade.entity.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SummonedSwordArts.class)
public abstract class MixinSummonedSwordArts {
    @WrapOperation(method = "lambda$onInputChange$6", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;playNotifySound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapBaseSummonedSword(ServerPlayer instance, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(name = "ss") EntityAbstractSummonedSword ss, @Local(name = "sided") boolean sided) {
        ss.level().playSound(null, ss.getX(), ss.getY(), ss.getZ(), sided ? Dmc5Sounds.SUMMONED_SWORD_SHOOT.get() : Dmc5Sounds.SUMMONED_SWORD_SHOOT2.get(), ss.getSoundSource(), 1, 1);
        ss.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$performSpiralSwords$14", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;playNotifySound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapSpiralSwordsAppear(ServerPlayer instance, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true) ServerPlayer entity, @Local(name = "ss") EntitySpiralSwords ss, @Local(name = "i") int i) {
        if (i == 0) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), Dmc5Sounds.SUMMONED_SWORD_SPIRAL_APPEAR.get(), ss.getSoundSource(), 1, 1);
        }
        ss.setSilent(true);
    }
    
    @Inject(method = "performSpiralSwords(ILjava/lang/Long;Lnet/minecraft/world/entity/LivingEntity;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", shift = At.Shift.AFTER, remap = false), remap = false)
    private static void wrapSpiralSwordsShoot(int powerLevel, Long pressTime, LivingEntity rawEntity, CallbackInfo ci) {
        rawEntity.level().playSound(null, rawEntity.getX(), rawEntity.getY(), rawEntity.getZ(), Dmc5Sounds.SUMMONED_SWORD_SPIRAL_SHOOT.get(), rawEntity.getSoundSource(), 1, 1);
    }
    
    @WrapOperation(method = "lambda$performStormSwords$15", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;playNotifySound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapStormSwordsAppear(ServerPlayer instance, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(name = "target") Entity target, @Local(name = "ss") EntityStormSwords ss, @Local(name = "i") int i) {
        if (i == 0) {
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), Dmc5Sounds.SUMMONED_SWORD_STORM_APPEAR.get(), ss.getSoundSource(), 1, 1);
            ss.getPersistentData().putBoolean(TruePowerDmc5Sfx.STORM_SWORDS_SOUND_KEY, true);
        }
        ss.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$performBlisteringSwords$16", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;playNotifySound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapBlisteringSwordsAppear(ServerPlayer instance, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true) ServerPlayer entity, @Local(name = "ss") EntityBlisteringSwords ss, @Local(name = "i") int i) {
        if (i == 0) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), Dmc5Sounds.SUMMONED_SWORD_BLISTERING_APPEAR.get(), ss.getSoundSource(), 1, 1);
        }
        ss.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$performHeavyRains$17", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;playNotifySound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapHeavyRainSwordsAppear(ServerPlayer instance, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(name = "ss") EntityHeavyRainSwords ss) {
        ss.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$performHeavyRains$17", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", ordinal = 0), remap = false)
    private static boolean wrapHeavyRainSwordsAppear(Level instance, Entity entity, Operation<Boolean> original, @Local(name = "target") Entity target, @Local(name = "ss") EntityHeavyRainSwords ss) {
        target.level().playSound(null, target.getX(), target.getY(), target.getZ(), Dmc5Sounds.SUMMONED_SWORD_HEAVY_RAIN_APPEAR.get(), ss.getSoundSource(), 1, 1);
        ss.setSilent(true);
        return original.call(instance, entity);
    }
}
