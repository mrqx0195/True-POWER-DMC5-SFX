package net.mrqx.slashblade.sfx.dmc5.event;

import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.mrqx.sbr_core.events.ComboStateRegistryEvent;
import net.mrqx.slashblade.sfx.dmc5.data.combo.ComboSoundEntry;
import net.mrqx.slashblade.sfx.dmc5.data.combo.ComboSoundManager;
import net.mrqx.slashblade.sfx.dmc5.mixin.AccessorComboStateBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.List;

@EventBusSubscriber
public final class ComboModifyHandler {
    @SubscribeEvent
    public static void onComboStateRegistryEvent(ComboStateRegistryEvent event) {
        ComboState.Builder builder = event.getBuilder();
        builder.addTickAction(ComboModifyHandler::soundTick);
        builder.clickAction(((AccessorComboStateBuilder) builder).getClickAction().andThen(ComboModifyHandler::soundClick));
    }
    
    public static void soundTick(LivingEntity livingEntity) {
        if (livingEntity.level().isClientSide) {
            return;
        }
        long elapsed = ComboState.getElapsed(livingEntity);
        int adjustElapsed = (int) elapsed - 1;
        BladeStateAccess.of(livingEntity.getMainHandItem()).ifPresent(state -> {
            ResourceLocation comboId = state.getComboSeq();
            if (comboId == null) {
                return;
            }
            List<ComboSoundEntry.TickSound> sounds = ComboSoundManager.INSTANCE.getSounds(comboId);
            if (state.getLastProcessedComboTick() == -1L || state.getLastProcessedComboTick() == (long) adjustElapsed) {
                for (ComboSoundEntry.TickSound tickSound : sounds) {
                    if (tickSound.tick() == adjustElapsed && !(tickSound.tick() == -1)) {
                        SoundEvent event = BuiltInRegistries.SOUND_EVENT.get(tickSound.sound());
                        if (event != null) {
                            livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                                event, livingEntity.getSoundSource(), tickSound.volume(), tickSound.pitch());
                        }
                    }
                }
            }
        });
    }
    
    
    public static void soundClick(LivingEntity livingEntity) {
        if (livingEntity.level().isClientSide) {
            return;
        }
        BladeStateAccess.of(livingEntity.getMainHandItem()).ifPresent(state -> {
            ResourceLocation comboId = state.getComboSeq();
            if (comboId == null) {
                return;
            }
            List<ComboSoundEntry.TickSound> sounds = ComboSoundManager.INSTANCE.getSounds(comboId);
            for (ComboSoundEntry.TickSound tickSound : sounds) {
                if (tickSound.tick() == -1) {
                    SoundEvent event = BuiltInRegistries.SOUND_EVENT.get(tickSound.sound());
                    if (event != null) {
                        livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                            event, livingEntity.getSoundSource(), tickSound.volume(), tickSound.pitch());
                    }
                }
            }
        });
    }
}
