package net.mrqx.slashblade.sfx.dmc5.music.network;

import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.client.music.ClientCombatState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TruePowerDmc5Sfx.MODID)
public final class BattleMusicNetworking {
    private static final String PROTOCOL_VERSION = "1";
    
    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION).optional();
        registrar.playToClient(
            BattleMusicCombatSyncPayload.TYPE,
            BattleMusicCombatSyncPayload.STREAM_CODEC,
            BattleMusicNetworking::handleCombatSync
        );
    }
    
    private static void handleCombatSync(BattleMusicCombatSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientCombatState.INSTANCE.applySync(payload));
    }
}
