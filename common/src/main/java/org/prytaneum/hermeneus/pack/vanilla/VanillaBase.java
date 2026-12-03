package org.prytaneum.hermeneus.pack.vanilla;

import java.io.IOException;
import java.net.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Optional;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;

import net.minecraft.util.HttpUtil;
import org.prytaneum.hermeneus.Constants;

public final class VanillaBase {

    private static final int MAX_ARCHIVE_BYTES = 512 * 1024 * 1024;

    private VanillaBase() {
    }

    public static Optional<Path> installed(Path gameDirectory, VanillaRelease release) {
        return Optional.of(folder(gameDirectory).resolve(release.version())).filter(Files::isDirectory);
    }

    /** Returns true only when a new copy was installed. */
    public static boolean install(Path gameDirectory, VanillaRelease release, Proxy proxy) {
        Optional<Path> existing = installed(gameDirectory, release);

        if (existing.isPresent()) {
            Constants.LOG.info("Bedrock vanilla base {} is already installed at {}", release.version(), existing.get());
            return false;
        }

        Path folder = folder(gameDirectory);
        Path target = folder.resolve(release.version());

        try {
            Path archive = download(folder, release, proxy);
            Path staging = folder.resolve(release.version() + ".part");
            Constants.LOG.info("Unpacking Bedrock vanilla base {}", release.version());
            int files = VanillaArchive.extract(archive, staging);

            Files.move(staging, target, StandardCopyOption.ATOMIC_MOVE);

            Constants.LOG.info(
                "Installed Bedrock vanilla base {} ({} files) at {}",
                release.version(), files, target
            );

            deleteArchive(archive);
            return true;
        } catch (IOException | RuntimeException e) {
            Constants.LOG.warn(
                "Failed to install Bedrock vanilla base {} from {}, will retry at the next start",
                release.version(),
                release.archive(),
                e
            );
            return false;
        }
    }

    private static void deleteArchive(Path archive) {
        try {
            Files.delete(archive);
        } catch (IOException e) {
            Constants.LOG.warn("Could not delete the downloaded archive {}", archive, e);
        }
    }

    private static Path folder(Path gameDirectory) {
        return gameDirectory.resolve(Constants.MOD_ID).resolve("vanilla");
    }

    private static Path download(Path folder, VanillaRelease release, Proxy proxy) throws IOException {
        return HttpUtil.downloadFile(
            folder,
            release.archive().toURL(),
            Map.of(),
            Hashing.sha256(),
            HashCode.fromString(release.sha256()),
            MAX_ARCHIVE_BYTES,
            proxy,
            new DownloadLog(release)
        );
    }
}
