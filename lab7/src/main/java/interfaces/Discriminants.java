package interfaces;

import java.util.function.Function;

public final class Discriminants {

    private Discriminants() {
    }
    
    public static final DiscriminantCalculator CUSTOM =
            (a, b, c) -> b * b - 4 * a * c;

    public static final Function<Double, Function<Double, Function<Double, Double>>> BUILT_IN =
            a -> b -> c -> b * b - 4 * a * c;
            
    public static double withCustomInterface(double a, double b, double c) {
        return CUSTOM.calculate(a, b, c);
    }

    public static double withBuiltInInterface(double a, double b, double c) {
        return BUILT_IN.apply(a).apply(b).apply(c);
    }
}
