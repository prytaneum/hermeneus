package org.prytaneum.hermeneus.client.pack.reload;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.jspecify.annotations.Nullable;

public final class LoadedDefinitions {

    private static final AtomicReference<@Nullable ClientDefinitions> CURRENT = new AtomicReference<>();

    private LoadedDefinitions() {
    }

    public static Optional<ClientDefinitions> get() {
        return Optional.ofNullable(CURRENT.get());
    }

    public static Optional<ClientDefinitions> swap(ClientDefinitions next) {
        return Optional.ofNullable(CURRENT.getAndSet(next));
    }
}
