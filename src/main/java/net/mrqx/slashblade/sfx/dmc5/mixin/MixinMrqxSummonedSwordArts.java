package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import mods.flammpfeil.slashblade.entity.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.mrqx.sbr_core.utils.MrqxSummonedSwordArts;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MrqxSummonedSwordArts.class)
public abstract class MixinMrqxSummonedSwordArts {
    @WrapOperation(method = "lambda$static$1", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private static void wrapBaseSummonedSword(LivingEntity instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original, @Local(name = "summonedSword") EntityAbstractSummonedSword summonedSword) {
        summonedSword.level().playSound(null, summonedSword.getX(), summonedSword.getY(), summonedSword.getZ(), (instance.level().random.nextDouble() > 0.5) ? Dmc5Sounds.SUMMONED_SWORD_SHOOT.get() : Dmc5Sounds.SUMMONED_SWORD_SHOOT2.get(), summonedSword.getSoundSource(), 1, 1);
        summonedSword.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$static$5", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private static void wrapSpiralSwordsAppear(LivingEntity instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original, @Local(name = "spiralSwords") EntitySpiralSwords spiralSwords, @Local(name = "i") int i) {
        if (i == 0) {
            instance.level().playSound(null, instance.getX(), instance.getY(), instance.getZ(), Dmc5Sounds.SUMMONED_SWORD_SPIRAL_APPEAR.get(), spiralSwords.getSoundSource(), 1, 1);
        }
        spiralSwords.setSilent(true);
    }
    
    @Inject(method = "lambda$static$6", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V", shift = At.Shift.AFTER, remap = false), remap = false)
    private static void wrapSpiralSwordsShoot(LivingEntity livingEntity, Double damage, Integer count, CallbackInfo ci) {
        livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), Dmc5Sounds.SUMMONED_SWORD_SPIRAL_SHOOT.get(), livingEntity.getSoundSource(), 1, 1);
    }
    
    @WrapOperation(method = "lambda$static$7", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private static void wrapStormSwordsAppear(LivingEntity instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original, @Local(ordinal = 1, argsOnly = true) LivingEntity target, @Local(name = "stormSwords") EntityStormSwords stormSwords, @Local(name = "i") int i) {
        if (i == 0) {
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), Dmc5Sounds.SUMMONED_SWORD_STORM_APPEAR.get(), stormSwords.getSoundSource(), 1, 1);
            stormSwords.getPersistentData().putBoolean(TruePowerDmc5Sfx.STORM_SWORDS_SOUND_KEY, true);
        }
        stormSwords.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$static$9", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private static void wrapBlisteringSwordsAppear(LivingEntity instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original, @Local(name = "blisteringSwords") EntityBlisteringSwords blisteringSwords, @Local(name = "i") int i) {
        if (i == 0) {
            instance.level().playSound(null, instance.getX(), instance.getY(), instance.getZ(), Dmc5Sounds.SUMMONED_SWORD_BLISTERING_APPEAR.get(), blisteringSwords.getSoundSource(), 1, 1);
        }
        blisteringSwords.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$static$11", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private static void wrapHeavyRainSwordsAppear(LivingEntity instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original, @Local(name = "heavyRainSwords") EntityHeavyRainSwords heavyRainSwords) {
        heavyRainSwords.setSilent(true);
    }
    
    @WrapOperation(method = "lambda$static$11", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", ordinal = 0), remap = false)
    private static boolean wrapHeavyRainSwordsAppear(Level instance, Entity entity, Operation<Boolean> original, @Local(name = "rainSwords") EntityHeavyRainSwords rainSwords) {
        rainSwords.level().playSound(null, rainSwords.getX(), rainSwords.getY() - 7, rainSwords.getZ(), Dmc5Sounds.SUMMONED_SWORD_HEAVY_RAIN_APPEAR.get(), rainSwords.getSoundSource(), 1, 1);
        rainSwords.setSilent(true);
        return original.call(instance, entity);
    }
}
