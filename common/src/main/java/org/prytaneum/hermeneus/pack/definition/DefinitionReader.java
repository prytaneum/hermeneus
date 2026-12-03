package org.prytaneum.hermeneus.pack.definition;

import java.util.List;

import com.google.gson.JsonObject;

public interface DefinitionReader<T> {
    String folder();

    List<Definition<T>> read(JsonObject file);
}
