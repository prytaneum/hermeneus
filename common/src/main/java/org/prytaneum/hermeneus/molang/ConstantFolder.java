package org.prytaneum.hermeneus.molang;

import java.util.List;

import org.prytaneum.hermeneus.molang.ast.Expression;
import org.prytaneum.hermeneus.molang.ast.Operator;
import org.prytaneum.hermeneus.molang.runtime.Environment;
import org.prytaneum.hermeneus.molang.runtime.Interpreter;
import org.prytaneum.hermeneus.molang.runtime.Struct;
import org.prytaneum.hermeneus.molang.runtime.Value;

public final class ConstantFolder {

    private static final Environment NOTHING = new Environment(new Struct(), new Struct(), (name, arguments) -> null);

    private ConstantFolder() {
    }

    public static Expression fold(Expression expression) {
        return switch (expression) {
            case Expression.Constant _,
                 Expression.Text _,
                 Expression.Name _,
                 Expression.Break _,
                 Expression.Continue _ -> expression;
            case Expression.Call(String function, List<Expression> arguments) ->
                new Expression.Call(function, foldAll(arguments));
            case Expression.Index(Expression array, Expression index) -> new Expression.Index(fold(array), fold(index));
            case Expression.Not(Expression operand) -> evaluateIfLiteral(new Expression.Not(fold(operand)));
            case Expression.Negate(Expression operand) -> evaluateIfLiteral(new Expression.Negate(fold(operand)));
            case Expression.Binary(Operator operator, Expression left, Expression right) ->
                evaluateIfLiteral(new Expression.Binary(operator, fold(left), fold(right)));
            case Expression.Ternary(Expression condition, Expression then, Expression otherwise) ->
                ternary(fold(condition), then, otherwise);
            case Expression.Assign(Expression target, Expression value) -> new Expression.Assign(target, fold(value));
            case Expression.Arrow(Expression entity, Expression body) -> new Expression.Arrow(fold(entity), fold(body));
            case Expression.Block(List<Expression> statements) -> new Expression.Block(foldAll(statements));
            case Expression.Return(Expression value) -> new Expression.Return(fold(value));
        };
    }

    private static List<Expression> foldAll(List<Expression> expressions) {
        return expressions.stream().map(ConstantFolder::fold).toList();
    }

    private static Expression ternary(Expression condition, Expression then, Expression otherwise) {
        if (!isLiteral(condition)) {
            return new Expression.Ternary(condition, fold(then), fold(otherwise));
        }

        return fold(Interpreter.evaluate(condition, NOTHING).asBoolean() ? then : otherwise);
    }

    private static Expression evaluateIfLiteral(Expression operation) {
        boolean literal = switch (operation) {
            case Expression.Not(Expression operand) -> isLiteral(operand);
            case Expression.Negate(Expression operand) -> isLiteral(operand);
            case Expression.Binary(Operator operator, Expression left, Expression right) ->
                isLiteral(left) && isLiteral(right);
            default -> false;
        };

        if (!literal) {
            return operation;
        }

        return switch (Interpreter.evaluate(operation, NOTHING)) {
            case Value.Number(double value) -> new Expression.Constant(value);
            case Value.Text(String value) -> new Expression.Text(value);
            default -> operation;
        };
    }

    private static boolean isLiteral(Expression expression) {
        return expression instanceof Expression.Constant || expression instanceof Expression.Text;
    }
}
