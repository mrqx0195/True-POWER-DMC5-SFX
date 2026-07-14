package net.mrqx.slashblade.sfx.dmc5;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.mrqx.slashblade.sfx.dmc5.data.combo.ComboSoundManager;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import org.slf4j.Logger;

@Mod(TruePowerDmc5Sfx.MODID)
public class TruePowerDmc5Sfx {
    public static final String MODID = "true_power_dmc5_sfx";
    public static final Logger LOGGER = LogUtils.getLogger();
    
    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
    
    public TruePowerDmc5Sfx(FMLJavaModLoadingContext context) {
        Dmc5Sounds.SOUND_EVENTS.register(context.getModEventBus());
        
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(ComboSoundManager.INSTANCE));
    }
}
