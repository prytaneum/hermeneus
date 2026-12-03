package org.prytaneum.hermeneus;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.prytaneum.hermeneus.server.HermeneusCommands;
import org.prytaneum.hermeneus.server.HermeneusServer;

@Mod(Constants.MOD_ID)
public class Hermeneus {

    public Hermeneus() {
        NeoForge.EVENT_BUS.addListener(
            (RegisterCommandsEvent event) -> HermeneusCommands.register(event.getDispatcher())
        );

        NeoForge.EVENT_BUS.addListener(
            (ServerAboutToStartEvent event) -> HermeneusServer.start(event.getServer().getServerDirectory())
        );
    }
}
