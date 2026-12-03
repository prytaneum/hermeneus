package org.prytaneum.hermeneus.pack;

import java.util.List;

public sealed interface PackSetting {

    String label();

    record Label(String label) implements PackSetting {
    }

    record Toggle(String name, String label, boolean defaultOn) implements PackSetting {
    }

    record Slider(String name, String label, double min, double max, double step, double defaultValue)
        implements PackSetting {
    }

    record Dropdown(String name, String label, List<Option> options, String defaultOption) implements PackSetting {

        public Dropdown {
            options = List.copyOf(options);
        }
    }

    record Multiselect(String name, String label, List<Option> options, List<String> defaultOptions)
        implements PackSetting {

        public Multiselect {
            options = List.copyOf(options);
            defaultOptions = List.copyOf(defaultOptions);
        }
    }

    record Option(String name, String label) {
    }
}
