package by.beschastnov.algorithms;

/**
 * Если задано 32-битное знаковое целое число x, верните значение x с перевернутыми цифрами.
 * Если переворачивание x приводит к выходу значения за пределы диапазона 32-битных знаковых целых чисел, верните значение 0.
 * Предположим, что среда не позволяет хранить 64-битные целые числа (знаковые или беззнаковые).
 *
 * Пример 1:
 *
 * Входные данные: x = 123
 *  Выходные данные: 321
 * Пример 2:
 *
 * Вход: x = -123
 *  Выход: -321
 * Пример 3:
 *
 * Входные данные: x = 120
 *  Выходные данные: 21
 *
 *
 * Ограничения:
 *
 * -231 <= x <= 231 - 1
 */
public class ReverseInteger {

    public static void main(String[] args) {
        int x = 123;
        int result = reverse(x);
        System.out.println(x + " / " + result);
    }

    public static int reverse(int x) {
        int result = 0;
        while (x != 0) {
            int digit = x % 10;
            x = x / 10;
            if (result > Integer.MAX_VALUE / 10 || (result == Integer.MAX_VALUE / 10 && digit > 7)) {
                return 0;
            }
            if (result < Integer.MIN_VALUE / 10 || (result == Integer.MIN_VALUE / 10 && digit < -8)) {
                return 0;
            }
            result = result * 10 + digit;


        }
        return result;
    }
}
