package org.prytaneum.hermeneus.pack.load;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.BedrockPack;

public final class PackStack implements AutoCloseable {

    private static final String SUBPACKS = "subpacks";

    private final List<PackRoot> roots;
    private final List<Path> layers;

    private PackStack(List<PackRoot> roots, List<Path> layers) {
        this.roots = List.copyOf(roots);
        this.layers = List.copyOf(layers);
    }

    public static PackStack open(List<Selection> selections) {
        var roots = new ArrayList<PackRoot>();
        var layers = new ArrayList<Path>();

        for (Selection selection : selections) {
            Path source = selection.pack().source();

            try {
                PackRoot.open(source).ifPresentOrElse(root -> {
                    roots.add(root);
                    layers.add(root.path());
                    subpackLayer(root.path(), selection).ifPresent(layers::add);
                }, () -> Constants.LOG.warn("No Bedrock pack at {}, leaving it out", source));
            } catch (IOException | RuntimeException e) {
                Constants.LOG.warn("Failed to open Bedrock pack {}, leaving it out", source, e);
            }
        }

        return new PackStack(roots, layers);
    }

    public List<Path> layers() {
        return layers;
    }

    public Optional<Path> find(String path, List<String> extensions) {
        return layers.reversed().stream()
            .flatMap(layer -> extensions.stream().map(extension -> resolve(layer, path + "." + extension)))
            .flatMap(Optional::stream)
            .filter(Files::isRegularFile)
            .findFirst();
    }

    public List<LayerFiles> layeredFiles(String path) {
        return layers.stream()
            .map(layer -> new LayerFiles(layer, filesIn(layer, path).toList()))
            .toList();
    }

    @Override
    public void close() {
        for (PackRoot root : roots) {
            try {
                root.close();
            } catch (IOException e) {
                Constants.LOG.warn("Failed to close Bedrock pack {}", root.path(), e);
            }
        }
    }

    private static Optional<Path> subpackLayer(Path root, Selection selection) {
        String folder = selection.subpack();

        if (folder == null) {
            return Optional.empty();
        }

        boolean declared = selection.pack().subpacks().stream().anyMatch(subpack -> subpack.folder().equals(folder));
        Path layer = root.resolve(SUBPACKS).resolve(folder);

        if (!declared || !Files.isDirectory(layer)) {
            Constants.LOG.warn("Bedrock pack {} has no subpack '{}'", selection.pack().source(), folder);
            return Optional.empty();
        }

        return Optional.of(layer);
    }

    private static Stream<Path> filesIn(Path layer, String path) {
        Optional<Path> start = resolve(layer, path).filter(Files::exists);

        if (start.isEmpty()) {
            return Stream.empty();
        }

        try (Stream<Path> walk = Files.walk(start.get())) {
            return walk.filter(Files::isRegularFile)
                .filter(file -> !isSubpackFile(layer, file))
                .sorted(Comparator.comparing(file -> portableName(layer, file)))
                .toList()
                .stream();
        } catch (IOException | UncheckedIOException e) {
            Constants.LOG.warn("Failed to list {} in {}", path, layer, e);
            return Stream.empty();
        }
    }

    private static String portableName(Path layer, Path file) {
        var names = new ArrayList<String>();
        layer.normalize().relativize(file).forEach(name -> names.add(name.toString()));
        return String.join("/", names);
    }

    private static Optional<Path> resolve(Path layer, String path) {
        try {
            Path resolved = layer.resolve(path).normalize();

            if (resolved.startsWith(layer.normalize()) && !isSubpackFile(layer, resolved)) {
                return Optional.of(resolved);
            }

            Constants.LOG.warn("Rejected pack path '{}'", path);
        } catch (InvalidPathException e) {
            Constants.LOG.warn("Invalid pack path '{}'", path, e);
        }

        return Optional.empty();
    }

    private static boolean isSubpackFile(Path layer, Path file) {
        return layer.normalize().relativize(file.normalize()).startsWith(SUBPACKS);
    }

    public record LayerFiles(Path layer, List<Path> files) {
    }

    public record Selection(BedrockPack pack, @Nullable String subpack) {
    }
}
