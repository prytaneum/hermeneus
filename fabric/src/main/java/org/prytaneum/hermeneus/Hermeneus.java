package org.prytaneum.hermeneus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.prytaneum.hermeneus.server.HermeneusCommands;
import org.prytaneum.hermeneus.server.HermeneusServer;

public class Hermeneus implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register(
            (dispatcher, registryAccess, environment) -> HermeneusCommands.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTING.register(
            server -> HermeneusServer.start(server.getServerDirectory()));
    }
}
