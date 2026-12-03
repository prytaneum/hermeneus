package org.prytaneum.hermeneus.client;

import java.net.Proxy;
import java.nio.file.Path;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.prytaneum.hermeneus.pack.vanilla.VanillaBase;
import org.prytaneum.hermeneus.pack.vanilla.VanillaRelease;

public final class ClientStartup {

    private ClientStartup() {
    }

    public static void start(Minecraft minecraft) {
        Path gameDirectory = minecraft.gameDirectory.toPath();
        Proxy proxy = minecraft.getProxy();

        Util.nonCriticalIoPool().execute(() -> {
            VanillaRelease release = VanillaRelease.pinned();

            if (VanillaBase.install(gameDirectory, release, proxy)) {
                minecraft.execute(minecraft::reloadResourcePacks);
            }
        });
    }
}
