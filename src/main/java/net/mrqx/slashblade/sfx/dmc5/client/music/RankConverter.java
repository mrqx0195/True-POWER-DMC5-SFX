package net.mrqx.slashblade.sfx.dmc5.client.music;

import com.google.common.collect.Range;
import mods.flammpfeil.slashblade.capability.concentrationrank.IConcentrationRank.ConcentrationRanks;
import net.minecraft.util.Mth;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Converts DMC5 rank tier + intra-tier percentage positions into SlashBlade's
 * runtime {@link ConcentrationRanks} value domain using each tier's {@code pointRange}.
 */
public final class RankConverter {
    private static final Map<ConcentrationRanks, float[]> BOUNDS = new EnumMap<>(ConcentrationRanks.class);
    
    static {
        // Default fallback ranges matching SlashBlade ConcentrationRanks
        BOUNDS.put(ConcentrationRanks.NONE, new float[]{0.0F, 1.0F});
        BOUNDS.put(ConcentrationRanks.D, new float[]{1.0F, 2.0F});
        BOUNDS.put(ConcentrationRanks.C, new float[]{2.0F, 3.0F});
        BOUNDS.put(ConcentrationRanks.B, new float[]{3.0F, 4.0F});
        BOUNDS.put(ConcentrationRanks.A, new float[]{4.0F, 5.0F});
        BOUNDS.put(ConcentrationRanks.S, new float[]{5.0F, 5.25F});
        BOUNDS.put(ConcentrationRanks.SS, new float[]{5.25F, 5.5F});
        BOUNDS.put(ConcentrationRanks.SSS, new float[]{5.5F, 6.0F});
        
        try {
            Field rangeField = ConcentrationRanks.class.getDeclaredField("pointRange");
            rangeField.setAccessible(true);
            for (ConcentrationRanks rank : ConcentrationRanks.values()) {
                @SuppressWarnings("unchecked")
                Range<Float> range = (Range<Float>) rangeField.get(rank);
                if (range != null) {
                    float bottom = range.hasLowerBound() ? range.lowerEndpoint() : 0.0F;
                    float top = range.hasUpperBound() ? range.upperEndpoint() : (float) Math.floor(bottom + 1.0F);
                    BOUNDS.put(rank, new float[]{bottom, top});
                }
            }
        } catch (ReflectiveOperationException e) {
            TruePowerDmc5Sfx.LOGGER.warn("Could not reflect ConcentrationRanks.pointRange; using built-in SlashBlade rank bounds.", e);
        }
    }
    
    public static float getLowerBound(ConcentrationRanks rank) {
        float[] b = BOUNDS.get(rank);
        return (b != null) ? b[0] : 0.0F;
    }
    
    public static float getUpperBound(ConcentrationRanks rank) {
        float[] b = BOUNDS.get(rank);
        return (b != null) ? b[1] : 1.0F;
    }
    
    /**
     * Converts a DMC5-style tier and intra-tier percentage ({@code progress in [0, 1]})
     * into the corresponding SlashBlade continuous rank level.
     */
    public static float toSlashBladeLevel(ConcentrationRanks rank, float progress) {
        float clamped = Mth.clamp(progress, 0.0F, 1.0F);
        float bottom = getLowerBound(rank);
        float top = getUpperBound(rank);
        return bottom + (clamped * (top - bottom));
    }
    
    public static float toSlashBladeLevel(String rankName, float progress) {
        return toSlashBladeLevel(parseRank(rankName), progress);
    }
    
    /**
     * Converts a raw DMC5 continuous RTPC value ({@code [0.0, 7.0]}) via tier percentage
     * into SlashBlade's continuous rank level.
     */
    public static float fromDmc5Value(float dmc5Value) {
        if (dmc5Value <= 0.0F) {
            return getLowerBound(ConcentrationRanks.NONE);
        }
        if (dmc5Value >= 7.0F) {
            return toSlashBladeLevel(ConcentrationRanks.SSS, Mth.clamp(dmc5Value - 7.0F, 0.0F, 1.0F));
        }
        int tier = (int) Math.floor(dmc5Value);
        float progress = dmc5Value - tier;
        ConcentrationRanks[] values = ConcentrationRanks.values();
        ConcentrationRanks rank = ((tier >= 0) && (tier < values.length)) ? values[tier] : ConcentrationRanks.SSS;
        return toSlashBladeLevel(rank, progress);
    }
    
    public static ConcentrationRanks parseRank(String rankName) {
        if (rankName.isBlank()) {
            return ConcentrationRanks.NONE;
        }
        return switch (rankName.trim().toUpperCase(Locale.ROOT)) {
            case "D" -> ConcentrationRanks.D;
            case "C" -> ConcentrationRanks.C;
            case "B" -> ConcentrationRanks.B;
            case "A" -> ConcentrationRanks.A;
            case "S" -> ConcentrationRanks.S;
            case "SS" -> ConcentrationRanks.SS;
            case "SSS" -> ConcentrationRanks.SSS;
            default -> ConcentrationRanks.NONE;
        };
    }
    
    public static ConcentrationRanks fromSlashBladeLevel(float slashBladeLevel) {
        ConcentrationRanks rank = ConcentrationRanks.getRankFromLevel(slashBladeLevel);
        return (rank != null) ? rank : ConcentrationRanks.NONE;
    }
    
    public static boolean isHighRank(float slashBladeLevel) {
        return fromSlashBladeLevel(slashBladeLevel).level >= ConcentrationRanks.S.level;
    }
}
