package org.prytaneum.hermeneus.server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.prytaneum.hermeneus.Constants;

public final class HermeneusServer {

    private HermeneusServer() {
    }

    public static void start(Path gameDirectory) {
        Path packs = gameDirectory.resolve(Constants.MOD_ID).resolve("packs");

        try {
            Files.createDirectories(packs);
        } catch (IOException e) {
            Constants.LOG.warn("Failed to create server pack folder {}", packs, e);
        }
    }
}
