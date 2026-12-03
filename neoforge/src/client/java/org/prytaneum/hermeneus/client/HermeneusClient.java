package org.prytaneum.hermeneus.client;

import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStartedEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.client.pack.reload.BedrockReloadListener;
import org.prytaneum.hermeneus.server.InventoryCommand;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class HermeneusClient {

    public HermeneusClient(IEventBus modEventBus) {
        modEventBus.addListener((AddClientReloadListenersEvent event) ->
            event.addListener(BedrockReloadListener.ID, new BedrockReloadListener()));

        NeoForge.EVENT_BUS.addListener((ClientStartedEvent event) -> ClientStartup.start(event.getClient()));

        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) -> event.getDispatcher().register(
                Commands.literal(Constants.MOD_ID)
                    .then(InventoryCommand.create((source, line) -> source.sendSuccess(() -> line, false)))
            )
        );
    }
}
