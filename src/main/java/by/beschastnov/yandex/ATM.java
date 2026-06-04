package by.beschastnov.yandex;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 *        Банкомат взаимодействует с SDK, контракты для которого описаны ниже.
 *        Необходимо реализовать запрос на выдачу определенной суммы (в рублях).
 *        В случае, если нужную сумму выдать невозможно, отвечать отказом.
 *        Допустимые номиналы: 50₽, 100₽, 500₽, 1000₽, 5000₽.
 */

public class ATM {

    // Номиналы отсортированы по убыванию для жадного алгоритма
    private static final int[] DENOMINATIONS = {5000, 1000, 500, 100, 50};

    private final Sdk sdk;

    // Внутренний кэш купюр: Номинал -> Количество
    private final Map<Integer, Integer> cache = new LinkedHashMap<>();

    public ATM(Sdk sdk) {
        this.sdk = sdk;
        initCache();
    }

    /**
     * Инициализация кэша при старте банкомата.
     * Займет около 50 секунд (5 номиналов * 10 сек), но выполняется один раз.
     */
    private void initCache() {
        for (int denom : DENOMINATIONS) {
            // Запрашиваем железо и сохраняем в память
            cache.put(denom, sdk.countBanknotes(denom));
        }
    }

    /**
     * Запрос на выдачу наличных.
     * Метод синхронизирован, чтобы избежать race condition при параллельных запросах.
     * * @param amount запрашиваемая сумма
     *
     * @return true, если выдача успешна, иначе false
     */
    public synchronized boolean withdraw(int amount) {
        // Базовые проверки: сумма должна быть больше 0 и кратна минимальной купюре (50)
        if (amount <= 0 || amount % 50 != 0) {
            return false;
        }

        // Храним план выдачи: Номинал -> Количество
        Map<Integer, Integer> toDispense = new LinkedHashMap<>();
        int remaining = amount;

        // 1. ФАЗА ПЛАНИРОВАНИЯ (работаем только с памятью)
        for (int denom : DENOMINATIONS) {
            if (remaining == 0) break;

            int available = cache.getOrDefault(denom, 0);
            if (available > 0) {
                // Сколько купюр этого номинала нам нужно vs сколько есть в наличии
                int needed = remaining / denom;
                int taking = Math.min(needed, available);

                if (taking > 0) {
                    toDispense.put(denom, taking);
                    remaining -= taking * denom;
                }
            }
        }

        // Если после прохода по всем номиналам остаток не равен 0,
        // значит, собрать нужную сумму из имеющихся купюр невозможно.
        if (remaining > 0) {
            return false;
        }

        // 2. ФАЗА ИСПОЛНЕНИЯ (обновляем память и дергаем железо)
        for (Map.Entry<Integer, Integer> entry : toDispense.entrySet()) {
            int denom = entry.getKey();
            int count = entry.getValue();

            // Списываем купюры из внутреннего кэша
            cache.put(denom, cache.get(denom) - count);

            // Отправляем команду в SDK
            sdk.moveBanknoteToDispenser(denom, count);
        }

        // Открываем лоток
        sdk.openDispenser();
        return true;
    }

    /**
     * Интерфейс SDK может быть изменён/расширен по договорённости сторон, если это необходимо.
     */
    interface Sdk {
        /**
         * Посчитать количество купюр определенного номинала в банкомате.
         * Эта операция занимает около 10 секунд, и шумная, её стоит вызывать как можно реже.
         *
         * @param banknote номинал купюры
         * @return количество купюр в банкомате
         */
        int countBanknotes(int banknote);

        /**
         * Переместить некоторое количество купюр одного номинала в лоток выдачи.
         *
         * @param banknote номинал купюры
         * @param count    количество купюр
         */
        void moveBanknoteToDispenser(int banknote, int count);

        /**
         * Открыть лоток выдачи.
         */
        void openDispenser();
    }
}