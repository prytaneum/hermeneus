package org.prytaneum.hermeneus.pack.load;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.PackSetting;

final class SettingParser {

    private SettingParser() {
    }

    static List<PackSetting> parse(JsonObject manifest, LangFile lang) {
        if (!(manifest.get("settings") instanceof JsonArray entries)) {
            return List.of();
        }

        return entries.asList().stream()
            .map(entry -> tryParse(entry, lang))
            .flatMap(Optional::stream)
            .toList();
    }

    private static Optional<PackSetting> tryParse(JsonElement entry, LangFile lang) {
        try {
            return Optional.of(parseSetting(entry.getAsJsonObject(), lang));
        } catch (RuntimeException e) {
            Constants.LOG.warn("Ignoring pack setting {}", entry, e);
            return Optional.empty();
        }
    }

    private static PackSetting parseSetting(JsonObject json, LangFile lang) {
        String type = string(json, "type");
        String label = text(json, lang);

        return switch (type) {
            case "label" -> new PackSetting.Label(label);
            case "toggle" -> toggle(json, label);
            case "slider" -> slider(json, label);
            case "dropdown" -> dropdown(json, label, lang);
            case "multiselect" -> multiselect(json, label, lang);
            default -> throw new IllegalArgumentException("Unsupported setting type '" + type + "'");
        };
    }

    private static PackSetting toggle(JsonObject json, String label) {
        boolean defaultOn = json.has("default") && json.get("default").getAsBoolean();

        return new PackSetting.Toggle(string(json, "name"), label, defaultOn);
    }

    private static PackSetting slider(JsonObject json, String label) {
        double min = json.get("min").getAsDouble();
        double max = json.get("max").getAsDouble();
        double step = json.has("step") ? json.get("step").getAsDouble() : 1;

        if (!Double.isFinite(min) || !Double.isFinite(max) || !Double.isFinite(step) || min >= max || step <= 0) {
            throw new IllegalArgumentException("Invalid slider range");
        }

        double defaultValue = json.has("default") ? json.get("default").getAsDouble() : min;

        if (!Double.isFinite(defaultValue)) {
            throw new IllegalArgumentException("Invalid slider default");
        }

        return new PackSetting.Slider(string(json, "name"), label, min, max, step, Math.clamp(defaultValue, min, max));
    }

    private static PackSetting dropdown(JsonObject json, String label, LangFile lang) {
        List<PackSetting.Option> options = options(json, lang);
        @Nullable String requested = json.has("default") ? string(json, "default") : null;

        String defaultOption = options.stream()
            .map(PackSetting.Option::name)
            .filter(name -> name.equals(requested))
            .findFirst()
            .orElse(options.getFirst().name());

        return new PackSetting.Dropdown(string(json, "name"), label, options, defaultOption);
    }

    private static PackSetting multiselect(JsonObject json, String label, LangFile lang) {
        List<PackSetting.Option> options = options(json, lang);
        var requested = new ArrayList<String>();

        if (json.has("defaults")) {
            json.getAsJsonArray("defaults").forEach(value -> requested.add(value.getAsString()));
        }

        List<String> defaults = options.stream()
            .map(PackSetting.Option::name)
            .filter(requested::contains)
            .toList();

        return new PackSetting.Multiselect(string(json, "name"), label, options, defaults);
    }

    private static List<PackSetting.Option> options(JsonObject json, LangFile lang) {
        List<PackSetting.Option> options = json.getAsJsonArray("options").asList().stream()
            .map(JsonElement::getAsJsonObject)
            .map(option -> new PackSetting.Option(string(option, "name"), text(option, lang)))
            .toList();

        if (options.isEmpty()) {
            throw new IllegalArgumentException("Setting has no options");
        }

        return options;
    }

    private static String text(JsonObject json, LangFile lang) {
        return lang.translate(string(json, "text"));
    }

    private static String string(JsonObject json, String key) {
        return json.get(key).getAsString();
    }
}
