package org.prytaneum.hermeneus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.prytaneum.hermeneus.pack.vanilla.VanillaBase;
import org.prytaneum.hermeneus.pack.vanilla.VanillaRelease;

public final class ClientStartup {

    private ClientStartup() {
    }

    public static void start(Minecraft minecraft) {
        Util.nonCriticalIoPool().execute(() -> VanillaBase.install(
            minecraft.gameDirectory.toPath(), VanillaRelease.pinned(), minecraft.getProxy())
        );
    }
}
