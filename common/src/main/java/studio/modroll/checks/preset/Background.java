package studio.modroll.checks.preset;

import com.google.gson.JsonObject;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import studio.modroll.checks.ability.Abilities;
import studio.modroll.checks.api.Ability;
import studio.modroll.checks.api.Skill;
import studio.modroll.checks.data.LenientJson;

public record Background(
        ResourceLocation id,
        List<Ability> abilities,
        List<ResourceLocation> skills,
        List<KitItem> kit,
        ResourceLocation icon)
        implements Preset {

    public static final int FORMAT_VERSION = 1;

    public static final StreamCodec<ByteBuf, Background> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            Background::id,
            Abilities.STREAM_CODEC.apply(ByteBufCodecs.list()),
            Background::abilities,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()),
            Background::skills,
            KitItem.STREAM_CODEC.apply(ByteBufCodecs.list()),
            Background::kit,
            ResourceLocation.STREAM_CODEC,
            Background::icon,
            Background::new);

    public Background {
        abilities = List.copyOf(abilities);
        skills = List.copyOf(skills);
        kit = List.copyOf(kit);
    }

    public static Background parse(
            ResourceLocation id,
            JsonObject json,
            Function<ResourceLocation, Optional<Skill>> skills,
            Predicate<ResourceLocation> itemExists,
            Consumer<String> warn) {
        LenientJson j = new LenientJson(json, "background " + id, warn);
        j.checkFormatVersion(FORMAT_VERSION);
        List<Ability> abilities = PresetJson.abilities(j, "abilities");
        if (abilities.isEmpty()) {
            throw new IllegalArgumentException("'abilities' must list at least one ability");
        }
        List<ResourceLocation> skillIds = parseSkills(j, skills);
        List<KitItem> kit = PresetJson.kit(j, itemExists);
        ResourceLocation icon = PresetJson.icon(j, PresetKind.BACKGROUND, itemExists);
        j.finish();
        return new Background(id, abilities, skillIds, kit, icon);
    }

    private static List<ResourceLocation> parseSkills(
            LenientJson json, Function<ResourceLocation, Optional<Skill>> skills) {
        return json.stringList("skills").stream()
                .map(text -> PresetJson.skill(text, skills)
                        .orElseThrow(() -> new IllegalArgumentException("'skills' names unknown skill '" + text + "'")))
                .map(Skill::id)
                .distinct()
                .toList();
    }
}
