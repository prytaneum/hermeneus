package org.prytaneum.hermeneus.molang.ast;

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
}
