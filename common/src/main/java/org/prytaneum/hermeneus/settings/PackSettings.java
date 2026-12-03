package org.prytaneum.hermeneus.settings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.PackSetting;

public final class PackSettings {

    private final BedrockPack pack;
    private final Path file;
    private final JsonObject saved;

    private PackSettings(BedrockPack pack, Path file, JsonObject saved) {
        this.pack = pack;
        this.file = file;
        this.saved = saved;
    }

    public static PackSettings load(Path gameDirectory, BedrockPack pack) {
        Path file = gameDirectory.resolve("config")
            .resolve(Constants.MOD_ID)
            .resolve(pack.uuid().replaceAll("[^A-Za-z0-9-]", "_") + ".json");
        var saved = new JsonObject();

        if (Files.exists(file)) {
            try {
                saved = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            } catch (IOException | RuntimeException e) {
                Constants.LOG.warn("Failed to read pack settings {}, using defaults", file, e);
            }
        }

        return new PackSettings(pack, file, saved);
    }

    public @Nullable String subpack() {
        List<BedrockPack.Subpack> subpacks = pack.subpacks();

        if (subpacks.isEmpty()) {
            return null;
        }

        String chosen = string(saved.get("subpack"));

        return subpacks.stream().anyMatch(subpack -> subpack.folder().equals(chosen))
            ? chosen
            : pack.defaultSubpack();
    }

    public void setSubpack(String folder) {
        saved.addProperty("subpack", folder);
    }

    public boolean toggle(PackSetting.Toggle setting) {
        JsonElement value = value(setting.name());

        return value instanceof JsonPrimitive primitive && primitive.isBoolean()
            ? value.getAsBoolean()
            : setting.defaultOn();
    }

    public void setToggle(PackSetting.Toggle setting, boolean on) {
        values().addProperty(setting.name(), on);
    }

    public double slider(PackSetting.Slider setting) {
        JsonElement value = value(setting.name());

        return value instanceof JsonPrimitive primitive && primitive.isNumber()
            ? Math.clamp(value.getAsDouble(), setting.min(), setting.max())
            : setting.defaultValue();
    }

    public void setSlider(PackSetting.Slider setting, double number) {
        values().addProperty(setting.name(), number);
    }

    public String dropdown(PackSetting.Dropdown setting) {
        String chosen = string(value(setting.name()));

        return hasOption(setting.options(), chosen) ? chosen : setting.defaultOption();
    }

    public void setDropdown(PackSetting.Dropdown setting, String option) {
        values().addProperty(setting.name(), option);
    }

    public Set<String> selected(PackSetting.Multiselect setting) {
        if (!(value(setting.name()) instanceof JsonArray array)) {
            return Set.copyOf(setting.defaultOptions());
        }

        var selected = new LinkedHashSet<String>();

        for (JsonElement element : array) {
            String option = string(element);

            if (!hasOption(setting.options(), option)) {
                continue;
            }

            selected.add(option);
        }
        return Collections.unmodifiableSet(selected);
    }

    public void setSelected(PackSetting.Multiselect setting, String option, boolean on) {
        var selected = new LinkedHashSet<String>(selected(setting));

        if (on) {
            selected.add(option);
        } else {
            selected.remove(option);
        }

        var array = new JsonArray();
        selected.forEach(array::add);
        values().add(setting.name(), array);
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(saved));
        } catch (IOException e) {
            Constants.LOG.warn("Failed to save pack settings {}", file, e);
        }
    }

    private @Nullable JsonElement value(String name) {
        return saved.get("settings") instanceof JsonObject values ? values.get(name) : null;
    }

    private JsonObject values() {
        if (!(saved.get("settings") instanceof JsonObject)) {
            saved.add("settings", new JsonObject());
        }

        return saved.getAsJsonObject("settings");
    }

    private static @Nullable String string(@Nullable JsonElement value) {
        return value instanceof JsonPrimitive primitive && primitive.isString() ? value.getAsString() : null;
    }

    private static boolean hasOption(List<PackSetting.Option> options, @Nullable String name) {
        return options.stream().anyMatch(option -> option.name().equals(name));
    }
}
