package net.mrqx.slashblade.sfx.dmc5.client.music.audio;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

/**
 * Supplies interleaved 16-bit signed stereo PCM ({@code [L0, R0, L1, R1, ...]})
 * at the track's target sample rate for a given clip source {@link ResourceLocation}.
 */
@FunctionalInterface
public interface PcmClipProvider {
    @Nullable
    short[] getStereoPcm(ResourceLocation source);
}
