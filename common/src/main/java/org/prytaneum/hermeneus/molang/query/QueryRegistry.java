package org.prytaneum.hermeneus.molang.query;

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
        this.queries = Map.copyOf(queries);
    }

    public Bindings bind(C context) {
        return (name, arguments) -> {
            if (!name.startsWith(PREFIX)) {
                return null;
            }

            String queryName = name.substring(PREFIX.length());
            Query<C> query = queries.get(queryName);

            if (query == null) {
                if (reported.add(queryName)) {
                    Constants.LOG.info("Molang query {} is not implemented; it evaluates to 0", queryName);
                }

                return null;
            }

            return query.evaluate(context, arguments);
        };
    }
}
