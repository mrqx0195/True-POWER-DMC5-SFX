package net.mrqx.slashblade.sfx.dmc5;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.mrqx.slashblade.sfx.dmc5.data.combo.ComboSoundManager;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

@Mod(TruePowerDmc5Sfx.MODID)
public class TruePowerDmc5Sfx {
    public static final String MODID = "true_power_dmc5_sfx";
    public static final Logger LOGGER = LogUtils.getLogger();
    
    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
    
    public TruePowerDmc5Sfx(IEventBus modEventBus, ModContainer container) {
        Dmc5Sounds.SOUND_EVENTS.register(modEventBus);
        
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(ComboSoundManager.INSTANCE));
    }
}
