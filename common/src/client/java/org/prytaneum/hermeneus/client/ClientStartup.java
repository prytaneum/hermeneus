package org.prytaneum.hermeneus.client;

import java.net.Proxy;
import java.nio.file.Path;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.pack.load.PackStack;
import org.prytaneum.hermeneus.pack.repository.SelectedPackStack;
import org.prytaneum.hermeneus.pack.vanilla.VanillaBase;
import org.prytaneum.hermeneus.pack.vanilla.VanillaRelease;

public final class ClientStartup {

    private ClientStartup() {
    }

    public static void start(Minecraft minecraft) {
        Path gameDirectory = minecraft.gameDirectory.toPath();
        Proxy proxy = minecraft.getProxy();
        List<String> selectedIds = List.copyOf(minecraft.getResourcePackRepository().getSelectedIds());

        Util.nonCriticalIoPool().execute(() -> {
            VanillaRelease release = VanillaRelease.pinned();
            VanillaBase.install(gameDirectory, release, proxy);
            logStack(gameDirectory, release, selectedIds);
        });
    }

    private static void logStack(Path gameDirectory, VanillaRelease release, List<String> selectedIds) {
        try (PackStack stack = SelectedPackStack.open(gameDirectory, release, selectedIds)) {
            Constants.LOG.info(
                "Bedrock pack stack holds {} entity files and {} model files",
                stack.files("entity").size(), stack.files("models").size()
            );
        }
    }
}
