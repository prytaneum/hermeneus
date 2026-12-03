package org.prytaneum.hermeneus.client.render;

import java.util.Map;
import java.util.Optional;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.client.pack.reload.ClientDefinitions;

/**
 * Stand-in for client entity definitions: picks a model per entity type, only with
 * {@code -Dhermeneus.debug=true}.
 */
public final class DebugModels {

    private static final Map<EntityType<?>, Entry> ENTRIES = Map.of(
        EntityTypes.PIG, new Entry("geometry.pig.v3", "textures/entity/pig/pig_v3"),
        EntityTypes.COW, new Entry("geometry.cow.v2", "textures/entity/cow/cow_v2"),
        EntityTypes.ZOMBIE, new Entry("geometry.zombie.v1.8", "textures/entity/zombie/zombie")
    );

    private DebugModels() {
    }

    public static Optional<BedrockModelState> find(ClientDefinitions definitions, EntityType<?> type) {
        if (!Constants.DEBUG || definitions.failures().has(type)) {
            return Optional.empty();
        }

        Entry entry = ENTRIES.get(type);

        if (entry == null) {
            return Optional.empty();
        }

        return definitions.model(entry.geometry(), entry.texture());
    }

    private record Entry(String geometry, String texture) {
    }
}
