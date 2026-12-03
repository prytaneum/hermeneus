package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.nio.file.Path;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.prytaneum.hermeneus.json.JsonException;

public final class JsonFiles {

    private static final char BOM = '\uFEFF';

    private JsonFiles() {
    }

    public static JsonObject readObject(Path file, int maxBytes) throws IOException {
        String text = PackFiles.readText(file, maxBytes);

        if (!text.isEmpty() && text.charAt(0) == BOM) {
            text = text.substring(1);
        }

        try {
            if (JsonParser.parseString(text) instanceof JsonObject object) {
                return object;
            }
        } catch (JsonParseException e) {
            throw new JsonException("Not valid JSON: " + e.getMessage(), e);
        }

        throw new JsonException("Does not hold a JSON object");
    }
}
