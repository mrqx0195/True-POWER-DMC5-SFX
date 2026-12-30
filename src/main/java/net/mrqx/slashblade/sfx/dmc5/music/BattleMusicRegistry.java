package net.mrqx.slashblade.sfx.dmc5.music;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

@EventBusSubscriber(modid = TruePowerDmc5Sfx.MODID)
public final class BattleMusicRegistry {
    public static final ResourceKey<Registry<BattleMusicDefinition>> REGISTRY_KEY =
        ResourceKey.createRegistryKey(TruePowerDmc5Sfx.prefix("battle_music"));
    
    public static final ResourceLocation BURY_THE_LIGHT = TruePowerDmc5Sfx.prefix("bury_the_light");
    public static final ResourceLocation DEVIL_TRIGGER = TruePowerDmc5Sfx.prefix("devil_trigger");
    public static final ResourceLocation SUBHUMAN = TruePowerDmc5Sfx.prefix("subhuman");
    public static final ResourceLocation CRIMSON_CLOUD = TruePowerDmc5Sfx.prefix("crimson_cloud");
    
    @SubscribeEvent
    public static void onNewDataPackRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(
            REGISTRY_KEY,
            BattleMusicDefinition.CODEC,
            BattleMusicDefinition.CODEC
        );
    }
}
