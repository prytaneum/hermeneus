package org.prytaneum.hermeneus.molang;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.prytaneum.hermeneus.molang.ast.Expression;
import org.prytaneum.hermeneus.molang.parse.MolangParser;

public final class ExpressionCache {

    private final Map<String, Expression> expressions = new ConcurrentHashMap<>();

    public Expression get(String source) {
        return expressions.computeIfAbsent(source, key -> ConstantFolder.fold(MolangParser.parse(key)));
    }
}
