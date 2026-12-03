package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.json.Json;
import org.prytaneum.hermeneus.json.JsonException;
import org.prytaneum.hermeneus.pack.BedrockPack;

final class ManifestParser {

    private static final int MAX_MANIFEST_BYTES = 1024 * 1024;
    private static final int MAX_ICON_BYTES = 4 * 1024 * 1024;

    private ManifestParser() {
    }

    static Optional<BedrockPack> parse(Path source, Path root, Path file) throws IOException {
        var manifest = JsonFiles.readObject(file, MAX_MANIFEST_BYTES);

        if (!isResourcePack(manifest)) {
            return Optional.empty();
        }

        var header = manifest.getAsJsonObject("header");
        var lang = LangFile.read(root.resolve("texts/en_US.lang"));

        return Optional.of(new BedrockPack(
            source,
            lang.translate(header.get("name").getAsString()),
            lang.translate(description(header)),
            header.get("uuid").getAsString(),
            version(header.get("version")),
            subpacks(manifest, lang),
            SettingParser.parse(manifest, lang),
            InventoryScanner.scan(root),
            icon(root)
        ));
    }

    private static String description(JsonObject header) {
        try {
            return Json.stringOr(header, "description", "");
        } catch (JsonException e) {
            Constants.LOG.warn("Ignoring pack description: {}", e.getMessage());
            return "";
        }
    }

    private static boolean isResourcePack(JsonObject manifest) {
        if (!manifest.has("header") || !manifest.has("modules")) {
            return false;
        }

        for (JsonElement module : manifest.getAsJsonArray("modules")) {
            if ("resources".equals(module.getAsJsonObject().get("type").getAsString())) {
                return true;
            }
        }

        return false;
    }

    private static List<BedrockPack.Subpack> subpacks(JsonObject manifest, LangFile lang) {
        if (!(manifest.get("subpacks") instanceof JsonArray entries)) {
            return List.of();
        }

        return entries.asList().stream()
            .map(entry -> subpack(entry, lang))
            .flatMap(Optional::stream)
            .toList();
    }

    private static Optional<BedrockPack.Subpack> subpack(JsonElement entry, LangFile lang) {
        try {
            var json = entry.getAsJsonObject();
            String folder = json.get("folder_name").getAsString();
            if (!isFolderName(folder)) {
                throw new IllegalArgumentException("Invalid subpack folder name");
            }
            return Optional.of(new BedrockPack.Subpack(folder, lang.translate(json.get("name").getAsString())));
        } catch (RuntimeException e) {
            Constants.LOG.warn("Ignoring subpack {}", entry, e);
            return Optional.empty();
        }
    }

    private static boolean isFolderName(String name) {
        return !name.isBlank() && !name.equals(".") && !name.equals("..")
            && name.indexOf('/') < 0 && name.indexOf('\\') < 0;
    }

    private static String version(JsonElement version) {
        if (!version.isJsonArray()) {
            return version.getAsString();
        }

        var parts = new ArrayList<String>();
        version.getAsJsonArray().forEach(part -> parts.add(part.getAsString()));

        return String.join(".", parts);
    }

    private static byte @Nullable [] icon(Path root) {
        Path icon = root.resolve("pack_icon.png");

        if (!Files.exists(icon)) {
            return null;
        }

        try {
            return PackFiles.read(icon, MAX_ICON_BYTES);
        } catch (IOException e) {
            Constants.LOG.warn("Ignoring pack icon {}", icon, e);
            return null;
        }
    }
}
