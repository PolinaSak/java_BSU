// 6. Написать функциональный интерфейс с методом, который принимает три дробных числа: a, b, c и возвращает тоже дробное число. Написать реализацию такого интерфейса в виде лямбда-выражения, которое возвращает дискриминант.

package interfaces;

import java.util.Scanner;


public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double a = readDouble(scanner, "a");
        double b = readDouble(scanner, "b");
        double c = readDouble(scanner, "c");

        double custom = Discriminants.withCustomInterface(a, b, c);
        double builtIn = Discriminants.withBuiltInInterface(a, b, c);

        System.out.println("D (свой функциональный интерфейс)  = " + custom);
        System.out.println("D (встроенный Function)            = " + builtIn);
    }

    private static double readDouble(Scanner scanner, String name) {
        while (true) {
            System.out.print("Введите " + name + ": ");
            String line = scanner.nextLine();
            try {
                return parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Некорректное число, попробуйте ещё раз.");
            }
        }
    }

    /**
     * Разбирает дробное число; допускает и точку, и запятую как разделитель.
     *
     * @throws NumberFormatException если строка не является числом
     */
    static double parseDouble(String text) {
        if (text == null) {
            throw new NumberFormatException("null");
        }
        return Double.parseDouble(text.trim().replace(',', '.'));
    }
}
