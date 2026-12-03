package org.prytaneum.hermeneus.molang.parse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.prytaneum.hermeneus.molang.ast.Expression;
import org.prytaneum.hermeneus.molang.ast.Operator;
import org.prytaneum.hermeneus.molang.ast.Scope;

public final class MolangParser {

    private static final int MAX_LENGTH = 128 * 1024;
    private static final int MAX_DEPTH = 256;

    private static final Map<String, String> ALIASES =
        Map.of("q", "query", "v", "variable", "t", "temp", "c", "context");

    private final List<Token> tokens;
    private int next;
    private int depth;

    private MolangParser(List<Token> tokens) {
        this.tokens = tokens;
    }

    /**
     * @return the expression itself for a simple expression, or a {@link Expression.Block} for a script with {@code ;}
     * @throws IllegalArgumentException if the source is not valid Molang or exceeds the size limits
     */
    public static Expression parse(String source) {
        if (source.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Expression is longer than " + MAX_LENGTH + " characters");
        }

        var parser = new MolangParser(Lexer.tokenize(source));
        var statements = new ArrayList<Expression>();
        boolean script = false;

        do {
            statements.add(parser.expression());

            if (!parser.accept(";")) {
                break;
            }

            script = true;
        } while (parser.peek().type() != Token.Type.END);

        if (parser.peek().type() != Token.Type.END) {
            throw parser.error("Expected ';' or the end");
        }

        return script ? new Expression.Block(statements) : statements.getFirst();
    }

    private Expression expression() {
        int outer = depth;
        deepen();
        Expression target = conditional();

        if (accept("=")) {
            if (!isAssignable(target)) {
                throw error("Only variable and temp values can be assigned");
            }

            target = new Expression.Assign(target, expression());
        }

        depth = outer;
        return target;
    }

    private Expression conditional() {
        Expression condition = binary(0);

        if (!accept("?")) {
            return condition;
        }

        Expression then = expression();
        Expression otherwise = accept(":") ? expression() : new Expression.Constant(0);
        return new Expression.Ternary(condition, then, otherwise);
    }

    private Expression binary(int minimum) {
        int outer = depth;
        Expression left = unary();

        while (true) {
            Optional<Operator> operator = operator(peek())
                .filter(candidate -> candidate.precedence() > minimum);

            if (operator.isEmpty()) {
                depth = outer;
                return left;
            }

            next++;
            deepen();
            left = new Expression.Binary(operator.get(), left, binary(operator.get().precedence()));
        }
    }

    private Expression unary() {
        int outer = depth;
        deepen();
        Expression result = prefixed();
        depth = outer;
        return result;
    }

    private Expression prefixed() {
        if (accept("!")) {
            return new Expression.Not(unary());
        }

        if (accept("-")) {
            return new Expression.Negate(unary());
        }

        return suffixed(primary());
    }

    private Expression suffixed(Expression target) {
        if (accept("[")) {
            deepen();
            Expression index = expression();
            expect("]");
            return suffixed(new Expression.Index(target, index));
        }

        if (accept("->")) {
            deepen();
            return suffixed(new Expression.Arrow(target, primary()));
        }

        return target;
    }

    private Expression primary() {
        Token token = peek();

        if (accept("(")) {
            Expression inner = expression();
            expect(")");
            return inner;
        }

        if (accept("{")) {
            return block();
        }

        next++;

        return switch (token.type()) {
            case NUMBER -> new Expression.Constant(Double.parseDouble(token.text()));
            case STRING -> new Expression.Text(token.text());
            case IDENTIFIER -> word(token.text().toLowerCase(Locale.ROOT));
            case SYMBOL, END -> {
                next--;
                throw error("Expected a value");
            }
        };
    }

    private Expression word(String word) {
        return switch (word) {
            case "true" -> new Expression.Constant(1);
            case "false" -> new Expression.Constant(0);
            case "break" -> new Expression.Break();
            case "continue" -> new Expression.Continue();
            case "return" -> new Expression.Return(expression());
            default -> accept("(")
                ? new Expression.Call(expandAlias(word), arguments())
                : Expression.Name.of(expandAlias(word));
        };
    }

    private List<Expression> arguments() {
        var arguments = new ArrayList<Expression>();

        if (accept(")")) {
            return arguments;
        }

        do {
            arguments.add(expression());
        } while (accept(","));

        expect(")");
        return arguments;
    }

    private Expression block() {
        var statements = new ArrayList<Expression>();

        while (!accept("}")) {
            statements.add(expression());

            if (accept(";")) {
                continue;
            }

            expect("}");
        }

        return new Expression.Block(statements);
    }

    private Token peek() {
        return tokens.get(Math.min(next, tokens.size() - 1));
    }

    private boolean accept(String symbol) {
        if (peek().type() != Token.Type.SYMBOL || !peek().text().equals(symbol)) {
            return false;
        }

        next++;
        return true;
    }

    private void expect(String symbol) {
        if (!accept(symbol)) {
            throw error("Expected '" + symbol + "'");
        }
    }

    private void deepen() {
        if (++depth > MAX_DEPTH) {
            throw error("Expression is nested too deeply");
        }
    }

    private IllegalArgumentException error(String message) {
        Token token = peek();
        String found = token.type() == Token.Type.END ? "the end" : "'" + token.text() + "'";
        return new IllegalArgumentException(message + ", found " + found + " at " + token.position());
    }

    private static Optional<Operator> operator(Token token) {
        if (token.type() != Token.Type.SYMBOL) {
            return Optional.empty();
        }

        return Arrays.stream(Operator.values())
            .filter(operator -> operator.symbol().equals(token.text()))
            .findFirst();
    }

    private static boolean isAssignable(Expression target) {
        return switch (target) {
            case Expression.Name name ->
                (name.scope() == Scope.VARIABLE || name.scope() == Scope.TEMP) && !name.path().isEmpty();
            case Expression.Arrow(Expression entity, Expression body) -> isAssignable(body);
            default -> false;
        };
    }

    private static String expandAlias(String name) {
        int dot = name.indexOf('.');

        if (dot < 0) {
            return name;
        }

        String scope = name.substring(0, dot);
        return ALIASES.getOrDefault(scope, scope) + name.substring(dot);
    }
}
