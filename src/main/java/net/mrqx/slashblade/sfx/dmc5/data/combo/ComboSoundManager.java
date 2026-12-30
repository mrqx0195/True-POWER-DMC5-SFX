package net.mrqx.slashblade.sfx.dmc5.data.combo;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.*;

public class ComboSoundManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();
    public static final ComboSoundManager INSTANCE = new ComboSoundManager();
    
    private Map<ResourceLocation, List<ComboSoundEntry.TickSound>> soundMap = Map.of();
    
    public ComboSoundManager() {
        super(GSON, "combo_sounds");
    }
    
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager rm, ProfilerFiller profiler) {
        Map<ResourceLocation, List<ComboSoundEntry.TickSound>> map = new HashMap<>();
        for (JsonElement element : entries.values()) {
            JsonObject obj = element.getAsJsonObject();
            ResourceLocation comboId = ResourceLocation.parse(obj.get("combo_id").getAsString());
            List<ComboSoundEntry.TickSound> sounds = new ArrayList<>();
            for (JsonElement fsEl : obj.getAsJsonArray("sounds")) {
                JsonObject fsObj = fsEl.getAsJsonObject();
                int frame = fsObj.get("tick").getAsInt();
                ResourceLocation sound = ResourceLocation.parse(fsObj.get("sound").getAsString());
                float volume = Objects.requireNonNullElse(fsObj.get("volume"), new JsonPrimitive(1)).getAsFloat();
                float pitch = Objects.requireNonNullElse(fsObj.get("pitch"), new JsonPrimitive(1)).getAsFloat();
                sounds.add(new ComboSoundEntry.TickSound(frame, sound, volume, pitch));
            }
            map.put(comboId, sounds);
        }
        this.soundMap = map;
    }
    
    public List<ComboSoundEntry.TickSound> getSounds(ResourceLocation comboId) {
        return this.soundMap.getOrDefault(comboId, List.of());
    }
}
