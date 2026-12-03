package org.prytaneum.hermeneus.pack.vanilla;

import java.util.OptionalLong;

import net.minecraft.util.HttpUtil;
import org.prytaneum.hermeneus.Constants;

final class DownloadLog implements HttpUtil.DownloadProgressListener {

    private static final int STEP_PERCENT = 25;

    private final VanillaRelease release;
    private long totalBytes;
    private long nextPercent = STEP_PERCENT;

    DownloadLog(VanillaRelease release) {
        this.release = release;
    }

    @Override
    public void requestStart() {
    }

    @Override
    public void downloadStart(OptionalLong sizeBytes) {
        totalBytes = sizeBytes.orElse(0);
        Constants.LOG.info("Downloading Bedrock vanilla base {} from {}. "
                + "These files belong to Mojang and are covered by the Minecraft EULA",
            release.version(), release.archive());
    }

    @Override
    public void downloadedBytes(long bytesSoFar) {
        if (totalBytes <= 0) {
            return;
        }

        long percent = bytesSoFar * 100 / totalBytes;

        if (percent < nextPercent) {
            return;
        }

        Constants.LOG.info("Downloading Bedrock vanilla base {}: {}% of {} MB",
            release.version(), percent, totalBytes / 1_000_000);
        nextPercent = (percent / STEP_PERCENT + 1) * STEP_PERCENT;
    }

    @Override
    public void requestFinished(boolean success) {
    }
}
