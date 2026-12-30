package net.mrqx.slashblade.sfx.dmc5.music;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;

/**
 * Configures how the player must hold a SlashBlade to qualify for entering battle music.
 */
public enum SlashBladeHoldMode implements TranslatableEnum {
    /**
     * Must hold a SlashBlade in the main hand.
     */
    MAIN_HAND("true_power_dmc5_sfx.configuration.battle_music.blade_hold_mode.main_hand"),
    /**
     * Must carry a SlashBlade in the hotbar (slots 0-8) or offhand.
     */
    HOTBAR_AND_OFFHAND("true_power_dmc5_sfx.configuration.battle_music.blade_hold_mode.hotbar_and_offhand"),
    /**
     * No SlashBlade required; always satisfies the holding condition.
     */
    ALWAYS("true_power_dmc5_sfx.configuration.battle_music.blade_hold_mode.always");

    private final String translationKey;

    SlashBladeHoldMode(String translationKey) {
        this.translationKey = translationKey;
    }

    @Override
    public Component getTranslatedName() {
        return Component.translatable(this.translationKey);
    }
}
