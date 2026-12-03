package org.prytaneum.hermeneus.server;

import java.util.List;
import java.util.function.BiConsumer;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.network.chat.Component;
import org.prytaneum.hermeneus.pack.BedrockPack;
import org.prytaneum.hermeneus.pack.repository.BedrockPacks;

public final class InventoryCommand {

    private InventoryCommand() {
    }

    public static <S> LiteralArgumentBuilder<S> create(BiConsumer<S, Component> feedback) {
        return LiteralArgumentBuilder.<S>literal("inventory").executes(context -> {
            S source = context.getSource();
            List<BedrockPack> packs = BedrockPacks.all();

            if (packs.isEmpty()) {
                feedback.accept(source, Component.literal("No Bedrock packs loaded"));
            }

            for (BedrockPack pack : packs) {
                feedback.accept(source, Component.literal(pack.name() + " " + pack.version()));
                pack.inventory().filesPerFolder().forEach((folder, count) ->
                    feedback.accept(source, Component.literal("  " + folder + ": " + count)));
            }
            return packs.size();
        });
    }
}
