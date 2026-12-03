package org.prytaneum.hermeneus.molang.query;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.prytaneum.hermeneus.Constants;
import org.prytaneum.hermeneus.molang.runtime.Bindings;

public final class QueryRegistry<C> {

    private static final String PREFIX = "query.";

    private final Map<String, Query<C>> queries;
    private final Set<String> reported = ConcurrentHashMap.newKeySet();

    public QueryRegistry(Map<String, Query<C>> queries) {
        var prefixed = new HashMap<String, Query<C>>();
        queries.forEach((name, query) -> prefixed.put(PREFIX + name, query));

        this.queries = Map.copyOf(prefixed);
    }

    public Bindings bind(C context) {
        return (name, arguments) -> {
            Query<C> query = queries.get(name);

            if (query == null) {
                if (name.startsWith(PREFIX) && reported.add(name.substring(PREFIX.length()))) {
                    Constants.LOG.info("Molang query {} is not implemented; it evaluates to 0",
                        name.substring(PREFIX.length()));
                }

                return null;
            }

            return query.evaluate(context, arguments);
        };
    }
}
