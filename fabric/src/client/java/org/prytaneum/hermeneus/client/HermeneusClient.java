package org.prytaneum.hermeneus.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.server.InventoryCommand;

public class HermeneusClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register(
            (dispatcher, buildContext) -> dispatcher.register(
                ClientCommands.literal(Constants.MOD_ID)
                    .then(InventoryCommand.create(FabricClientCommandSource::sendFeedback))
            )
        );
    }
}
