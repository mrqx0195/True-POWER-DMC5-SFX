package net.mrqx.slashblade.sfx.dmc5.event;

import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.mrqx.sbr_core.events.ComboStateRegistryEvent;
import net.mrqx.slashblade.sfx.dmc5.data.combo.ComboSoundEntry;
import net.mrqx.slashblade.sfx.dmc5.data.combo.ComboSoundManager;
import net.mrqx.slashblade.sfx.dmc5.mixin.AccessorComboStateBuilder;

import java.util.List;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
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
        livingEntity.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            ResourceLocation comboId = state.getComboSeq();
            if (comboId == null) {
                return;
            }
            List<ComboSoundEntry.TickSound> sounds = ComboSoundManager.INSTANCE.getSounds(comboId);
            for (ComboSoundEntry.TickSound tickSound : sounds) {
                if (tickSound.tick() == elapsed && !(tickSound.tick() == -1)) {
                    SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(tickSound.sound());
                    if (event != null) {
                        livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                            event, livingEntity.getSoundSource(), tickSound.volume(), tickSound.pitch());
                    }
                }
            }
        });
    }
    
    
    public static void soundClick(LivingEntity livingEntity) {
        if (livingEntity.level().isClientSide) {
            return;
        }
        livingEntity.getMainHandItem().getCapability(ItemSlashBlade.BLADESTATE).ifPresent(state -> {
            ResourceLocation comboId = state.getComboSeq();
            if (comboId == null) {
                return;
            }
            List<ComboSoundEntry.TickSound> sounds = ComboSoundManager.INSTANCE.getSounds(comboId);
            for (ComboSoundEntry.TickSound tickSound : sounds) {
                if (tickSound.tick() == -1) {
                    SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(tickSound.sound());
                    if (event != null) {
                        livingEntity.level().playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                            event, livingEntity.getSoundSource(), tickSound.volume(), tickSound.pitch());
                    }
                }
            }
        });
    }
}
