package interfaces;

import java.util.function.IntToDoubleFunction;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class Pi {

    public static final Supplier<Double> PI = () -> Math.PI;

    public static final IntToDoubleFunction LEIBNIZ = terms ->
            4 * IntStream.range(0, terms)
                    .mapToDouble(k -> (k % 2 == 0 ? 1.0 : -1.0) / (2 * k + 1))
                    .sum();
}