package net.mrqx.slashblade.sfx.dmc5.music.network;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Targeting;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

/**
 * Tracks server-side mob targeting, 5-tick damage-engagement windows, and true player deaths,
 * syncing compact updates to each connected client.
 */
@EventBusSubscriber(modid = TruePowerDmc5Sfx.MODID)
public final class ServerCombatTracker {
    private static final long DAMAGE_TARGET_WINDOW_TICKS = 5L;
    private static final int FULL_RECONCILE_INTERVAL_TICKS = 5;
    
    private static final Map<UUID, PlayerTrackerState> PLAYER_STATES = new HashMap<>();
    private static int tickCounter = 0;
    
    private static PlayerTrackerState stateOf(ServerPlayer player) {
        return PLAYER_STATES.computeIfAbsent(player.getUUID(), k -> new PlayerTrackerState());
    }
    
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        int entityId = entity.getId();
        LivingEntity oldTarget = (entity instanceof Targeting targeting) ? targeting.getTarget() : null;
        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        
        if ((oldTarget instanceof ServerPlayer oldPlayer) && !oldPlayer.equals(newTarget)) {
            PlayerTrackerState state = PLAYER_STATES.get(oldPlayer.getUUID());
            if ((state != null) && state.targetingIds.remove(entityId)) {
                state.dirty = true;
            }
        }
        if ((newTarget instanceof ServerPlayer newPlayer) && entity.isAlive()) {
            PlayerTrackerState state = stateOf(newPlayer);
            if (state.targetingIds.add(entityId)) {
                state.dirty = true;
            }
        }
        
        if (newTarget != null) {
            notifyPendingDamageTargetAcquired(entityId, newTarget);
        }
    }
    
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || (event.getNewDamage() <= 0.0F)) {
            return;
        }
        Entity sourceEntity = event.getSource().getEntity();
        if (!(sourceEntity instanceof ServerPlayer attacker) || victim.equals(attacker)) {
            return;
        }
        
        PlayerTrackerState state = stateOf(attacker);
        int victimId = victim.getId();
        
        if (victim.isDeadOrDying()) {
            // One-shot kill: if any other mob is targeting this player, confirm combat engagement.
            if (hasOtherTargeter(state, victimId)) {
                state.dealtDamageAny = true;
                state.dealtDamageSelf = true;
                state.dirty = true;
            }
            return;
        }
        
        LivingEntity currentTarget = (victim instanceof Targeting targeting) ? targeting.getTarget() : null;
        if (currentTarget != null) {
            state.dealtDamageAny = true;
            if (currentTarget.equals(attacker)) {
                state.dealtDamageSelf = true;
                state.dirty = true;
                return;
            }
            state.dirty = true;
            // Victim is targeting someone else; still watch 5 ticks in case aggro switches to attacker.
            state.addPendingDamage(victimId, victim.level().getGameTime() + DAMAGE_TARGET_WINDOW_TICKS, true);
        } else {
            state.addPendingDamage(victimId, victim.level().getGameTime() + DAMAGE_TARGET_WINDOW_TICKS, false);
        }
    }
    
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        if (entity instanceof ServerPlayer player) {
            // Totem of Undying runs before LivingDeathEvent; revive mods cancel LivingDeathEvent.
            if (player.isDeadOrDying()) {
                PlayerTrackerState state = stateOf(player);
                state.playerDied = true;
                state.dirty = true;
                sendUpdate(player, state);
            }
            return;
        }
        int entityId = entity.getId();
        for (PlayerTrackerState state : PLAYER_STATES.values()) {
            if (state.targetingIds.remove(entityId)) {
                state.dirty = true;
            }
            checkPendingDamageVictimDied(state, entityId);
        }
    }
    
    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        int entityId = event.getEntity().getId();
        for (PlayerTrackerState state : PLAYER_STATES.values()) {
            if (state.targetingIds.remove(entityId)) {
                state.dirty = true;
            }
        }
    }
    
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PLAYER_STATES.remove(event.getEntity().getUUID());
    }
    
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        PlayerTrackerState state = PLAYER_STATES.get(event.getEntity().getUUID());
        if (state != null) {
            state.targetingIds.clear();
            state.pendingDamages.clear();
            state.dirty = true;
        }
    }
    
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PLAYER_STATES.clear();
        tickCounter = 0;
    }
    
    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            return;
        }
        
        tickCounter++;
        boolean reconcile = (tickCounter % FULL_RECONCILE_INTERVAL_TICKS) == 0;
        
        if (reconcile) {
            reconcileTargetingSets(server, players);
        }
        
        for (ServerPlayer player : players) {
            PlayerTrackerState state = stateOf(player);
            pollPendingDamages(player, state);
            if (state.dirty) {
                sendUpdate(player, state);
            }
        }
    }
    
    private static void reconcileTargetingSets(MinecraftServer server, List<ServerPlayer> players) {
        Map<UUID, IntSet> fresh = new HashMap<>(players.size());
        for (ServerPlayer player : players) {
            fresh.put(player.getUUID(), new IntOpenHashSet());
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level.players().isEmpty()) {
                continue;
            }
            for (Entity entity : level.getAllEntities()) {
                if ((entity instanceof Targeting targeting) && entity.isAlive() && !entity.isRemoved()) {
                    LivingEntity target = targeting.getTarget();
                    if ((target instanceof ServerPlayer player) && target.level().equals(level)) {
                        IntSet set = fresh.get(player.getUUID());
                        if (set != null) {
                            set.add(entity.getId());
                        }
                    }
                }
            }
        }
        for (ServerPlayer player : players) {
            PlayerTrackerState state = stateOf(player);
            IntSet next = fresh.get(player.getUUID());
            if ((next != null) && !state.targetingIds.equals(next)) {
                state.targetingIds.clear();
                state.targetingIds.addAll(next);
                state.dirty = true;
            }
        }
    }
    
    private static void pollPendingDamages(ServerPlayer player, PlayerTrackerState state) {
        if (state.pendingDamages.isEmpty()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        Iterator<PendingDamage> it = state.pendingDamages.iterator();
        while (it.hasNext()) {
            PendingDamage pending = it.next();
            Entity entity = level.getEntity(pending.victimId);
            if ((entity instanceof Targeting targeting) && entity.isAlive()) {
                LivingEntity target = targeting.getTarget();
                if (target != null) {
                    if (!pending.anyTriggered) {
                        state.dealtDamageAny = true;
                        state.dirty = true;
                        pending.anyTriggered = true;
                    }
                    if (target.equals(player)) {
                        state.dealtDamageSelf = true;
                        state.dirty = true;
                        it.remove();
                        continue;
                    }
                }
            } else if ((entity == null) || !entity.isAlive()) {
                if (hasOtherTargeter(state, pending.victimId)) {
                    state.dealtDamageAny = true;
                    state.dealtDamageSelf = true;
                    state.dirty = true;
                }
                it.remove();
                continue;
            }
            if (now > pending.expiryTick) {
                it.remove();
            }
        }
    }
    
    private static void notifyPendingDamageTargetAcquired(int victimId, LivingEntity newTarget) {
        for (Map.Entry<UUID, PlayerTrackerState> entry : PLAYER_STATES.entrySet()) {
            PlayerTrackerState state = entry.getValue();
            if (state.pendingDamages.isEmpty()) {
                continue;
            }
            Iterator<PendingDamage> it = state.pendingDamages.iterator();
            while (it.hasNext()) {
                PendingDamage pending = it.next();
                if (pending.victimId != victimId) {
                    continue;
                }
                if (!pending.anyTriggered) {
                    state.dealtDamageAny = true;
                    state.dirty = true;
                    pending.anyTriggered = true;
                }
                if (newTarget.getUUID().equals(entry.getKey())) {
                    state.dealtDamageSelf = true;
                    state.dirty = true;
                    it.remove();
                }
            }
        }
    }
    
    private static void checkPendingDamageVictimDied(PlayerTrackerState state, int victimId) {
        if (state.pendingDamages.isEmpty()) {
            return;
        }
        Iterator<PendingDamage> it = state.pendingDamages.iterator();
        while (it.hasNext()) {
            PendingDamage pending = it.next();
            if (pending.victimId == victimId) {
                if (hasOtherTargeter(state, victimId)) {
                    state.dealtDamageAny = true;
                    state.dealtDamageSelf = true;
                    state.dirty = true;
                }
                it.remove();
            }
        }
    }
    
    private static boolean hasOtherTargeter(PlayerTrackerState state, int excludeEntityId) {
        if (state.targetingIds.isEmpty()) {
            return false;
        }
        if (state.targetingIds.size() > 1) {
            return true;
        }
        return !state.targetingIds.contains(excludeEntityId);
    }
    
    private static void sendUpdate(ServerPlayer player, PlayerTrackerState state) {
        if (!player.connection.hasChannel(BattleMusicCombatSyncPayload.TYPE)) {
            state.clearPulses();
            state.dirty = false;
            return;
        }
        List<Integer> ids = new ArrayList<>(state.targetingIds.size());
        ids.addAll(state.targetingIds);
        BattleMusicCombatSyncPayload payload = new BattleMusicCombatSyncPayload(
            ids,
            state.dealtDamageAny,
            state.dealtDamageSelf,
            state.playerDied
        );
        state.clearPulses();
        state.dirty = false;
        PacketDistributor.sendToPlayer(player, payload);
    }
    
    private static final class PendingDamage {
        final int victimId;
        final long expiryTick;
        boolean anyTriggered;
        
        PendingDamage(int victimId, long expiryTick, boolean anyTriggered) {
            this.victimId = victimId;
            this.expiryTick = expiryTick;
            this.anyTriggered = anyTriggered;
        }
    }
    
    private static final class PlayerTrackerState {
        final IntSet targetingIds = new IntOpenHashSet();
        final List<PendingDamage> pendingDamages = new ArrayList<>();
        boolean dealtDamageAny;
        boolean dealtDamageSelf;
        boolean playerDied;
        boolean dirty;
        
        void addPendingDamage(int victimId, long expiryTick, boolean anyTriggered) {
            for (PendingDamage existing : this.pendingDamages) {
                if (existing.victimId == victimId) {
                    if (expiryTick > existing.expiryTick) {
                        // Refresh window on repeated hits
                        this.pendingDamages.remove(existing);
                        this.pendingDamages.add(new PendingDamage(victimId, expiryTick, anyTriggered || existing.anyTriggered));
                    }
                    return;
                }
            }
            this.pendingDamages.add(new PendingDamage(victimId, expiryTick, anyTriggered));
        }
        
        void clearPulses() {
            this.dealtDamageAny = false;
            this.dealtDamageSelf = false;
            this.playerDied = false;
        }
    }
}
