package org.prytaneum.hermeneus.molang.runtime;

import java.util.List;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;
import org.prytaneum.hermeneus.molang.ast.Expression;
import org.prytaneum.hermeneus.molang.ast.Scope;

public final class Interpreter {

    private static final int MAX_LOOP_COUNT = 1024;
    private static final int MAX_ITERATIONS = 1 << 16;

    private @Nullable Struct temps;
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

    public static double evaluateNumber(Expression expression, Environment environment) {
        var interpreter = new Interpreter(environment);
        double result = interpreter.number(expression);
        return interpreter.flow == Flow.RETURN ? interpreter.returned.asNumber() : result;
    }

    private Value eval(Expression expression) {
        return switch (expression) {
            case Expression.Constant(double value) -> Value.of(value);
            case Expression.Text(String value) -> new Value.Text(value);
            case Expression.Name name -> orZero(read(name));
            case Expression.Call call -> call(call);
            case Expression.Index(Expression array, Expression index) -> index(eval(array), number(index));
            case Expression.Not(Expression operand) -> Value.of(number(operand) == 0);
            case Expression.Negate(Expression operand) -> Value.of(-number(operand));
            case Expression.Binary binary -> binary(binary);
            case Expression.Ternary(Expression condition, Expression then, Expression otherwise) ->
                eval(number(condition) != 0 ? then : otherwise);
            case Expression.Assign(Expression target, Expression value) -> assign(target, eval(value));
            case Expression.Arrow arrow -> orZero(through(arrow, this::eval));
            case Expression.Block(List<Expression> statements) -> block(statements);
            case Expression.Return(Expression value) -> signalReturn(eval(value));
            case Expression.Break() -> signal(Flow.BREAK);
            case Expression.Continue() -> signal(Flow.CONTINUE);
        };
    }

    private Value binary(Expression.Binary binary) {
        return switch (binary.operator()) {
            case COALESCE -> coalesce(binary);
            case ADD, SUBTRACT, MULTIPLY, DIVIDE -> Value.of(number(binary));
            default -> Value.of(number(binary) != 0);
        };
    }

    private Value coalesce(Expression.Binary binary) {
        Value value = resolve(binary.left());
        return value != null ? value : eval(binary.right());
    }

    private double number(Expression expression) {
        return switch (expression) {
            case Expression.Constant(double value) -> value;
            case Expression.Negate(Expression operand) -> -number(operand);
            case Expression.Not(Expression operand) -> number(operand) == 0 ? 1 : 0;
            case Expression.Binary binary -> number(binary);
            case Expression.Ternary(Expression condition, Expression then, Expression otherwise) ->
                number(number(condition) != 0 ? then : otherwise);
            default -> eval(expression).asNumber();
        };
    }

    private double number(Expression.Binary binary) {
        Expression left = binary.left();
        Expression right = binary.right();

        return switch (binary.operator()) {
            case COALESCE -> coalesce(binary).asNumber();
            case OR -> number(left) != 0 || number(right) != 0 ? 1 : 0;
            case AND -> number(left) != 0 && number(right) != 0 ? 1 : 0;
            case EQUAL -> equal(eval(left), eval(right)) ? 1 : 0;
            case NOT_EQUAL -> equal(eval(left), eval(right)) ? 0 : 1;
            case LESS -> number(left) < number(right) ? 1 : 0;
            case LESS_OR_EQUAL -> number(left) <= number(right) ? 1 : 0;
            case GREATER -> number(left) > number(right) ? 1 : 0;
            case GREATER_OR_EQUAL -> number(left) >= number(right) ? 1 : 0;
            case ADD -> number(left) + number(right);
            case SUBTRACT -> number(left) - number(right);
            case MULTIPLY -> number(left) * number(right);
            case DIVIDE -> divide(number(left), number(right));
        };
    }

    private static double divide(double dividend, double divisor) {
        return divisor == 0 ? 0 : dividend / divisor;
    }

    private static boolean equal(Value left, Value right) {
        if (left instanceof Value.Number(double a) && right instanceof Value.Number(double b)) {
            return a == b;
        }

        return left.equals(right);
    }

    private static Value index(Value array, double index) {
        return array instanceof Value.Array elements ? elements.get(index) : Value.ZERO;
    }

    private Value call(Expression.Call call) {
        List<Expression> arguments = call.arguments();

        return switch (call.function()) {
            case "loop" -> arguments.size() == 2 ? loop(arguments.get(0), arguments.get(1)) : Value.ZERO;
            case "for_each" -> arguments.size() == 3
                ? forEach(arguments.get(0), arguments.get(1), arguments.get(2))
                : Value.ZERO;
            default -> orZero(environment.bindings().resolve(call.function(), evaluateAll(arguments)));
        };
    }

    private List<Value> evaluateAll(List<Expression> expressions) {
        if (expressions.isEmpty()) {
            return List.of();
        }

        var values = new Value[expressions.size()];

        for (int i = 0; i < values.length; i++) {
            values[i] = eval(expressions.get(i));
        }

        return List.of(values);
    }

    private Value loop(Expression count, Expression body) {
        int times = (int) Math.min(number(count), MAX_LOOP_COUNT);

        for (int i = 0; i < times; i++) {
            if (!iterate(body)) {
                break;
            }
        }

        return Value.ZERO;
    }

    private Value forEach(Expression variable, Expression array, Expression body) {
        if (!(variable instanceof Expression.Name name) || !writable(name)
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
            case Expression.Name name -> write(name, value);
            case Expression.Arrow arrow -> {
                through(arrow, body -> assign(body, value));
                yield value;
            }
            default -> throw new IllegalArgumentException("Can't assign to " + target);
        };
    }

    private @Nullable Value resolve(Expression expression) {
        return switch (expression) {
            case Expression.Name name -> read(name);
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

    private @Nullable Value read(Expression.Name name) {
        return switch (name.scope()) {
            case VARIABLE -> read(environment.variables(), name.path());
            case CONTEXT -> read(environment.context(), name.path());
            case TEMP -> name.path().isEmpty() ? temps() : temps == null ? null : temps.get(name.path());
            case OTHER -> environment.bindings().resolve(name.name(), List.of());
        };
    }

    private static @Nullable Value read(Struct scope, List<String> path) {
        return path.isEmpty() ? scope : scope.get(path);
    }

    private Value write(Expression.Name name, Value value) {
        if (!writable(name)) {
            throw new IllegalArgumentException("Can't assign to " + name.name());
        }

        Struct scope = name.scope() == Scope.VARIABLE ? environment.variables() : temps();
        scope.set(name.path(), value);
        return value;
    }

    private static boolean writable(Expression.Name name) {
        return (name.scope() == Scope.VARIABLE || name.scope() == Scope.TEMP) && !name.path().isEmpty();
    }

    private Struct temps() {
        if (temps == null) {
            temps = new Struct();
        }

        return temps;
    }

    private static Value orZero(@Nullable Value value) {
        return value != null ? value : Value.ZERO;
    }

    private enum Flow {
        NORMAL, BREAK, CONTINUE, RETURN
    }
}
