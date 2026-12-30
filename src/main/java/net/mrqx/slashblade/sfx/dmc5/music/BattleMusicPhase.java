package net.mrqx.slashblade.sfx.dmc5.music;

/**
 * Playback lifecycle phases of the dynamic battle music controller.
 */
public enum BattleMusicPhase {
    /**
     * No battle music is playing.
     */
    IDLE,
    /**
     * Intro / approach loop (DMC5 "on" branch): an enemy targets the player,
     * waiting for confirmed combat engagement.
     */
    INTRO,
    /**
     * Active combat: dynamically switches between low/high/bridge/lead/riser layers
     * based on the player's SlashBlade rank.
     */
    COMBAT,
    /**
     * Disengage outro: fades out through the track's outro segment unless the player
     * re-enters combat before it finishes.
     */
    OUTRO
}
