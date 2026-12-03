package org.prytaneum.hermeneus.client.settings;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.controller.CyclingListControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.network.chat.Component;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.PackSetting;
import org.prytaneum.hermeneus.settings.PackSettings;

final class SettingOptions {

    private final PackSettings settings;

    SettingOptions(PackSettings settings) {
        this.settings = settings;
    }

    Option<?> label(PackSetting.Label label) {
        return LabelOption.create(Component.literal(label.label()));
    }

    Option<Boolean> toggle(PackSetting.Toggle toggle) {
        return checkbox(toggle.label(), toggle.defaultOn(),
            () -> settings.toggle(toggle), on -> settings.setToggle(toggle, on));
    }

    Option<Double> slider(PackSetting.Slider slider) {
        return Option.<Double>createBuilder()
            .name(SettingText.title(slider.label()))
            .description(SettingText.description(slider.label()))
            .binding(
                slider.defaultValue(),
                () -> settings.slider(slider), value -> settings.setSlider(slider, value)
            )
            .controller(option -> DoubleSliderControllerBuilder.create(option)
                .range(slider.min(), slider.max())
                .step(slider.step())
                .valueFormatter(value -> Component.literal(BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()))
            )
            .build();
    }

    Option<String> dropdown(PackSetting.Dropdown dropdown) {
        var choices = new LinkedHashMap<String, String>();
        dropdown.options().forEach(option -> choices.put(option.name(), option.label()));

        return cycle(
            dropdown.label(),
            choices,
            dropdown.defaultOption(),
            () -> settings.dropdown(dropdown), value -> settings.setDropdown(dropdown, value)
        );
    }

    Option<String> subpack(BedrockPack pack) {
        var choices = new LinkedHashMap<String, String>();
        pack.subpacks().forEach(subpack -> choices.put(subpack.folder(), subpack.name()));

        return cycle(
            "Subpack",
            choices,
            pack.defaultSubpack(),
            settings::subpack,
            settings::setSubpack
        );
    }

    OptionGroup multiselect(PackSetting.Multiselect multiselect) {
        List<Option<Boolean>> checkboxes = multiselect.options().stream()
            .map(option -> checkbox(option.label(), multiselect.defaultOptions().contains(option.name()),
                () -> settings.selected(multiselect).contains(option.name()),
                on -> settings.setSelected(multiselect, option.name(), on)))
            .toList();

        return OptionGroup.createBuilder()
            .name(SettingText.title(multiselect.label()))
            .description(SettingText.description(multiselect.label()))
            .options(checkboxes)
            .build();
    }

    private static Option<Boolean> checkbox(
        String text,
        boolean defaultOn,
        Supplier<Boolean> getter,
        Consumer<Boolean> setter
    ) {
        return Option.<Boolean>createBuilder()
            .name(SettingText.title(text))
            .description(SettingText.description(text))
            .binding(defaultOn, getter, setter)
            .controller(TickBoxControllerBuilder::create)
            .build();
    }

    private static Option<String> cycle(
        String text,
        Map<String, String> choices,
        String defaultValue,
        Supplier<String> getter,
        Consumer<String> setter
    ) {
        return Option.<String>createBuilder()
            .name(SettingText.title(text))
            .description(value -> SettingText.description(text, choices.get(value)))
            .binding(defaultValue, getter, setter)
            .controller(option -> CyclingListControllerBuilder.create(option)
                .values(choices.keySet())
                .valueFormatter(value -> SettingText.title(choices.get(value)))
            )
            .build();
    }
}
