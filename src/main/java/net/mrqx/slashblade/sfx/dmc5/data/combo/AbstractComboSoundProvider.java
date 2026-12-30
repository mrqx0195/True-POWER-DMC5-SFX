package net.mrqx.slashblade.sfx.dmc5.data.combo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.TimeValueHelper;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public abstract class AbstractComboSoundProvider implements DataProvider {
    public static final CompletableFuture<?>[] EMPTY_COMPLETABLE_FUTURES = new CompletableFuture[0];
    private final PackOutput output;
    private final String modid;
    
    public AbstractComboSoundProvider(PackOutput output, String modid) {
        this.output = output;
        this.modid = modid;
    }
    
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<ComboSoundEntry> entries = this.buildEntries();
        Path root = this.output.getOutputFolder();
        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (ComboSoundEntry entry : entries) {
            Path path = root.resolve("data")
                .resolve(this.modid)
                .resolve("combo_sounds")
                .resolve(entry.comboId().getNamespace())
                .resolve(entry.comboId().getPath() + ".json");
            futures.add(DataProvider.saveStable(cache, toJson(entry), path));
        }
        return CompletableFuture.allOf(futures.toArray(EMPTY_COMPLETABLE_FUTURES));
    }
    
    private static JsonElement toJson(ComboSoundEntry entry) {
        JsonObject obj = new JsonObject();
        obj.addProperty("combo_id", entry.comboId().toString());
        JsonArray arr = new JsonArray();
        for (ComboSoundEntry.TickSound fs : entry.sounds()) {
            JsonObject fsObj = new JsonObject();
            fsObj.addProperty("tick", fs.tick());
            fsObj.addProperty("sound", fs.sound().toString());
            arr.add(fsObj);
        }
        obj.add("sounds", arr);
        return obj;
    }
    
    protected abstract List<ComboSoundEntry> buildEntries();
    
    protected static ComboSoundEntry entry(DeferredHolder<ComboState, ComboState> combo, ComboSoundEntry.TickSound... sounds) {
        return new ComboSoundEntry(combo.getId(), List.of(sounds));
    }
    
    protected static ComboSoundEntry.TickSound frame(int frame, DeferredHolder<SoundEvent, SoundEvent> sound, float volume, float pitch) {
        return new ComboSoundEntry.TickSound((int) TimeValueHelper.getTicksFromFrames(frame), sound.getId(), volume, pitch);
    }
    
    protected static ComboSoundEntry.TickSound tick(int tick, DeferredHolder<SoundEvent, SoundEvent> sound, float volume, float pitch) {
        return new ComboSoundEntry.TickSound(tick, sound.getId(), volume, pitch);
    }
    
    protected static ComboSoundEntry.TickSound frame(int frame, DeferredHolder<SoundEvent, SoundEvent> sound) {
        return new ComboSoundEntry.TickSound((int) TimeValueHelper.getTicksFromFrames(frame), sound.getId());
    }
    
    protected static ComboSoundEntry.TickSound tick(int tick, DeferredHolder<SoundEvent, SoundEvent> sound) {
        return new ComboSoundEntry.TickSound(tick, sound.getId());
    }
}
