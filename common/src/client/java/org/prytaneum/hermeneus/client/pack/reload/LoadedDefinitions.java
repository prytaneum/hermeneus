package org.prytaneum.hermeneus.client.pack.reload;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.registry.Definitions;

public final class LoadedDefinitions {

    private static final AtomicReference<@Nullable Definitions> CURRENT = new AtomicReference<>();

    private LoadedDefinitions() {
    }

    public static Optional<Definitions> get() {
        return Optional.ofNullable(CURRENT.get());
    }

    public static Optional<Definitions> swap(Definitions next) {
        return Optional.ofNullable(CURRENT.getAndSet(next));
    }
}
