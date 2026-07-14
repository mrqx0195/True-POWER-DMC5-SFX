package net.mrqx.slashblade.sfx.dmc5.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import mods.flammpfeil.slashblade.entity.EntityJudgementCut;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.slasharts.JudgementCut;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import net.mrqx.slashblade.sfx.dmc5.util.IJudgementCut;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(JudgementCut.class)
public abstract class MixinJudgementCut {
    @WrapOperation(method = "doJudgementCut(Lnet/minecraft/world/entity/LivingEntity;)Lmods/flammpfeil/slashblade/entity/EntityJudgementCut;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"), remap = false)
    private static void wrapDoJudgementCut(Level instance, Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true) LivingEntity user, @Local(name = "jc") EntityJudgementCut jc) {
        original.call(instance, player, x, y, z, Dmc5Sounds.YAMATO_IAI_WSH_01.get(), category, 1f, 1f);
        user.getCapability(ItemSlashBlade.INPUT_STATE).ifPresent(state ->
            state.getScheduler().schedule("judgement_cut_battou_pre_01", 0,
                (entity, manager, gameTime) ->
                    entity.level().playSound(null, x, y, z, Dmc5Sounds.BATTOU_PRE_01.get(), category, 1, 1)
            ));
        if (jc instanceof IJudgementCut iJudgementCut) {
            iJudgementCut.true_power_dmc5_sfx$setJudgementCutSound(jc.getIsCritical() ? Dmc5Sounds.JUDGEMENT_CUT_JUST.get() : Dmc5Sounds.JUDGEMENT_CUT.get());
        }
    }
    
    @Inject(method = "doJudgementCutJust(Lnet/minecraft/world/entity/LivingEntity;)Lmods/flammpfeil/slashblade/entity/EntityJudgementCut;", at = @At("RETURN"), remap = false)
    private static void injectDoJudgementCutJust(LivingEntity user, CallbackInfoReturnable<EntityJudgementCut> cir) {
        EntityJudgementCut judgementCut = cir.getReturnValue();
        if (judgementCut instanceof IJudgementCut iJudgementCut) {
            iJudgementCut.true_power_dmc5_sfx$setJudgementCutSound(judgementCut.getIsCritical() ? Dmc5Sounds.JUDGEMENT_CUT_JUST.get() : Dmc5Sounds.JUDGEMENT_CUT.get());
        }
    }
}
