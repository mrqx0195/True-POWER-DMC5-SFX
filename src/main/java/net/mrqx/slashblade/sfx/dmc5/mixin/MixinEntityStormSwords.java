package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.EntityStormSwords;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityStormSwords.class)
public abstract class MixinEntityStormSwords extends EntityAbstractSummonedSword {
    public MixinEntityStormSwords(EntityType<? extends Projectile> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
    }
    
    @Inject(method = "rideTick()V", at = @At(value = "INVOKE", target = "Lmods/flammpfeil/slashblade/entity/EntityStormSwords;shoot(DDDFF)V", remap = false))
    private void injectRideTick(CallbackInfo ci, @Local(name = "target") Entity target) {
        if (this.getPersistentData().getBoolean(TruePowerDmc5Sfx.STORM_SWORDS_SOUND_KEY)) {
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), Dmc5Sounds.SUMMONED_SWORD_STORM_SHOOT.get(), this.getSoundSource(), 1, 1);
        }
    }
}
