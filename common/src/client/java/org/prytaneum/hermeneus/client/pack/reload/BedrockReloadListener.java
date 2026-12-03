package org.prytaneum.hermeneus.client.pack.reload;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.molang.ExpressionCache;
import org.prytaneum.hermeneus.pack.load.PackStack;
import org.prytaneum.hermeneus.pack.repository.SelectedPackStack;
import org.prytaneum.hermeneus.pack.vanilla.VanillaRelease;
import org.prytaneum.hermeneus.registry.Definitions;

public final class BedrockReloadListener implements PreparableReloadListener {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "definitions");

    private final AtomicReference<@Nullable Definitions> unpublished = new AtomicReference<>();

    @Override
    public CompletableFuture<Void> reload(
        SharedState state,
        Executor prepareExecutor,
        PreparationBarrier barrier,
        Executor applyExecutor
    ) {
        closeUnpublished();

        Minecraft minecraft = Minecraft.getInstance();
        Path gameDirectory = minecraft.gameDirectory.toPath();
        List<String> selectedIds = List.copyOf(minecraft.getResourcePackRepository().getSelectedIds());

        return CompletableFuture.supplyAsync(() -> prepare(gameDirectory, selectedIds), prepareExecutor)
            .thenCompose(barrier::wait)
            .thenAcceptAsync(this::publish, applyExecutor);
    }

    private Optional<Definitions> prepare(Path gameDirectory, List<String> selectedIds) {
        long start = System.nanoTime();

        try {
            PackStack stack = SelectedPackStack.open(gameDirectory, VanillaRelease.pinned(), selectedIds);
            var definitions = new Definitions(stack, new ExpressionCache());
            unpublished.set(definitions);

            Constants.LOG.info(
                "Loaded Bedrock definitions from layers {} in {} ms",
                stack.layers().stream().map(layer -> layer.toUri().toString()).toList(),
                (System.nanoTime() - start) / 1_000_000
            );

            return Optional.of(definitions);
        } catch (RuntimeException e) {
            Constants.LOG.error("Failed to load Bedrock definitions, keeping the previous ones", e);
            return Optional.empty();
        }
    }

    private void publish(Optional<Definitions> prepared) {
        prepared.ifPresent(definitions -> {
            unpublished.set(null);
            LoadedDefinitions.swap(definitions).ifPresent(Definitions::close);
        });
    }

    private void closeUnpublished() {
        Definitions leftover = unpublished.getAndSet(null);

        if (leftover != null) {
            leftover.close();
        }
    }
}
