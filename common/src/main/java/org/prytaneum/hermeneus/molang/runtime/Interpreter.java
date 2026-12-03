package org.prytaneum.hermeneus.molang.runtime;

import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.molang.ast.Expression;

public final class Interpreter {

    private static final int MAX_LOOP_COUNT = 1024;
    private static final int MAX_ITERATIONS = 1 << 16;

    private final Struct temps = new Struct();
    private Flow flow = Flow.NORMAL;
    private Value returned = Value.ZERO;
    private int iterations;
    private Environment environment;

    private Interpreter(Environment environment) {
        this.environment = environment;
    }

    public static Value evaluate(Expression expression, Environment environment) {
        var interpreter = new Interpreter(environment);
        Value result = interpreter.eval(expression);
        return interpreter.flow == Flow.RETURN ? interpreter.returned : result;
    }

    private Value eval(Expression expression) {
        return switch (expression) {
            case Expression.Constant(double value) -> Value.of(value);
            case Expression.Text(String value) -> new Value.Text(value);
            case Expression.Name(String name) -> orZero(read(name));
            case Expression.Call call -> call(call);
            case Expression.Index(Expression array, Expression index) -> index(eval(array), eval(index));
            case Expression.Not(Expression operand) -> Value.of(!eval(operand).asBoolean());
            case Expression.Negate(Expression operand) -> Value.of(-eval(operand).asNumber());
            case Expression.Binary binary -> binary(binary);
            case Expression.Ternary(Expression condition, Expression then, Expression otherwise) ->
                eval(eval(condition).asBoolean() ? then : otherwise);
            case Expression.Assign(Expression target, Expression value) -> assign(target, eval(value));
            case Expression.Arrow arrow -> orZero(through(arrow, this::eval));
            case Expression.Block(List<Expression> statements) -> block(statements);
            case Expression.Return(Expression value) -> signalReturn(eval(value));
            case Expression.Break() -> signal(Flow.BREAK);
            case Expression.Continue() -> signal(Flow.CONTINUE);
        };
    }

    private Value binary(Expression.Binary binary) {
        Expression left = binary.left();
        Expression right = binary.right();

        return switch (binary.operator()) {
            case COALESCE -> {
                Value value = resolve(left);
                yield value != null ? value : eval(right);
            }
            case OR -> Value.of(eval(left).asBoolean() || eval(right).asBoolean());
            case AND -> Value.of(eval(left).asBoolean() && eval(right).asBoolean());
            case EQUAL -> Value.of(equal(eval(left), eval(right)));
            case NOT_EQUAL -> Value.of(!equal(eval(left), eval(right)));
            case LESS -> Value.of(number(left) < number(right));
            case LESS_OR_EQUAL -> Value.of(number(left) <= number(right));
            case GREATER -> Value.of(number(left) > number(right));
            case GREATER_OR_EQUAL -> Value.of(number(left) >= number(right));
            case ADD -> Value.of(number(left) + number(right));
            case SUBTRACT -> Value.of(number(left) - number(right));
            case MULTIPLY -> Value.of(number(left) * number(right));
            case DIVIDE -> divide(number(left), number(right));
        };
    }

    private double number(Expression expression) {
        return eval(expression).asNumber();
    }

    private static Value divide(double dividend, double divisor) {
        return divisor == 0 ? Value.ZERO : Value.of(dividend / divisor);
    }

    private static boolean equal(Value left, Value right) {
        if (left instanceof Value.Number(double a) && right instanceof Value.Number(double b)) {
            return a == b;
        }

        return left.equals(right);
    }

    private static Value index(Value array, Value index) {
        return array instanceof Value.Array elements ? elements.get(index.asNumber()) : Value.ZERO;
    }

    private Value call(Expression.Call call) {
        List<Expression> arguments = call.arguments();

        return switch (call.function()) {
            case "loop" -> arguments.size() == 2 ? loop(arguments.get(0), arguments.get(1)) : Value.ZERO;
            case "for_each" -> arguments.size() == 3
                ? forEach(arguments.get(0), arguments.get(1), arguments.get(2))
                : Value.ZERO;
            default ->
                orZero(environment.bindings().resolve(call.function(), arguments.stream().map(this::eval).toList()));
        };
    }

    private Value loop(Expression count, Expression body) {
        int times = (int) Math.min(eval(count).asNumber(), MAX_LOOP_COUNT);

        for (int i = 0; i < times; i++) {
            if (!iterate(body)) {
                break;
            }
        }

        return Value.ZERO;
    }

    private Value forEach(Expression variable, Expression array, Expression body) {
        if (!(variable instanceof Expression.Name(String name)) || writableScope(name) == null
            || !(eval(array) instanceof Value.Array(List<Value> elements))) {
            return Value.ZERO;
        }

        for (Value element : elements) {
            write(name, element);

            if (!iterate(body)) {
                break;
            }
        }

        return Value.ZERO;
    }

    private boolean iterate(Expression body) {
        if (++iterations > MAX_ITERATIONS) {
            throw new IllegalStateException("Loops ran more than " + MAX_ITERATIONS + " times");
        }

        eval(body);

        return switch (flow) {
            case NORMAL -> true;
            case CONTINUE -> {
                flow = Flow.NORMAL;
                yield true;
            }
            case BREAK -> {
                flow = Flow.NORMAL;
                yield false;
            }
            case RETURN -> false;
        };
    }

    private Value block(List<Expression> statements) {
        for (Expression statement : statements) {
            eval(statement);

            if (flow != Flow.NORMAL) {
                break;
            }
        }

        return Value.ZERO;
    }

    private Value signalReturn(Value value) {
        returned = value;
        flow = Flow.RETURN;
        return value;
    }

    private Value signal(Flow signal) {
        flow = signal;
        return Value.ZERO;
    }

    private Value assign(Expression target, Value value) {
        return switch (target) {
            case Expression.Name(String name) -> write(name, value);
            case Expression.Arrow arrow -> {
                through(arrow, body -> assign(body, value));
                yield value;
            }
            default -> throw new IllegalArgumentException("Can't assign to " + target);
        };
    }

    private @Nullable Value resolve(Expression expression) {
        return switch (expression) {
            case Expression.Name(String name) -> read(name);
            case Expression.Arrow arrow -> through(arrow, this::resolve);
            default -> eval(expression);
        };
    }

    private @Nullable Value through(Expression.Arrow arrow, Function<Expression, @Nullable Value> action) {
        if (!(eval(arrow.entity()) instanceof Value.Entity(Environment target))) {
            return null;
        }

        Environment outer = environment;
        environment = target;
        Value result = action.apply(arrow.body());
        environment = outer;

        return result;
    }

    private @Nullable Value read(String name) {
        int dot = name.indexOf('.');
        Struct scope = scope(dot < 0 ? name : name.substring(0, dot));

        if (scope == null) {
            return environment.bindings().resolve(name, List.of());
        }

        return dot < 0 ? scope : scope.get(name.substring(dot + 1));
    }

    private Value write(String name, Value value) {
        Struct scope = writableScope(name);

        if (scope == null) {
            throw new IllegalArgumentException("Can't assign to " + name);
        }

        scope.set(name.substring(name.indexOf('.') + 1), value);
        return value;
    }

    private @Nullable Struct writableScope(String name) {
        int dot = name.indexOf('.');

        if (dot < 0 || name.startsWith("context.")) {
            return null;
        }

        return scope(name.substring(0, dot));
    }

    private @Nullable Struct scope(String scope) {
        return switch (scope) {
            case "variable" -> environment.variables();
            case "temp" -> temps;
            case "context" -> environment.context();
            default -> null;
        };
    }

    private static Value orZero(@Nullable Value value) {
        return value != null ? value : Value.ZERO;
    }

    private enum Flow {
        NORMAL, BREAK, CONTINUE, RETURN
    }
}
