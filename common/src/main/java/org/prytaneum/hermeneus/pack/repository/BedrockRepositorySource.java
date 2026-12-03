package org.prytaneum.hermeneus.pack.repository;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.load.BedrockPackLoader;

public record BedrockRepositorySource(Path folder) implements RepositorySource {

    private static final PackSource SOURCE = PackSource.create(
        description -> Component.empty()
            .append(description)
            .append(Component.literal(" (Bedrock)").withStyle(ChatFormatting.GREEN)),
        true
    );

    private static final PackSelectionConfig SELECTION = new PackSelectionConfig(false, Pack.Position.TOP, false);

    @Override
    public void loadPacks(Consumer<Pack> result) {
        var found = new HashMap<String, BedrockPack>();

        try (DirectoryStream<Path> contents = Files.newDirectoryStream(folder)) {
            for (Path path : contents) {
                try {
                    BedrockPackLoader.load(path).ifPresent(pack -> {
                        Pack javaPack = toJavaPack(pack);
                        found.put(javaPack.getId(), pack);
                        Constants.LOG.info("Found Bedrock pack '{}' {} with {} subpacks; files: {}",
                            pack.name(), pack.version(), pack.subpacks().size(), pack.inventory().summary());
                        result.accept(javaPack);
                    });
                } catch (IOException | RuntimeException e) {
                    Constants.LOG.warn("Failed to read Bedrock pack '{}', ignoring", path, e);
                }
            }
        } catch (IOException | DirectoryIteratorException e) {
            Constants.LOG.warn("Failed to list Bedrock packs in {}", folder, e);
        }

        BedrockPacks.replace(folder, found);
    }

    private static Pack toJavaPack(BedrockPack pack) {
        var location = new PackLocationInfo(
            "bedrock/" + pack.source().getFileName(),
            Component.literal(pack.name()),
            SOURCE,
            Optional.empty()
        );

        var metadata = new Pack.Metadata(
            Component.literal(pack.description()),
            PackCompatibility.COMPATIBLE,
            FeatureFlagSet.of(),
            List.of()
        );

        return new Pack(location, new Resources(pack), metadata, SELECTION);
    }

    private record Resources(BedrockPack pack) implements Pack.ResourcesSupplier {

        @Override
        public PackMetadataResources openMetadata(PackLocationInfo location) {
            return new Icon(location, pack.icon());
        }

        @Override
        public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata metadata) {
            return Stream.empty();
        }
    }

    private record Icon(PackLocationInfo location, byte @Nullable [] icon) implements PackMetadataResources {

        @Override
        public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
            if (icon == null || !String.join("/", path).equals("pack.png")) {
                return null;
            }

            return () -> new ByteArrayInputStream(icon);
        }

        @Override
        public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) {
            return null;
        }

        @Override
        public void close() {
        }
    }
}
