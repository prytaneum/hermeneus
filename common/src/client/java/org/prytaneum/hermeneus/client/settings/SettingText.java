package org.prytaneum.hermeneus.client.settings;

import dev.isxander.yacl3.api.OptionDescription;
import net.minecraft.network.chat.Component;

final class SettingText {

    private SettingText() {
    }

    static Component title(String text) {
        return Component.literal(normalize(text).lines().findFirst().orElse("").strip());
    }

    static OptionDescription description(String text) {
        return OptionDescription.of(Component.literal(detail(text)));
    }

    static OptionDescription description(String text, String selected) {
        return OptionDescription.of(Component.literal(detail(text) + "\n\nSelected: " + normalize(selected)));
    }

    private static String detail(String text) {
        String stripped = normalize(text);
        int newline = stripped.indexOf('\n');
        return newline < 0 ? stripped : stripped.substring(newline + 1).strip();
    }

    // Bedrock packs write "Title §8description", greying out the description instead of breaking the line.
    private static String normalize(String text) {
        return text.replace("§8", "\n").strip();
    }
}
