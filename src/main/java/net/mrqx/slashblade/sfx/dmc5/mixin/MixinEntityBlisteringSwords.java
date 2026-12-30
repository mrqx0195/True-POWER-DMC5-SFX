package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mods.flammpfeil.slashblade.entity.EntityAbstractSummonedSword;
import mods.flammpfeil.slashblade.entity.EntityBlisteringSwords;
import mods.flammpfeil.slashblade.entity.Projectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityBlisteringSwords.class)
public abstract class MixinEntityBlisteringSwords extends EntityAbstractSummonedSword {
    public MixinEntityBlisteringSwords(EntityType<? extends Projectile> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
    }
    
    @WrapOperation(method = "rideTick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;playNotifySound(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private void wrapBlisteringSwordsAppear(ServerPlayer instance, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original) {
        this.playSound(Dmc5Sounds.SUMMONED_SWORD_BLISTERING_APPEAR.get(), 1, 1);
    }
}
