package interfaces;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MainTest {

    @Test
    @DisplayName("Точка как разделитель")
    void parsesDot() {
        assertEquals(2.5, Main.parseDouble("2.5"), 0.0);
    }

    @Test
    @DisplayName("Запятая как разделитель")
    void parsesComma() {
        assertEquals(2.5, Main.parseDouble("2,5"), 0.0);
    }

    @Test
    @DisplayName("Пробелы по краям игнорируются, отрицательные числа разбираются")
    void parsesWithSpacesAndSign() {
        assertEquals(-3.0, Main.parseDouble("  -3  "), 0.0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "1.2.3", "--5", "1,2,3"})
    @DisplayName("Некорректный ввод вызывает NumberFormatException")
    void rejectsInvalid(String input) {
        assertThrows(NumberFormatException.class, () -> Main.parseDouble(input));
    }

    @Test
    @DisplayName("null вызывает NumberFormatException")
    void rejectsNull() {
        assertThrows(NumberFormatException.class, () -> Main.parseDouble(null));
    }
}

