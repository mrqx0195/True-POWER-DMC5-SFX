package net.mrqx.slashblade.sfx.dmc5.data.combo;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record ComboSoundEntry(ResourceLocation comboId, List<TickSound> sounds) {
    public record TickSound(int tick, ResourceLocation sound, float volume, float pitch) {
        public TickSound(int tick, ResourceLocation sound) {
            this(tick, sound, 1, 1);
        }
    }
}
