package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.IShootable;
import mods.flammpfeil.slashblade.entity.Projectile;
import mods.flammpfeil.slashblade.util.TargetSelector;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAbstractSummonedSword.class)
public abstract class MixinEntityAbstractSummonedSword extends Projectile implements IShootable {
    protected MixinEntityAbstractSummonedSword(EntityType<? extends net.minecraft.world.entity.projectile.Projectile> p_37248_, Level p_37249_) {
        super(p_37248_, p_37249_);
    }
    
    @WrapOperation(method = "burst()V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/entity/EntityAbstractSummonedSword;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"), remap = false)
    private void wrapPlaySound(EntityAbstractSummonedSword instance, SoundEvent soundEvent, float volume, float pitch, Operation<Void> original) {
        if (TargetSelector.getTargettableEntitiesWithinAABB(this.level(), 2, this).stream().filter(e -> e instanceof LivingEntity).toList().isEmpty()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), Dmc5Sounds.SUMMONED_SWORD_BREAK.get(), this.getSoundSource(), 1, 1);
        } else {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), Dmc5Sounds.SUMMONED_SWORD_BREAK_HIT.get(), this.getSoundSource(), 1, 1);
        }
    }
}
