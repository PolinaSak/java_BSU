// 6. Написать функциональный интерфейс с методом, который принимает три дробных числа: a, b, c и возвращает тоже дробное число. Написать реализацию такого интерфейса в виде лямбда-выражения, которое возвращает дискриминант.
// 20. С помощью лямбда-выражений вычислить факториал заданного числа
// 34. Написать программу, возвращающую значения числа Пи, используя лямбда-выражения.

package interfaces;

import java.util.Scanner;


public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        runDiscriminant(scanner);
        runFactorial(scanner);
        runPi();
    }

    private static void runDiscriminant(Scanner scanner) {
        System.out.println("Дискриминант");

        double a = readDouble(scanner, "a");
        double b = readDouble(scanner, "b");
        double c = readDouble(scanner, "c");

        double custom = Discriminants.withCustomInterface(a, b, c);
        double builtIn = Discriminants.withBuiltInInterface(a, b, c);

        System.out.println("D (свой функциональный интерфейс)  = " + custom);
        System.out.println("D (встроенный Function)            = " + builtIn);
    }

    private static void runFactorial(Scanner scanner) {
        System.out.println("Факториал");
        System.out.print("Введите n: ");
        try {
            int n = Integer.parseInt(scanner.nextLine().trim());
            System.out.println(n + "! = " + Factorial.FACTORIAL.applyAsLong(n));
        } catch (NumberFormatException e) {
            System.out.println("Нужно целое число.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (ArithmeticException e) {
            System.out.println("Слишком большое n: результат не помещается в long (максимум 20).");
        }
    }

    private static void runPi() {
        System.out.println("Число Пи");
        System.out.println("Пи (Math.PI)         = " + Pi.PI.get());
        System.out.println("Пи (ряд, 1 000 000)  = " + Pi.LEIBNIZ.applyAsDouble(1_000_000));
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

    static double parseDouble(String text) {
        if (text == null) {
            throw new NumberFormatException("null");
        }
        return Double.parseDouble(text.trim().replace(',', '.'));
    }
}
