package org.prytaneum.hermeneus.pack.definition;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.json.JsonException;
import org.prytaneum.hermeneus.pack.load.JsonFiles;
import org.prytaneum.hermeneus.pack.load.PackStack;

public final class DefinitionLoading {

    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;

    private DefinitionLoading() {
    }

    public static <T> DefinitionSet<T> load(PackStack stack, DefinitionReader<T> reader) {
        var merged = new HashMap<String, T>();

        for (PackStack.LayerFiles layer : stack.layeredFiles(reader.folder())) {
            loadLayer(layer, reader).forEach((identifier, source) -> merged.put(identifier, source.definition().value()));
        }

        return new DefinitionSet<>(merged);
    }

    private static <T> Map<String, Source<T>> loadLayer(PackStack.LayerFiles layer, DefinitionReader<T> reader) {
        var winners = new HashMap<String, Source<T>>();

        for (Path file : layer.files()) {
            if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json")) {
                continue;
            }

            try {
                for (Definition<T> definition : reader.read(JsonFiles.readObject(file, MAX_FILE_BYTES))) {
                    offer(winners, layer.layer(), new Source<>(definition, file));
                }
            } catch (IOException | JsonException e) {
                Constants.LOG.warn("Skipping {} in layer {}: {}", file, layer.layer(), e.getMessage());
            } catch (RuntimeException e) {
                Constants.LOG.warn("Skipping {} in layer {}", file, layer.layer(), e);
            }
        }

        return winners;
    }

    private static <T> void offer(Map<String, Source<T>> winners, Path layer, Source<T> candidate) {
        String identifier = candidate.definition().identifier();
        Source<T> current = winners.get(identifier);
        int order = current == null ? 1 : candidate.version().compareTo(current.version());

        if (order == 0) {
            Constants.LOG.debug("Layer {} defines '{}' in {} and {} with the same version, using the latter",
                layer, identifier, current.file(), candidate.file());
        }

        if (order >= 0) {
            winners.put(identifier, candidate);
        }
    }

    private record Source<T>(Definition<T> definition, Path file) {

        SemVer version() {
            return definition.minEngineVersion();
        }
    }
}
