package interfaces;

import java.util.function.IntToLongFunction;
import java.util.stream.LongStream;

public class Factorial {

    public static final IntToLongFunction FACTORIAL = n -> {
        if (n < 0) {
            throw new IllegalArgumentException("Факториал определён только для n >= 0");
        }
        return LongStream.rangeClosed(1, n).reduce(1L, Math::multiplyExact);
    };
}