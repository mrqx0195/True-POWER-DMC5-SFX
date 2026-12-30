package net.mrqx.slashblade.sfx.dmc5.event;

import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicPhase;
import net.neoforged.bus.api.Event;

import java.util.Objects;

/**
 * Fired on {@link net.neoforged.neoforge.common.NeoForge#EVENT_BUS} once per client tick
 * while the local player is in a level.
 * <p>
 * Other mods may subscribe to this event to inspect the battle music state and override
 * track selection, phase transitions, suppression, rank level, riser layer, volume, or fade-out.
 */
public class BattleMusicTickEvent extends Event {
    private final LocalPlayer player;
    private final BattleMusicPhase currentPhase;
    private final boolean playing;
    private final boolean hasTargetingEntity;
    private final boolean holdingSlashBlade;
    private final boolean blacklistedEntityNearby;
    private final boolean dealtDamageConfirmed;
    private final boolean playerDied;
    private final IConcentrationRank.ConcentrationRanks naturalRank;
    private final float naturalRankLevel;
    
    private ResourceLocation trackId;
    private BattleMusicPhase desiredPhase;
    private boolean suppressPlayback;
    private boolean forceImmediateStop;
    private float effectiveRankLevel;
    private boolean riserEnabled;
    private float volume;
    private float fadeOutSeconds;
    
    public BattleMusicTickEvent(
        LocalPlayer player,
        BattleMusicPhase currentPhase,
        boolean playing,
        boolean hasTargetingEntity,
        boolean holdingSlashBlade,
        boolean blacklistedEntityNearby,
        boolean dealtDamageConfirmed,
        boolean playerDied,
        IConcentrationRank.ConcentrationRanks naturalRank,
        float naturalRankLevel,
        ResourceLocation trackId,
        BattleMusicPhase desiredPhase,
        boolean suppressPlayback,
        boolean riserEnabled,
        float volume,
        float fadeOutSeconds
    ) {
        this.player = player;
        this.currentPhase = currentPhase;
        this.playing = playing;
        this.hasTargetingEntity = hasTargetingEntity;
        this.holdingSlashBlade = holdingSlashBlade;
        this.blacklistedEntityNearby = blacklistedEntityNearby;
        this.dealtDamageConfirmed = dealtDamageConfirmed;
        this.playerDied = playerDied;
        this.naturalRank = naturalRank;
        this.naturalRankLevel = naturalRankLevel;
        this.trackId = trackId;
        this.desiredPhase = desiredPhase;
        this.suppressPlayback = suppressPlayback;
        this.forceImmediateStop = false;
        this.effectiveRankLevel = naturalRankLevel;
        this.riserEnabled = riserEnabled;
        this.volume = volume;
        this.fadeOutSeconds = fadeOutSeconds;
    }
    
    public LocalPlayer getPlayer() {
        return this.player;
    }
    
    public BattleMusicPhase getCurrentPhase() {
        return this.currentPhase;
    }
    
    public boolean isPlaying() {
        return this.playing;
    }
    
    public boolean hasTargetingEntity() {
        return this.hasTargetingEntity;
    }
    
    public boolean isHoldingSlashBlade() {
        return this.holdingSlashBlade;
    }
    
    public boolean isBlacklistedEntityNearby() {
        return this.blacklistedEntityNearby;
    }
    
    public boolean isDealtDamageConfirmed() {
        return this.dealtDamageConfirmed;
    }
    
    public boolean isPlayerDied() {
        return this.playerDied;
    }
    
    public IConcentrationRank.ConcentrationRanks getNaturalRank() {
        return this.naturalRank;
    }
    
    public float getNaturalRankLevel() {
        return this.naturalRankLevel;
    }
    
    public ResourceLocation getTrackId() {
        return this.trackId;
    }
    
    public void setTrackId(ResourceLocation trackId) {
        this.trackId = Objects.requireNonNull(trackId, "trackId");
    }
    
    public BattleMusicPhase getDesiredPhase() {
        return this.desiredPhase;
    }
    
    public void setDesiredPhase(BattleMusicPhase desiredPhase) {
        this.desiredPhase = Objects.requireNonNull(desiredPhase, "desiredPhase");
    }
    
    public boolean isSuppressPlayback() {
        return this.suppressPlayback;
    }
    
    public void setSuppressPlayback(boolean suppressPlayback) {
        this.suppressPlayback = suppressPlayback;
    }
    
    public boolean isForceImmediateStop() {
        return this.forceImmediateStop;
    }
    
    public void setForceImmediateStop(boolean forceImmediateStop) {
        this.forceImmediateStop = forceImmediateStop;
    }
    
    public float getEffectiveRankLevel() {
        return this.effectiveRankLevel;
    }
    
    public void setEffectiveRankLevel(float effectiveRankLevel) {
        this.effectiveRankLevel = Math.max(0.0F, effectiveRankLevel);
    }
    
    public boolean isRiserEnabled() {
        return this.riserEnabled;
    }
    
    public void setRiserEnabled(boolean riserEnabled) {
        this.riserEnabled = riserEnabled;
    }
    
    public float getVolume() {
        return this.volume;
    }
    
    public void setVolume(float volume) {
        this.volume = Math.max(0.0F, volume);
    }
    
    public float getFadeOutSeconds() {
        return this.fadeOutSeconds;
    }
    
    public void setFadeOutSeconds(float fadeOutSeconds) {
        this.fadeOutSeconds = Math.max(0.0F, fadeOutSeconds);
    }
}
