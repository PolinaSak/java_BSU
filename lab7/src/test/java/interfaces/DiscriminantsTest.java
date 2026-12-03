package interfaces;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscriminantsTest {

    private static final double DELTA = 1e-9;

    @ParameterizedTest(name = "a={0}, b={1}, c={2} -> D={3}")
    @CsvSource({
            "1, -3, 2, 1",         // D > 0, два корня
            "1, 2, 1, 0",          // D = 0, один корень
            "1, 1, 1, -3",         // D < 0, корней нет
            "2, 5, -3, 49",        // D > 0
            "-1, 4, 5, 36",        // отрицательное a
            "0, 5, 7, 25",         // a = 0 (формула всё равно даёт b^2)
            "0, 0, 0, 0",          // все нули
            "1.5, 3, 1.5, 0",      // дробные, D = 0
            "0.5, -1.5, 1, 0.25",  // дробные, D > 0
            "-2.5, 0, 4, 40"       // b = 0
    })
    @DisplayName("Свой функциональный интерфейс считает дискриминант")
    void customInterface(double a, double b, double c, double expected) {
        assertEquals(expected, Discriminants.CUSTOM.calculate(a, b, c), DELTA);
        assertEquals(expected, Discriminants.withCustomInterface(a, b, c), DELTA);
    }

    @ParameterizedTest(name = "a={0}, b={1}, c={2} -> D={3}")
    @CsvSource({
            "1, -3, 2, 1",
            "1, 2, 1, 0",
            "1, 1, 1, -3",
            "2, 5, -3, 49",
            "-1, 4, 5, 36",
            "0, 5, 7, 25",
            "0, 0, 0, 0",
            "1.5, 3, 1.5, 0",
            "0.5, -1.5, 1, 0.25",
            "-2.5, 0, 4, 40"
    })
    @DisplayName("Встроенный Function считает дискриминант")
    void builtInInterface(double a, double b, double c, double expected) {
        assertEquals(expected, Discriminants.BUILT_IN.apply(a).apply(b).apply(c), DELTA);
        assertEquals(expected, Discriminants.withBuiltInInterface(a, b, c), DELTA);
    }

    @ParameterizedTest(name = "a={0}, b={1}, c={2}")
    @CsvSource({
            "1, -3, 2",
            "3.7, -2.2, 0.9",
            "-4, 0.1, 12.5",
            "1000000, 2000000, 1000000",
            "0.000001, 0.000002, 0.000001"
    })
    @DisplayName("Оба способа дают одинаковый результат")
    void bothWaysAgree(double a, double b, double c) {
        assertEquals(
                Discriminants.withCustomInterface(a, b, c),
                Discriminants.withBuiltInInterface(a, b, c),
                0.0
        );
    }

    @Test
    @DisplayName("Лямбда соответствует DiscriminantCalculator и вызывается напрямую")
    void lambdaCanBeCreatedInline() {
        DiscriminantCalculator calculator = (a, b, c) -> b * b - 4 * a * c;
        assertEquals(1.0, calculator.calculate(1, -3, 2), DELTA);
    }

    @Test
    @DisplayName("Знак дискриминанта определяет число корней")
    void signOfDiscriminant() {
        assertEquals(1, Math.signum(Discriminants.withCustomInterface(1, -3, 2)), 0.0);
        assertEquals(0, Math.signum(Discriminants.withCustomInterface(1, 2, 1)), 0.0);
        assertEquals(-1, Math.signum(Discriminants.withBuiltInInterface(1, 1, 1)), 0.0);
    }
}
