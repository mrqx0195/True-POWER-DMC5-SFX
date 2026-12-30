package net.mrqx.slashblade.sfx.dmc5.client.music;

import mods.flammpfeil.slashblade.capability.concentrationrank.CapabilityConcentrationRank;
import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.mrqx.slashblade.sfx.dmc5.client.music.audio.*;
import net.mrqx.slashblade.sfx.dmc5.config.TruePowerDmc5SfxClientConfig;
import net.mrqx.slashblade.sfx.dmc5.event.BattleMusicTickEvent;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicDefinition;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicPhase;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicRegistry;
import net.mrqx.slashblade.sfx.dmc5.music.SlashBladeHoldMode;
import net.mrqx.truepower.api.rank.IStylishRankView;
import net.mrqx.truepower.api.rank.StylishRankAccess;
import net.mrqx.truepower.api.rank.client.StylishAudioSpectrumBus;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Client-side controller for DMC5 dynamic battle music playback.
 * Evaluates entry/combat/outro/blacklist conditions each tick, posts {@link BattleMusicTickEvent},
 * and drives {@link DynamicBattleMusicMixer} + {@link BattleMusicSoundInstance}.
 */
public final class BattleMusicManager {
    public static final BattleMusicManager INSTANCE = new BattleMusicManager();
    
    private final Random mixerSeedRng = new Random();
    
    private BattleMusicPhase phase = BattleMusicPhase.IDLE;
    private int noTargeterTicks = 0;
    private boolean clientPlayerWasDead = false;
    
    @Nullable
    private ResourceLocation activeTrackId;
    @Nullable
    private DynamicBattleMusicMixer activeMixer;
    @Nullable
    private BattleMusicSoundInstance activeSound;
    
    @Nullable
    private String cachedBlacklistRaw;
    private EntityBlacklistMatcher cachedBlacklist = EntityBlacklistMatcher.EMPTY;
    
    @Nullable
    private ResourceLocation lastPrefetchedTrackId;
    
    public BattleMusicPhase getCurrentPhase() {
        return this.phase;
    }
    
    public boolean isPlaying() {
        return (this.activeMixer != null) && !this.activeMixer.isFinished() && (this.activeSound != null) && !this.activeSound.isStopped();
    }
    
    public boolean shouldSuppressVanillaMusic() {
        return TruePowerDmc5SfxClientConfig.SUPPRESS_VANILLA_MUSIC.get() && this.isPlaying();
    }
    
    public void onDisconnect() {
        this.stopPlaybackImmediate();
        this.phase = BattleMusicPhase.IDLE;
        this.noTargeterTicks = 0;
        this.clientPlayerWasDead = false;
        this.lastPrefetchedTrackId = null;
        ClientCombatState.INSTANCE.clear();
        OggPcmCache.INSTANCE.clear();
    }
    
    public void onResourceReload() {
        this.lastPrefetchedTrackId = null;
    }
    
    public void onRenderFrame(Minecraft mc) {
        BattleMusicStreamPump.INSTANCE.onRenderFrame(mc, this.activeSound);
    }
    
    public void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if ((level == null) || (player == null)) {
            if ((this.activeMixer != null) || (this.phase != BattleMusicPhase.IDLE)) {
                this.stopPlaybackImmediate();
                this.phase = BattleMusicPhase.IDLE;
                this.noTargeterTicks = 0;
                this.clientPlayerWasDead = false;
                ClientCombatState.INSTANCE.clear();
            }
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        
        // Reconcile natural completion or external sound-engine stop
        if (this.activeMixer != null) {
            SoundManager soundManager = mc.getSoundManager();
            boolean streamDone = this.activeMixer.isFinished();
            boolean soundGone = (this.activeSound == null) || this.activeSound.isStopped() || !soundManager.isActive(this.activeSound);
            if (streamDone || soundGone) {
                this.stopPlaybackImmediate();
                this.phase = BattleMusicPhase.IDLE;
            }
        }
        
        // 1. Evaluate raw combat & environment conditions
        boolean enabled = TruePowerDmc5SfxClientConfig.ENABLED.get();
        boolean holdingBlade = checkSlashBladeCondition(player, TruePowerDmc5SfxClientConfig.BLADE_HOLD_MODE.get());
        boolean hasTargeting = hasLoadedTargetingEntity(level, player);
        boolean dealtDamage = ClientCombatState.INSTANCE.consumeDealtDamage(TruePowerDmc5SfxClientConfig.REQUIRE_TARGET_SELF.get());
        boolean playerDied = this.checkPlayerDied(player);
        boolean blacklistedNearby = this.hasBlacklistedEntityNearby(level, player);
        
        long gameTime = level.getGameTime();
        float naturalRankLevel;
        IConcentrationRank.ConcentrationRanks naturalRank;
        if (StylishRankAccess.hasRankData(player)) {
            IStylishRankView rankView = StylishRankAccess.getView(player);
            naturalRankLevel = Math.max(0.0F, rankView.getStylishRankGauge());
            naturalRank = rankView.getStylishRank().toConcentrationRank();
        } else {
            IConcentrationRank rankCap = player.getData(CapabilityConcentrationRank.RANK_POINT.get());
            naturalRankLevel = Math.max(0.0F, rankCap.getRankLevel(gameTime));
            naturalRank = rankCap.getRank(gameTime);
        }
        if (naturalRank == null) {
            naturalRank = IConcentrationRank.ConcentrationRanks.NONE;
        }
        
        ResourceLocation configuredTrack = TruePowerDmc5SfxClientConfig.getTrackId();
        float configuredVolume = TruePowerDmc5SfxClientConfig.VOLUME.get().floatValue();
        boolean configuredRiser = TruePowerDmc5SfxClientConfig.ENABLE_RISER.get();
        float configuredFadeOut = TruePowerDmc5SfxClientConfig.BLACKLIST_FADE_OUT_SECONDS.get().floatValue();
        int graceTicks = TruePowerDmc5SfxClientConfig.DISENGAGE_GRACE_TICKS.get();
        
        // Warm up PCM decode cache in the background for the configured track when enabled
        if (enabled && !configuredTrack.equals(this.lastPrefetchedTrackId)) {
            resolveTrack(level, configuredTrack).ifPresent(resolved -> {
                OggPcmCache.INSTANCE.prepareTrack(resolved.id(), resolved.definition());
                this.lastPrefetchedTrackId = configuredTrack;
            });
        }
        
        // 2. Compute default desired phase from state machine rules
        boolean suppress = !enabled || blacklistedNearby;
        BattleMusicPhase desiredPhase = this.computeDefaultDesiredPhase(
            suppress,
            holdingBlade,
            hasTargeting,
            dealtDamage,
            playerDied,
            graceTicks
        );
        
        // 3. Fire per-tick public API event so other mods can inspect or override playback
        BattleMusicTickEvent event = new BattleMusicTickEvent(
            player,
            this.phase,
            this.isPlaying(),
            hasTargeting,
            holdingBlade,
            blacklistedNearby,
            dealtDamage,
            playerDied,
            naturalRank,
            naturalRankLevel,
            configuredTrack,
            desiredPhase,
            suppress,
            configuredRiser,
            configuredVolume,
            configuredFadeOut
        );
        NeoForge.EVENT_BUS.post(event);
        
        // 4. Apply resolved state from event
        if (event.isForceImmediateStop()) {
            this.stopPlaybackImmediate();
            this.phase = BattleMusicPhase.IDLE;
            this.noTargeterTicks = 0;
            return;
        }
        
        if (event.isSuppressPlayback()) {
            if ((this.activeMixer != null) && !this.activeMixer.isFinished()) {
                this.activeMixer.startFadeOut(event.getFadeOutSeconds());
                if (this.activeSound != null) {
                    this.activeSound.setVolume(event.getVolume());
                }
                if (this.activeMixer.isFinished()) {
                    this.stopPlaybackImmediate();
                    this.phase = BattleMusicPhase.IDLE;
                }
            } else {
                this.phase = BattleMusicPhase.IDLE;
            }
            return;
        }
        
        BattleMusicPhase targetPhase = event.getDesiredPhase();
        ResourceLocation requestedTrackId = event.getTrackId();
        float effectiveRank = event.getEffectiveRankLevel();
        boolean riserEnabled = event.isRiserEnabled();
        float volume = event.getVolume();
        
        if (targetPhase == BattleMusicPhase.IDLE) {
            if ((this.activeMixer != null) && !this.activeMixer.isFinished()) {
                this.activeMixer.startFadeOut(event.getFadeOutSeconds());
                if (this.activeSound != null) {
                    this.activeSound.setVolume(volume);
                }
                if (this.activeMixer.isFinished()) {
                    this.stopPlaybackImmediate();
                    this.phase = BattleMusicPhase.IDLE;
                }
            } else {
                this.phase = BattleMusicPhase.IDLE;
            }
            return;
        }
        
        Optional<ResolvedTrackEntry> resolvedOpt = resolveTrack(level, requestedTrackId);
        if (resolvedOpt.isEmpty()) {
            if (this.activeMixer != null) {
                this.stopPlaybackImmediate();
            }
            this.phase = BattleMusicPhase.IDLE;
            return;
        }
        ResolvedTrackEntry resolved = resolvedOpt.get();
        OggPcmCache.INSTANCE.prepareTrack(resolved.id(), resolved.definition());
        
        // Hot-swap track if config or event changed the active track mid-combat
        if ((this.activeMixer != null) && !resolved.id().equals(this.activeTrackId)) {
            this.stopPlaybackImmediate();
            this.phase = BattleMusicPhase.IDLE;
        }
        
        if ((this.activeMixer != null) && this.activeMixer.isFadingOut()) {
            this.activeMixer.cancelFadeOut();
        }
        
        if ((this.activeMixer == null) || this.activeMixer.isFinished()) {
            if ((targetPhase == BattleMusicPhase.INTRO) || (targetPhase == BattleMusicPhase.COMBAT)) {
                this.startNewPlayback(mc, resolved, targetPhase == BattleMusicPhase.INTRO, effectiveRank, riserEnabled, volume);
                this.phase = targetPhase;
            } else {
                this.phase = BattleMusicPhase.IDLE;
            }
            return;
        }
        
        // Active playback is running: push live rank, riser, and volume updates
        this.activeMixer.setTargetRankLevel(effectiveRank);
        this.activeMixer.setRiserEnabled(riserEnabled);
        if (this.activeSound != null) {
            this.activeSound.setVolume(volume);
        }
        
        if (targetPhase != this.phase) {
            if ((this.phase == BattleMusicPhase.INTRO) && (targetPhase == BattleMusicPhase.COMBAT)) {
                this.activeMixer.engage();
                this.phase = BattleMusicPhase.COMBAT;
            } else if ((this.phase == BattleMusicPhase.OUTRO) && (targetPhase == BattleMusicPhase.COMBAT)) {
                this.activeMixer.reengageFromOutro();
                this.phase = BattleMusicPhase.COMBAT;
            } else if (((this.phase == BattleMusicPhase.INTRO) || (this.phase == BattleMusicPhase.COMBAT)) && (targetPhase == BattleMusicPhase.OUTRO)) {
                this.activeMixer.disengage();
                this.phase = BattleMusicPhase.OUTRO;
            } else if (targetPhase == BattleMusicPhase.INTRO) {
                this.startNewPlayback(mc, resolved, true, effectiveRank, riserEnabled, volume);
                this.phase = BattleMusicPhase.INTRO;
            }
        }
    }
    
    private BattleMusicPhase computeDefaultDesiredPhase(
        boolean suppress,
        boolean holdingBlade,
        boolean hasTargeting,
        boolean dealtDamage,
        boolean playerDied,
        int graceTicks
    ) {
        if (suppress) {
            this.noTargeterTicks = 0;
            return this.phase;
        }
        
        switch (this.phase) {
            case IDLE -> {
                this.noTargeterTicks = 0;
                if (holdingBlade && hasTargeting && !playerDied) {
                    // If the player initiated combat with a hit that immediately aggroed a mob on the same tick,
                    // transition straight into COMBAT; otherwise start in INTRO.
                    return dealtDamage ? BattleMusicPhase.COMBAT : BattleMusicPhase.INTRO;
                }
                return BattleMusicPhase.IDLE;
            }
            case INTRO -> {
                if (playerDied) {
                    this.noTargeterTicks = 0;
                    return BattleMusicPhase.OUTRO;
                }
                if (!hasTargeting) {
                    this.noTargeterTicks++;
                    if (this.noTargeterTicks > graceTicks) {
                        this.noTargeterTicks = 0;
                        return BattleMusicPhase.OUTRO;
                    }
                    return BattleMusicPhase.INTRO;
                }
                this.noTargeterTicks = 0;
                if (dealtDamage) {
                    return BattleMusicPhase.COMBAT;
                }
                return BattleMusicPhase.INTRO;
            }
            case COMBAT -> {
                if (playerDied) {
                    this.noTargeterTicks = 0;
                    return BattleMusicPhase.OUTRO;
                }
                if (!hasTargeting) {
                    this.noTargeterTicks++;
                    if (this.noTargeterTicks > graceTicks) {
                        this.noTargeterTicks = 0;
                        return BattleMusicPhase.OUTRO;
                    }
                    return BattleMusicPhase.COMBAT;
                }
                this.noTargeterTicks = 0;
                return BattleMusicPhase.COMBAT;
            }
            case OUTRO -> {
                this.noTargeterTicks = 0;
                if (holdingBlade && hasTargeting && !playerDied && this.isPlaying()) {
                    // Re-entering combat while the previous outro is still playing jumps directly into COMBAT.
                    return BattleMusicPhase.COMBAT;
                }
                return BattleMusicPhase.OUTRO;
            }
        }
        return BattleMusicPhase.IDLE;
    }
    
    private void startNewPlayback(
        Minecraft mc,
        ResolvedTrackEntry resolved,
        boolean startInIntro,
        float rankLevel,
        boolean riserEnabled,
        float volume
    ) {
        this.stopPlaybackImmediate();
        DynamicBattleMusicMixer mixer = new DynamicBattleMusicMixer(
            resolved.definition(),
            OggPcmCache.INSTANCE,
            startInIntro,
            rankLevel,
            riserEnabled,
            this.mixerSeedRng.nextLong()
        );
        if (mixer.isFinished()) {
            return;
        }
        BattleMusicAudioStream stream = new BattleMusicAudioStream(mixer);
        BattleMusicSoundInstance sound = new BattleMusicSoundInstance(resolved.id(), stream, volume);
        
        if (TruePowerDmc5SfxClientConfig.SUPPRESS_VANILLA_MUSIC.get()) {
            mc.getMusicManager().stopPlaying();
        }
        mc.getSoundManager().play(sound);
        BattleMusicStreamPump.INSTANCE.attach(mc, sound);
        
        this.activeTrackId = resolved.id();
        this.activeMixer = mixer;
        this.activeSound = sound;
    }
    
    private void stopPlaybackImmediate() {
        BattleMusicStreamPump.INSTANCE.clear();
        if (this.activeSound != null) {
            this.activeSound.stopNow();
            Minecraft mc = Minecraft.getInstance();
            mc.getSoundManager().stop(this.activeSound);
            this.activeSound = null;
        }
        if (this.activeMixer != null) {
            this.activeMixer.stopImmediate();
            this.activeMixer = null;
        }
        this.activeTrackId = null;
        StylishAudioSpectrumBus.clear();
    }
    
    private boolean checkPlayerDied(LocalPlayer player) {
        boolean serverDied = ClientCombatState.INSTANCE.consumePlayerDied();
        boolean currentlyDead = !player.isAlive() || (player.getHealth() <= 0.0F);
        boolean clientEdgeDeath = currentlyDead && !this.clientPlayerWasDead;
        this.clientPlayerWasDead = currentlyDead;
        return serverDied || clientEdgeDeath;
    }
    
    private static boolean checkSlashBladeCondition(LocalPlayer player, SlashBladeHoldMode mode) {
        return switch (mode) {
            case ALWAYS -> true;
            case MAIN_HAND -> isSlashBlade(player.getMainHandItem());
            case HOTBAR_AND_OFFHAND -> {
                if (isSlashBlade(player.getOffhandItem())) {
                    yield true;
                }
                Inventory inv = player.getInventory();
                int hotbarSize = Inventory.getSelectionSize();
                for (int i = 0; i < hotbarSize; i++) {
                    if (isSlashBlade(inv.getItem(i))) {
                        yield true;
                    }
                }
                yield false;
            }
        };
    }
    
    private static boolean isSlashBlade(ItemStack stack) {
        return !stack.isEmpty() && BladeStateAccess.of(stack).isPresent();
    }
    
    private static boolean hasLoadedTargetingEntity(ClientLevel level, LocalPlayer player) {
        if (ClientCombatState.INSTANCE.hasReceivedServerSync()) {
            int[] ids = ClientCombatState.INSTANCE.snapshotTargetingIds();
            return Arrays.stream(ids).mapToObj(level::getEntity).anyMatch(entity -> (entity != null) && entity.isAlive() && !entity.isRemoved());
        }
        // Fallback when connected to a server without this mod installed:
        // check any client-loaded Targeting entity whose target happens to be synced.
        for (Entity entity : level.entitiesForRendering()) {
            if ((entity instanceof Targeting targeting) && entity.isAlive() && Objects.equals(targeting.getTarget(), player)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean hasBlacklistedEntityNearby(ClientLevel level, LocalPlayer player) {
        EntityBlacklistMatcher matcher = this.getBlacklistMatcher();
        if (matcher.isEmpty()) {
            return false;
        }
        double radius = TruePowerDmc5SfxClientConfig.BLACKLIST_SCAN_RADIUS.get();
        double radiusSq = radius * radius;
        for (Entity entity : level.entitiesForRendering()) {
            if (Objects.equals(entity, player) || !entity.isAlive() || entity.isRemoved()) {
                continue;
            }
            if ((entity.distanceToSqr(player) <= radiusSq) && matcher.isBlacklisted(entity)) {
                return true;
            }
        }
        return false;
    }
    
    private EntityBlacklistMatcher getBlacklistMatcher() {
        String raw = TruePowerDmc5SfxClientConfig.BLACKLIST.get();
        if (!raw.equals(this.cachedBlacklistRaw)) {
            this.cachedBlacklistRaw = raw;
            this.cachedBlacklist = EntityBlacklistMatcher.parse(raw);
        }
        return this.cachedBlacklist;
    }
    
    private static Optional<ResolvedTrackEntry> resolveTrack(ClientLevel level, ResourceLocation requestedId) {
        Optional<Registry<BattleMusicDefinition>> regOpt = level.registryAccess().registry(BattleMusicRegistry.REGISTRY_KEY);
        if (regOpt.isEmpty()) {
            return Optional.empty();
        }
        Registry<BattleMusicDefinition> registry = regOpt.get();
        BattleMusicDefinition exact = registry.get(requestedId);
        if (exact != null) {
            return Optional.of(new ResolvedTrackEntry(requestedId, exact));
        }
        if (!BattleMusicRegistry.BURY_THE_LIGHT.equals(requestedId)) {
            BattleMusicDefinition fallback = registry.get(BattleMusicRegistry.BURY_THE_LIGHT);
            if (fallback != null) {
                return Optional.of(new ResolvedTrackEntry(BattleMusicRegistry.BURY_THE_LIGHT, fallback));
            }
        }
        return registry.entrySet().stream()
            .findFirst()
            .map(e -> new ResolvedTrackEntry(e.getKey().location(), e.getValue()));
    }
    
    private record ResolvedTrackEntry(ResourceLocation id, BattleMusicDefinition definition) {
    }
}
