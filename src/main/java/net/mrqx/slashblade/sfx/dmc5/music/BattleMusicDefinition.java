package net.mrqx.slashblade.sfx.dmc5.music;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data-driven definition of a DMC5-style interactive battle music track.
 * Loaded from {@code data/<namespace>/true_power_dmc5_sfx/battle_music/<id>.json}.
 */
public record BattleMusicDefinition(
    String name,
    int sampleRate,
    float slewUp,
    float slewDown,
    Branches branches,
    Map<String, TransitionRule> rules,
    Map<String, List<CurvePoint>> curves,
    Map<String, List<PlaylistNode>> playlists,
    Map<String, Segment> segments
) {
    public static final Codec<BattleMusicDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(BattleMusicDefinition::name),
        Codec.INT.optionalFieldOf("sample_rate", 48000).forGetter(BattleMusicDefinition::sampleRate),
        Codec.FLOAT.optionalFieldOf("slew_up", 2.5F).forGetter(BattleMusicDefinition::slewUp),
        Codec.FLOAT.optionalFieldOf("slew_down", 2.0F).forGetter(BattleMusicDefinition::slewDown),
        Branches.CODEC.fieldOf("branches").forGetter(BattleMusicDefinition::branches),
        Codec.unboundedMap(Codec.STRING, TransitionRule.CODEC).fieldOf("rules").forGetter(BattleMusicDefinition::rules),
        Codec.unboundedMap(Codec.STRING, CurvePoint.CODEC.listOf()).optionalFieldOf("curves", Map.of()).forGetter(BattleMusicDefinition::curves),
        Codec.unboundedMap(Codec.STRING, PlaylistNode.CODEC.listOf()).optionalFieldOf("playlists", Map.of()).forGetter(BattleMusicDefinition::playlists),
        Codec.unboundedMap(Codec.STRING, Segment.CODEC).fieldOf("segments").forGetter(BattleMusicDefinition::segments)
    ).apply(instance, BattleMusicDefinition::new));

    public Optional<String> getBranchTarget(String branchKey) {
        return switch (branchKey) {
            case "low" -> Optional.of(this.branches.low());
            case "high" -> Optional.of(this.branches.high());
            case "on" -> Optional.of(this.branches.on());
            case "outro" -> Optional.of(this.branches.outro());
            case "bridge" -> Optional.of(this.branches.bridge());
            case "lead" -> Optional.of(this.branches.lead());
            case "lead2" -> this.branches.lead2();
            case "riser" -> this.branches.riser();
            default -> Optional.empty();
        };
    }

    public record Branches(
        String low,
        String high,
        String on,
        String outro,
        String bridge,
        String lead,
        Optional<String> lead2,
        Optional<String> riser,
        Optional<String> specialOn,
        Optional<String> jump
    ) {
        public static final Codec<Branches> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("low").forGetter(Branches::low),
            Codec.STRING.fieldOf("high").forGetter(Branches::high),
            Codec.STRING.fieldOf("on").forGetter(Branches::on),
            Codec.STRING.fieldOf("outro").forGetter(Branches::outro),
            Codec.STRING.fieldOf("bridge").forGetter(Branches::bridge),
            Codec.STRING.fieldOf("lead").forGetter(Branches::lead),
            Codec.STRING.optionalFieldOf("lead2").forGetter(Branches::lead2),
            Codec.STRING.optionalFieldOf("riser").forGetter(Branches::riser),
            Codec.STRING.optionalFieldOf("special_on").forGetter(Branches::specialOn),
            Codec.STRING.optionalFieldOf("jump").forGetter(Branches::jump)
        ).apply(instance, Branches::new));
    }

    public record TransitionRule(
        String sync,
        int fade,
        String shape,
        int attack
    ) {
        public static final TransitionRule IMMEDIATE_ZERO = new TransitionRule("Immediate", 0, "Linear", 0);

        public static final Codec<TransitionRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("sync", "Immediate").forGetter(TransitionRule::sync),
            Codec.INT.optionalFieldOf("fade", 0).forGetter(TransitionRule::fade),
            Codec.STRING.optionalFieldOf("shape", "Linear").forGetter(TransitionRule::shape),
            Codec.INT.optionalFieldOf("attack", 0).forGetter(TransitionRule::attack)
        ).apply(instance, TransitionRule::new));
    }

    public record CurvePoint(
        String rank,
        float progress,
        float y,
        String shape
    ) {
        public static final Codec<CurvePoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("rank").forGetter(CurvePoint::rank),
            Codec.FLOAT.optionalFieldOf("progress", 0.0F).forGetter(CurvePoint::progress),
            Codec.FLOAT.fieldOf("y").forGetter(CurvePoint::y),
            Codec.STRING.optionalFieldOf("shape", "Linear").forGetter(CurvePoint::shape)
        ).apply(instance, CurvePoint::new));
    }

    public record PlaylistNode(
        String path,
        String item,
        String segment,
        String mode,
        int loops,
        int weight,
        boolean weighted,
        boolean avoidRepeat
    ) {
        public static final Codec<PlaylistNode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("path").forGetter(PlaylistNode::path),
            Codec.STRING.fieldOf("item").forGetter(PlaylistNode::item),
            Codec.STRING.optionalFieldOf("segment", "").forGetter(PlaylistNode::segment),
            Codec.STRING.optionalFieldOf("mode", "None (leaf segment)").forGetter(PlaylistNode::mode),
            Codec.INT.optionalFieldOf("loops", 1).forGetter(PlaylistNode::loops),
            Codec.INT.optionalFieldOf("weight", 1).forGetter(PlaylistNode::weight),
            Codec.BOOL.optionalFieldOf("weighted", false).forGetter(PlaylistNode::weighted),
            Codec.BOOL.optionalFieldOf("avoid_repeat", false).forGetter(PlaylistNode::avoidRepeat)
        ).apply(instance, PlaylistNode::new));
    }

    public record Segment(
        int entry,
        int exit,
        int duration,
        double bpm,
        int bar,
        List<Integer> cues,
        List<Track> tracks
    ) {
        public static final Codec<Segment> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("entry", 0).forGetter(Segment::entry),
            Codec.INT.fieldOf("exit").forGetter(Segment::exit),
            Codec.INT.fieldOf("duration").forGetter(Segment::duration),
            Codec.DOUBLE.optionalFieldOf("bpm", 120.0D).forGetter(Segment::bpm),
            Codec.INT.optionalFieldOf("bar", 4).forGetter(Segment::bar),
            Codec.INT.listOf().optionalFieldOf("cues", List.of()).forGetter(Segment::cues),
            Track.CODEC.listOf().fieldOf("tracks").forGetter(Segment::tracks)
        ).apply(instance, Segment::new));
    }

    public record Track(
        String id,
        String family,
        double db,
        boolean random,
        List<Clip> clips
    ) {
        public static final Codec<Track> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("id", "").forGetter(Track::id),
            Codec.STRING.optionalFieldOf("family", "main").forGetter(Track::family),
            Codec.DOUBLE.optionalFieldOf("db", 0.0D).forGetter(Track::db),
            Codec.BOOL.optionalFieldOf("random", false).forGetter(Track::random),
            Clip.CODEC.listOf().fieldOf("clips").forGetter(Track::clips)
        ).apply(instance, Track::new));
    }

    public record Clip(
        ResourceLocation source,
        int sub,
        int start,
        int stop,
        int skip,
        List<Envelope> envelopes
    ) {
        public static final Codec<Clip> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("source").forGetter(Clip::source),
            Codec.INT.optionalFieldOf("sub", 0).forGetter(Clip::sub),
            Codec.INT.fieldOf("start").forGetter(Clip::start),
            Codec.INT.fieldOf("stop").forGetter(Clip::stop),
            Codec.INT.optionalFieldOf("skip", 0).forGetter(Clip::skip),
            Envelope.CODEC.listOf().optionalFieldOf("envelopes", List.of()).forGetter(Clip::envelopes)
        ).apply(instance, Clip::new));
    }

    public record Envelope(
        String mode,
        List<EnvelopePoint> points
    ) {
        public static final Codec<Envelope> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("mode").forGetter(Envelope::mode),
            EnvelopePoint.CODEC.listOf().fieldOf("points").forGetter(Envelope::points)
        ).apply(instance, Envelope::new));
    }

    public record EnvelopePoint(
        int frame,
        float value,
        String shape
    ) {
        public static final Codec<EnvelopePoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("frame").forGetter(EnvelopePoint::frame),
            Codec.FLOAT.fieldOf("value").forGetter(EnvelopePoint::value),
            Codec.STRING.optionalFieldOf("shape", "Linear").forGetter(EnvelopePoint::shape)
        ).apply(instance, EnvelopePoint::new));
    }
}
