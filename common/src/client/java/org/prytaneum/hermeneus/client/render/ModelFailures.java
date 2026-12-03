package org.prytaneum.hermeneus.client.render;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.world.entity.EntityType;
import org.prytaneum.hermeneus.Constants;

public final class ModelFailures {

    private final Set<EntityType<?>> failed = ConcurrentHashMap.newKeySet();

    public boolean has(EntityType<?> type) {
        return failed.contains(type);
    }

    public void report(EntityType<?> type, RuntimeException failure) {
        if (failed.add(type)) {
            Constants.LOG.error("Bedrock model for {} failed to render, using the vanilla model", type, failure);
        }
    }
}
