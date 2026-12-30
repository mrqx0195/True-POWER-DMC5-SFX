package net.mrqx.slashblade.sfx.dmc5.client.music;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.mrqx.slashblade.sfx.dmc5.music.network.BattleMusicCombatSyncPayload;

/**
 * Holds the latest server-synced combat signals on the client.
 * Intentionally free of client-only Minecraft classes so networking can reference it safely.
 */
public final class ClientCombatState {
    public static final ClientCombatState INSTANCE = new ClientCombatState();
    
    private final IntSet targetingEntityIds = new IntOpenHashSet();
    private boolean receivedSync;
    private boolean pendingDealtDamageAny;
    private boolean pendingDealtDamageSelf;
    private boolean pendingPlayerDied;
    
    public synchronized void applySync(BattleMusicCombatSyncPayload payload) {
        this.receivedSync = true;
        this.targetingEntityIds.clear();
        this.targetingEntityIds.addAll(payload.targetingEntityIds());
        if (payload.dealtDamageTargetAny()) {
            this.pendingDealtDamageAny = true;
        }
        if (payload.dealtDamageTargetSelf()) {
            this.pendingDealtDamageSelf = true;
        }
        if (payload.playerDied()) {
            this.pendingPlayerDied = true;
        }
    }
    
    public synchronized boolean hasReceivedServerSync() {
        return this.receivedSync;
    }
    
    public synchronized int[] snapshotTargetingIds() {
        return this.targetingEntityIds.toIntArray();
    }
    
    public synchronized boolean consumeDealtDamage(boolean requireSelf) {
        boolean value = requireSelf ? this.pendingDealtDamageSelf : this.pendingDealtDamageAny;
        this.pendingDealtDamageAny = false;
        this.pendingDealtDamageSelf = false;
        return value;
    }
    
    public synchronized boolean consumePlayerDied() {
        boolean value = this.pendingPlayerDied;
        this.pendingPlayerDied = false;
        return value;
    }
    
    public synchronized void clear() {
        this.receivedSync = false;
        this.targetingEntityIds.clear();
        this.pendingDealtDamageAny = false;
        this.pendingDealtDamageSelf = false;
        this.pendingPlayerDied = false;
    }
}
