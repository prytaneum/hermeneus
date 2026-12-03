package org.prytaneum.hermeneus.client.settings;

import java.util.ArrayList;
import java.util.List;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.PackSetting;
import org.prytaneum.hermeneus.settings.PackSettings;

public final class PackSettingsScreen {

    private PackSettingsScreen() {}

    public static Screen create(Screen parent, BedrockPack pack) {
        var settings = PackSettings.load(Minecraft.getInstance().gameDirectory.toPath(), pack);

        return YetAnotherConfigLib.createBuilder()
            .title(Component.literal(pack.name()))
            .category(page(pack, new SettingOptions(settings)))
            .save(settings::save)
            .build()
            .generateScreen(parent);
    }

    private static ConfigCategory page(BedrockPack pack, SettingOptions options) {
        var page = new PageBuilder();

        if (!pack.subpacks().isEmpty()) {
            page.add(options.subpack(pack));
        }

        for (PackSetting setting : pack.settings()) {
            switch (setting) {
                case PackSetting.Label label -> page.add(options.label(label));
                case PackSetting.Toggle toggle -> page.add(options.toggle(toggle));
                case PackSetting.Slider slider -> page.add(options.slider(slider));
                case PackSetting.Dropdown dropdown -> page.add(options.dropdown(dropdown));
                case PackSetting.Multiselect multiselect -> page.add(options.multiselect(multiselect));
            }
        }

        return page.build();
    }

    /**
     * YACL draws a category's ungrouped options above all of its groups, so options that follow a group
     * have to be put in an unnamed group to stay in place.
     */
    private static final class PageBuilder {

        private final ConfigCategory.Builder category = ConfigCategory.createBuilder()
            .name(Component.literal("Settings"));
        private final List<Option<?>> pending = new ArrayList<>();
        private boolean hasGroups;

        void add(Option<?> option) {
            pending.add(option);
        }

        void add(OptionGroup group) {
            flush();
            category.group(group);
            hasGroups = true;
        }

        ConfigCategory build() {
            flush();
            return category.build();
        }

        private void flush() {
            if (pending.isEmpty()) {
                return;
            }
            if (hasGroups) {
                category.group(OptionGroup.createBuilder().options(pending).build());
            } else {
                category.options(pending);
            }
            pending.clear();
        }
    }
}
