package org.prytaneum.hermeneus.pack.definition;

import java.util.Comparator;

import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import org.prytaneum.hermeneus.json.JsonException;

public record SemVer(int major, int minor, int patch) implements Comparable<SemVer> {

    public static final SemVer ABSENT = new SemVer(0, 0, 0);

    private static final String VERSION = "\\d+\\.\\d+\\.\\d+";

    private static final Comparator<SemVer> ORDER = Comparator
        .comparingInt(SemVer::major)
        .thenComparingInt(SemVer::minor)
        .thenComparingInt(SemVer::patch);

    public SemVer {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new JsonException("Version components must not be negative");
        }
    }

    public static SemVer parse(String text) {
        if (!text.matches(VERSION)) {
            throw new JsonException("'" + text + "' is not a version like 1.8.0");
        }

        String[] parts = text.split("\\.");

        try {
            return new SemVer(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException e) {
            throw new JsonException("'" + text + "' is not a version like 1.8.0", e);
        }
    }

    public static SemVer parse(JsonArray array) {
        if (array.size() != 3) {
            throw new JsonException("A version array must hold 3 integers");
        }

        int[] parts = new int[3];

        for (int i = 0; i < parts.length; i++) {
            if (!(array.get(i) instanceof JsonPrimitive primitive) || !primitive.isNumber()
                || primitive.getAsDouble() != primitive.getAsInt()) {
                throw new JsonException("A version array must hold 3 integers");
            }

            parts[i] = primitive.getAsInt();
        }

        return new SemVer(parts[0], parts[1], parts[2]);
    }

    @Override
    public int compareTo(SemVer other) {
        return ORDER.compare(this, other);
    }
}
