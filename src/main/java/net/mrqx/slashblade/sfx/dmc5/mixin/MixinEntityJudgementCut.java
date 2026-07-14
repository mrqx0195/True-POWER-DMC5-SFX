package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mods.flammpfeil.slashblade.entity.EntityJudgementCut;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import net.mrqx.slashblade.sfx.dmc5.util.IJudgementCut;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityJudgementCut.class)
public abstract class MixinEntityJudgementCut extends Projectile implements IJudgementCut {
    @Unique
    private SoundEvent true_power_dmc5_sfx$judgementCutSound;
    
    protected MixinEntityJudgementCut(EntityType<? extends net.minecraft.world.entity.projectile.Projectile> p_37248_, Level p_37249_) {
        super(p_37248_, p_37249_);
    }
    
    @Shadow(remap = false)
    public abstract boolean getIsCritical();
    
    @Override
    public void true_power_dmc5_sfx$setJudgementCutSound(@NotNull SoundEvent judgementCutSound) {
        this.true_power_dmc5_sfx$judgementCutSound = judgementCutSound;
    }
    
    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("RETURN"))
    private void injectInit(EntityType<? extends Projectile> entityTypeIn, Level worldIn, CallbackInfo ci) {
        this.true_power_dmc5_sfx$setJudgementCutSound(Dmc5Sounds.JUDGEMENT_CUT_EXTRA.get());
    }
    
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void injectTick(CallbackInfo ci) {
        if (this.tickCount == 1) {
            this.playSound(this.true_power_dmc5_sfx$judgementCutSound, this.getIsCritical() ? 5f : 2.5f, 1);
        }
    }
    
    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/entity/EntityJudgementCut;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"))
    private static void wrapPlaySound(EntityJudgementCut instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original) {
        // Do nothing
    }
    
    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean wrapAddFreshEntity(Level instance, Entity entity, Operation<Boolean> original) {
        entity.setSilent(true);
        return original.call(instance, entity);
    }
}
