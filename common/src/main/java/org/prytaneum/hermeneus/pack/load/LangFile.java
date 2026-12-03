package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

record LangFile(Map<String, String> entries) {

    private static final int MAX_BYTES = 8 * 1024 * 1024;

    static LangFile read(Path file) throws IOException {
        var entries = new HashMap<String, String>();

        if (Files.exists(file)) {
            for (String line : PackFiles.readText(file, MAX_BYTES).replace("\uFEFF", "").split("\\R")) {
                int equals = line.indexOf('=');

                if (equals <= 0 || line.startsWith("##")) {
                    continue;
                }

                String value = line.substring(equals + 1).split("\t", 2)[0].strip();
                entries.put(line.substring(0, equals).strip(), value);
            }
        }

        return new LangFile(Map.copyOf(entries));
    }

    String translate(String text) {
        return entries.getOrDefault(text, text);
    }
}
