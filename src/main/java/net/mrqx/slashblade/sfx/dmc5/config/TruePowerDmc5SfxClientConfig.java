package net.mrqx.slashblade.sfx.dmc5.config;

import net.minecraft.resources.ResourceLocation;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicRegistry;
import net.mrqx.slashblade.sfx.dmc5.music.BattleMusicTags;
import net.mrqx.slashblade.sfx.dmc5.music.SlashBladeHoldMode;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TruePowerDmc5SfxClientConfig {
    public static final ModConfigSpec SPEC;
    
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.ConfigValue<String> TRACK;
    public static final ModConfigSpec.DoubleValue VOLUME;
    public static final ModConfigSpec.EnumValue<SlashBladeHoldMode> BLADE_HOLD_MODE;
    public static final ModConfigSpec.BooleanValue REQUIRE_TARGET_SELF;
    public static final ModConfigSpec.BooleanValue ENABLE_RISER;
    public static final ModConfigSpec.ConfigValue<String> BLACKLIST;
    public static final ModConfigSpec.DoubleValue BLACKLIST_SCAN_RADIUS;
    public static final ModConfigSpec.DoubleValue BLACKLIST_FADE_OUT_SECONDS;
    public static final ModConfigSpec.IntValue DISENGAGE_GRACE_TICKS;
    public static final ModConfigSpec.BooleanValue SUPPRESS_VANILLA_MUSIC;
    
    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        
        builder
            .comment("DMC5 Dynamic Battle Music Settings")
            .translation("true_power_dmc5_sfx.configuration.battle_music")
            .push("battle_music");
        
        ENABLED = builder
            .comment("Enable or disable the DMC5 dynamic battle music system.")
            .translation("true_power_dmc5_sfx.configuration.battle_music.enabled")
            .define("enabled", true);
        
        TRACK = builder
            .comment(
                "Active battle music track ID (datapack registry: true_power_dmc5_sfx:battle_music).",
                "Built-in tracks:",
                "  - true_power_dmc5_sfx:bury_the_light (default)",
                "  - true_power_dmc5_sfx:devil_trigger",
                "  - true_power_dmc5_sfx:subhuman",
                "  - true_power_dmc5_sfx:crimson_cloud"
            )
            .translation("true_power_dmc5_sfx.configuration.battle_music.track")
            .define("track", BattleMusicRegistry.BURY_THE_LIGHT.toString(), TruePowerDmc5SfxClientConfig::isValidResourceLocation);
        
        VOLUME = builder
            .comment("Playback volume multiplier for dynamic battle music (also respects Minecraft Music & Master sliders).")
            .translation("true_power_dmc5_sfx.configuration.battle_music.volume")
            .defineInRange("volume", 1.0D, 0.0D, 2.0D);
        
        BLADE_HOLD_MODE = builder
            .comment(
                "How the player must hold a SlashBlade to enter battle music:",
                "  MAIN_HAND - Must hold a SlashBlade in the main hand",
                "  HOTBAR_AND_OFFHAND - Carry a SlashBlade anywhere in the hotbar or offhand (default)",
                "  ALWAYS - Always satisfied even without a SlashBlade"
            )
            .translation("true_power_dmc5_sfx.configuration.battle_music.blade_hold_mode")
            .defineEnum("bladeHoldMode", SlashBladeHoldMode.HOTBAR_AND_OFFHAND);
        
        REQUIRE_TARGET_SELF = builder
            .comment(
                "When transitioning from INTRO to COMBAT after dealing damage:",
                "  false (default) - Victim's target becoming any non-null entity within 5 ticks confirms combat",
                "  true - Victim's target must specifically become the local player within 5 ticks"
            )
            .translation("true_power_dmc5_sfx.configuration.battle_music.require_target_self")
            .define("requireTargetSelf", false);
        
        ENABLE_RISER = builder
            .comment("Enable the DMC5 Riser tension layer (builds up across B/A rank before transitioning to S rank).")
            .translation("true_power_dmc5_sfx.configuration.battle_music.enable_riser")
            .define("enableRiser", true);
        
        BLACKLIST = builder
            .comment(
                "Comma-separated entity blacklist that suppresses battle music when a matching entity is within scan range.",
                "Syntax (evaluated in order, later entries override earlier ones):",
                "  namespace:entity_id  - Blacklist specific entity type",
                "  #namespace:tag_id    - Blacklist entity type tag",
                "  !entry               - Invert entry to whitelist (e.g. !minecraft:warden or !#c:bosses)"
            )
            .translation("true_power_dmc5_sfx.configuration.battle_music.blacklist")
            .define("blacklist", BattleMusicTags.DEFAULT_BLACKLIST_STRING);
        
        BLACKLIST_SCAN_RADIUS = builder
            .comment("Radius in blocks around the player to scan client-loaded entities against the blacklist.")
            .translation("true_power_dmc5_sfx.configuration.battle_music.blacklist_scan_radius")
            .defineInRange("blacklistScanRadius", 40.0D, 1.0D, 256.0D);
        
        BLACKLIST_FADE_OUT_SECONDS = builder
            .comment("Smooth fade-out duration in seconds when battle music is suppressed (e.g. entering blacklist range).")
            .translation("true_power_dmc5_sfx.configuration.battle_music.blacklist_fade_out_seconds")
            .defineInRange("blacklistFadeOutSeconds", 1.5D, 0.0D, 10.0D);
        
        DISENGAGE_GRACE_TICKS = builder
            .comment("Grace ticks after losing all targeting mobs before entering OUTRO (0 = immediate).")
            .translation("true_power_dmc5_sfx.configuration.battle_music.disengage_grace_ticks")
            .defineInRange("disengageGraceTicks", 0, 0, 200);
        
        SUPPRESS_VANILLA_MUSIC = builder
            .comment("Suppress vanilla Minecraft background music while dynamic battle music is active.")
            .translation("true_power_dmc5_sfx.configuration.battle_music.suppress_vanilla_music")
            .define("suppressVanillaMusic", true);
        
        builder.pop();
        SPEC = builder.build();
    }
    
    private static boolean isValidResourceLocation(Object value) {
        return (value instanceof String s) && (ResourceLocation.tryParse(s) != null);
    }
    
    public static ResourceLocation getTrackId() {
        ResourceLocation parsed = ResourceLocation.tryParse(TRACK.get());
        return (parsed != null) ? parsed : BattleMusicRegistry.BURY_THE_LIGHT;
    }
}
