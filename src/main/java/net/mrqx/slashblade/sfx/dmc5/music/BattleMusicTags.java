package net.mrqx.slashblade.sfx.dmc5.music;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.neoforged.neoforge.common.Tags;

public final class BattleMusicTags {
    /**
     * Entity types in this tag suppress dynamic battle music when within lock-on scan range
     * (included in the default blacklist alongside {@link Tags.EntityTypes#BOSSES}).
     */
    public static final TagKey<EntityType<?>> BLACKLIST =
        TagKey.create(Registries.ENTITY_TYPE, TruePowerDmc5Sfx.prefix("battle_music_blacklist"));
    
    public static final String DEFAULT_BLACKLIST_STRING =
        "#" + Tags.EntityTypes.BOSSES.location() + ",#" + BLACKLIST.location();
}
