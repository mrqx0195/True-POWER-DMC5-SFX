package net.mrqx.slashblade.sfx.dmc5.client.music;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.client.music.audio.OggPcmCache;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid = TruePowerDmc5Sfx.MODID, value = Dist.CLIENT)
public final class BattleMusicClientHandler {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        BattleMusicManager.INSTANCE.tick(Minecraft.getInstance());
    }
    
    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        BattleMusicManager.INSTANCE.onRenderFrame(Minecraft.getInstance());
    }
    
    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BattleMusicManager.INSTANCE.onDisconnect();
    }
    
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onSelectMusic(SelectMusicEvent event) {
        if (BattleMusicManager.INSTANCE.shouldSuppressVanillaMusic()) {
            event.setMusic(null);
        }
    }
    
    @SubscribeEvent
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> {
            OggPcmCache.INSTANCE.clear();
            BattleMusicManager.INSTANCE.onResourceReload();
        });
    }
}
