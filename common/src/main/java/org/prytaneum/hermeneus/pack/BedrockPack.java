package org.prytaneum.hermeneus.pack;

import java.nio.file.Path;
import java.util.List;

import org.jspecify.annotations.Nullable;

public record BedrockPack(
    Path source,
    String name,
    String description,
    String uuid,
    String version,
    List<Subpack> subpacks,
    List<PackSetting> settings,
    PackInventory inventory,
    byte @Nullable [] icon
) {

    public BedrockPack {
        subpacks = List.copyOf(subpacks);
        settings = List.copyOf(settings);
    }

    public @Nullable String defaultSubpack() {
        return subpacks.isEmpty() ? null : subpacks.getLast().folder();
    }

    public boolean isConfigurable() {
        return !subpacks.isEmpty() || !settings.isEmpty();
    }

    public record Subpack(String folder, String name) {
    }
}
