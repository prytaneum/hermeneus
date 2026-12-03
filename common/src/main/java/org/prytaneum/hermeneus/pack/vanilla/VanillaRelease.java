package org.prytaneum.hermeneus.pack.vanilla;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.Objects;
import java.util.Properties;

public record VanillaRelease(String version, URI archive, String sha256) {

    private static final String PINNED = "/hermeneus.vanilla.properties";
    private static final String ARCHIVE = "https://github.com/Mojang/bedrock-samples/releases/download/"
        + "v%1$s/bedrock-samples-v%1$s-full.zip";

    /**
     * The release pinned in {@code gradle.properties} when the mod was built.
     */
    public static VanillaRelease pinned() {
        var properties = new Properties();

        try (InputStream input = VanillaRelease.class.getResourceAsStream(PINNED)) {
            properties.load(Objects.requireNonNull(input, PINNED));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + PINNED, e);
        }

        String version = properties.getProperty("version");
        return new VanillaRelease(version, URI.create(ARCHIVE.formatted(version)), properties.getProperty("sha256"));
    }
}
