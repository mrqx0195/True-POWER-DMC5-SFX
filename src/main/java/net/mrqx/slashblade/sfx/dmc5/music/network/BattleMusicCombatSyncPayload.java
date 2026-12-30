package net.mrqx.slashblade.sfx.dmc5.music.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;

import java.util.List;

/**
 * Server-to-client synchronization packet carrying authoritative combat targeting,
 * 5-tick damage-engagement confirmation, and true-death signals for the local player.
 */
public record BattleMusicCombatSyncPayload(
    List<Integer> targetingEntityIds,
    boolean dealtDamageTargetAny,
    boolean dealtDamageTargetSelf,
    boolean playerDied
) implements CustomPacketPayload {
    public static final Type<BattleMusicCombatSyncPayload> TYPE =
        new Type<>(TruePowerDmc5Sfx.prefix("battle_music_combat_sync"));

    public static final StreamCodec<ByteBuf, BattleMusicCombatSyncPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()),
        BattleMusicCombatSyncPayload::targetingEntityIds,
        ByteBufCodecs.BOOL,
        BattleMusicCombatSyncPayload::dealtDamageTargetAny,
        ByteBufCodecs.BOOL,
        BattleMusicCombatSyncPayload::dealtDamageTargetSelf,
        ByteBufCodecs.BOOL,
        BattleMusicCombatSyncPayload::playerDied,
        BattleMusicCombatSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
