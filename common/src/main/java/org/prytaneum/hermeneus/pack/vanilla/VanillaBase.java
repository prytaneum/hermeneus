package org.prytaneum.hermeneus.pack.vanilla;

import java.io.IOException;
import java.net.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;

import net.minecraft.util.HttpUtil;
import org.prytaneum.hermeneus.Constants;

public final class VanillaBase {

    private static final int MAX_ARCHIVE_BYTES = 512 * 1024 * 1024;

    private VanillaBase() {
    }

    public static void install(Path gameDirectory, VanillaRelease release, Proxy proxy) {
        Path folder = gameDirectory.resolve(Constants.MOD_ID).resolve("vanilla");
        Path installed = folder.resolve(release.version());

        if (Files.isDirectory(installed)) {
            Constants.LOG.info("Bedrock vanilla base {} is already installed at {}", release.version(), installed);
            return;
        }

        try {
            Path archive = download(folder, release, proxy);
            Path staging = folder.resolve(release.version() + ".part");
            Constants.LOG.info("Unpacking Bedrock vanilla base {}", release.version());
            int files = VanillaArchive.extract(archive, staging);

            Files.move(staging, installed, StandardCopyOption.ATOMIC_MOVE);

            Constants.LOG.info(
                "Installed Bedrock vanilla base {} ({} files) at {}",
                release.version(), files, installed
            );

            Files.delete(archive);
        } catch (IOException | RuntimeException e) {
            Constants.LOG.warn(
                "Failed to install Bedrock vanilla base {} from {}, will retry at the next start",
                release.version(),
                release.archive(),
                e
            );
        }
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
