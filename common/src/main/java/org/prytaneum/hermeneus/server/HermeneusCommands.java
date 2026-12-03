package org.prytaneum.hermeneus.server;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.prytaneum.hermeneus.Constants;

public final class HermeneusCommands {

    private HermeneusCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Constants.MOD_ID)
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .executes(context -> {
                context.getSource().sendSuccess(
                    () -> Component.literal(Constants.MOD_NAME + " server commands aren't available yet"), false);
                return 1;
            })
            .then(InventoryCommand.create((source, line) -> source.sendSuccess(() -> line, false))));
    }
}
