package net.mrqx.slashblade.sfx.dmc5.client.music;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Ordered entity blacklist/whitelist evaluator.
 * <p>
 * Syntax: comma-separated tokens processed sequentially (later tokens override earlier ones):
 * <ul>
 *   <li>{@code namespace:entity_id} — blacklists the entity type</li>
 *   <li>{@code #namespace:tag_id} — blacklists all entity types in the tag</li>
 *   <li>{@code !...} — inverts the rule into a whitelist entry</li>
 * </ul>
 */
public final class EntityBlacklistMatcher {
    public static final EntityBlacklistMatcher EMPTY = new EntityBlacklistMatcher(List.of());
    
    private final List<Rule> rules;
    
    private EntityBlacklistMatcher(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }
    
    public static EntityBlacklistMatcher parse(@Nullable String rawList) {
        if ((rawList == null) || rawList.isBlank()) {
            return EMPTY;
        }
        List<Rule> parsed = new ArrayList<>();
        String[] tokens = rawList.split(",");
        for (String rawToken : tokens) {
            String token = rawToken.trim();
            if (token.isEmpty()) {
                continue;
            }
            boolean whitelist = false;
            if (token.startsWith("!")) {
                whitelist = true;
                token = token.substring(1).trim();
            }
            if (token.isEmpty()) {
                continue;
            }
            if (token.startsWith("#")) {
                String tagStr = token.substring(1).trim();
                ResourceLocation tagLoc = ResourceLocation.tryParse(tagStr);
                if (tagLoc == null) {
                    TruePowerDmc5Sfx.LOGGER.warn("Ignoring invalid battle music blacklist entity tag: '{}'", rawToken.trim());
                    continue;
                }
                TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, tagLoc);
                parsed.add(new Rule(whitelist, tagKey, null));
            } else {
                ResourceLocation idLoc = ResourceLocation.tryParse(token);
                if (idLoc == null) {
                    TruePowerDmc5Sfx.LOGGER.warn("Ignoring invalid battle music blacklist entity id: '{}'", rawToken.trim());
                    continue;
                }
                parsed.add(new Rule(whitelist, null, idLoc));
            }
        }
        return new EntityBlacklistMatcher(parsed);
    }
    
    public boolean isEmpty() {
        return this.rules.isEmpty();
    }
    
    public boolean isBlacklisted(Entity entity) {
        return this.isBlacklisted(entity.getType());
    }
    
    public boolean isBlacklisted(EntityType<?> entityType) {
        if (this.rules.isEmpty()) {
            return false;
        }
        ResourceLocation entityKey = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        boolean blacklisted = false;
        for (Rule rule : this.rules) {
            if (rule.matches(entityType, entityKey)) {
                blacklisted = !rule.whitelist();
            }
        }
        return blacklisted;
    }
    
    public int ruleCount() {
        return this.rules.size();
    }
    
    private record Rule(
        boolean whitelist,
        @Nullable TagKey<EntityType<?>> tag,
        @Nullable ResourceLocation entityId
    ) {
        boolean matches(EntityType<?> entityType, ResourceLocation entityKey) {
            if (this.tag != null) {
                return entityType.is(this.tag);
            }
            return entityKey.equals(this.entityId);
        }
    }
}
