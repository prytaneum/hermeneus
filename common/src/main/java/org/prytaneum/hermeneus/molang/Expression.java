package org.prytaneum.hermeneus.molang;

import java.util.List;

public sealed interface Expression {
    record Constant(double value) implements Expression {
    }

    record Text(String value) implements Expression {
    }

    record Name(String name) implements Expression {
    }

    record Call(String function, List<Expression> arguments) implements Expression {
        public Call {
            arguments = List.copyOf(arguments);
        }
    }

    record Index(Expression array, Expression index) implements Expression {
    }

    record Not(Expression operand) implements Expression {
    }

    record Negate(Expression operand) implements Expression {
    }

    record Binary(Operator operator, Expression left, Expression right) implements Expression {
    }

    record Ternary(Expression condition, Expression then, Expression otherwise) implements Expression {
    }

    record Assign(Expression target, Expression value) implements Expression {
    }

    record Arrow(Expression entity, Expression body) implements Expression {
    }

    record Block(List<Expression> statements) implements Expression {
        public Block {
            statements = List.copyOf(statements);
        }
    }

    record Return(Expression value) implements Expression {
    }

    record Break() implements Expression {
    }

    record Continue() implements Expression {
    }

    enum Operator {
        COALESCE("??", 1),
        OR("||", 2),
        AND("&&", 3),
        EQUAL("==", 4),
        NOT_EQUAL("!=", 4),
        LESS("<", 5),
        LESS_OR_EQUAL("<=", 5),
        GREATER(">", 5),
        GREATER_OR_EQUAL(">=", 5),
        ADD("+", 6),
        SUBTRACT("-", 6),
        MULTIPLY("*", 7),
        DIVIDE("/", 7);

        private final String symbol;
        private final int precedence;

        Operator(String symbol, int precedence) {
            this.symbol = symbol;
            this.precedence = precedence;
        }

        public String symbol() {
            return symbol;
        }

        public int precedence() {
            return precedence;
        }
    }
}
