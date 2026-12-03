package org.prytaneum.hermeneus.client.settings;

import dev.isxander.yacl3.api.OptionDescription;
import net.minecraft.network.chat.Component;

final class SettingText {

    private SettingText() {
    }

    static Component title(String text) {
        return Component.literal(text.strip().lines().findFirst().orElse(""));
    }

    static OptionDescription description(String text) {
        return OptionDescription.of(Component.literal(detail(text)));
    }

    static OptionDescription description(String text, String selected) {
        return OptionDescription.of(Component.literal(detail(text) + "\n\nSelected: " + selected.strip()));
    }

    private static String detail(String text) {
        String stripped = text.strip();
        int newline = stripped.indexOf('\n');
        return newline < 0 ? stripped : stripped.substring(newline + 1).strip();
    }
}
