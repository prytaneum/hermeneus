package org.prytaneum.hermeneus.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.client.pack.reload.BedrockReloadListener;
import org.prytaneum.hermeneus.server.InventoryCommand;

public class HermeneusClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(ClientStartup::start);

        ResourceLoader.get(PackType.CLIENT_RESOURCES)
            .registerReloadListener(BedrockReloadListener.ID, new BedrockReloadListener());

        ClientCommandRegistrationCallback.EVENT.register(
            (dispatcher, buildContext) -> dispatcher.register(
                ClientCommands.literal(Constants.MOD_ID)
                    .then(InventoryCommand.create(FabricClientCommandSource::sendFeedback))
            )
        );
    }
}
