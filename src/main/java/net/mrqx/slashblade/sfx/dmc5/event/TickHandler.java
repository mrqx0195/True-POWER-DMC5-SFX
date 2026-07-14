package net.mrqx.slashblade.sfx.dmc5.event;

import com.google.common.collect.ImmutableRangeMap;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.slasharts.SlashArts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Objects;

@Mod.EventBusSubscriber
public final class TickHandler {
    public static final String CHARGED_SOUND_FLAG_KEY = TruePowerDmc5Sfx.MODID + ".charged_sound_flag";
    
    @SubscribeEvent
    public static void onTick(SlashBladeEvent.UpdateEvent event) {
        if (event.getEntity() instanceof LivingEntity livingEntity && !livingEntity.level().isClientSide && livingEntity.isUsingItem()) {
            CompoundTag persistentData = livingEntity.getPersistentData();
            ItemStack blade = event.getBlade();
            ISlashBladeState state = event.getSlashBladeState();
            int elapsed = blade.getUseDuration() - livingEntity.getUseItemRemainingTicks();
            SlashArts.ArtsType chargeAction = doFakeChargeAction(state, livingEntity, elapsed);
            if (chargeAction == SlashArts.ArtsType.Success) {
                if (!persistentData.getBoolean(CHARGED_SOUND_FLAG_KEY)) {
                    persistentData.putBoolean(CHARGED_SOUND_FLAG_KEY, true);
                    livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                        Dmc5Sounds.SA_CHARGED.get(), livingEntity.getSoundSource(), 1, 1);
                }
            } else {
                persistentData.putBoolean(CHARGED_SOUND_FLAG_KEY, false);
            }
        }
    }
    
    /**
     * @see ISlashBladeState#doChargeAction(LivingEntity, int)
     */
    @Nullable
    public static SlashArts.ArtsType doFakeChargeAction(ISlashBladeState state, LivingEntity user, int elapsed) {
        if (elapsed <= 2) {
            return SlashArts.ArtsType.Fail;
        }
        
        if (state.isBroken() || state.isSealed()) {
            return SlashArts.ArtsType.Fail;
        }
        
        Map.Entry<Integer, ResourceLocation> currentloc = state.resolvCurrentComboStateTicks(user);
        
        ComboState current = ComboStateRegistry.REGISTRY.get().getValue(currentloc.getValue());
        if (current == null) {
            return SlashArts.ArtsType.Fail;
        }
        
        if (!Objects.equals(ComboStateRegistry.NONE.getId(), currentloc.getValue())
            && Objects.equals(current.getNext(user), currentloc.getValue())) {
            return SlashArts.ArtsType.Fail;
        }
        
        int fullChargeTicks = state.getFullChargeTicks(user);
        int justReceptionSpan = SlashArts.getJustReceptionSpan(user);
        int justChargePeriod = fullChargeTicks + justReceptionSpan;
        
        RangeMap<Integer, SlashArts.ArtsType> charge_accept = ImmutableRangeMap.<Integer, SlashArts.ArtsType>builder()
            .put(Range.lessThan(fullChargeTicks), SlashArts.ArtsType.Fail)
            .put(Range.closedOpen(fullChargeTicks, justChargePeriod), SlashArts.ArtsType.Jackpot)
            .put(Range.atLeast(justChargePeriod), SlashArts.ArtsType.Success).build();
        
        SlashArts.ArtsType type = charge_accept.get(elapsed);
        
        if (type != SlashArts.ArtsType.Jackpot) {
            SlashArts.ArtsType result = current.releaseAction(user, currentloc.getKey());
            
            if (result != SlashArts.ArtsType.Fail) {
                type = result;
            }
        }
        
        return type;
    }
}
