package by.beschastnov.yandex;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
/**
 * Постамат - автоматическая станция приёма/выдачи посылок.
 * В маркете формируются заказы, и хочется добавить возможность получения через постамат.
 * Запускаем MVP: небольшая аудитория пользователей, несколько постаматов в Москве.
 * При заказе пользователь сможет выбрать, что хочет получить заказ в постамате.
 * <p>
 * В рамках задачи нужно реализовать код для MVP решения:
 * - курьер привозит заказ и пробует положить его в ячейку, указывая номер заказа. Постамат сам выбирает ячейку и возвращает в ответ. Она откроется вызывающим этот метод кодом.
 * - после того, как заказ положили в ячейку, пользователю отправляется СМС c кодом получения. Заказ будет ждать вечно
 * - в случае любых ошибок - курьер забирает заказ назад и попробует положить заказ в ячейку на следующий день (для MVP это ок)
 * - пользователь может получить заказ по коду выдачи из СМС. При вводе кода выдачи постамат должен вывести на экран текст "ваш заказ ХХХ в ячейке YYY", ячейка откроется сама.
 * <p>
 * Ограничения:
 * - все ячейки одного размера, но их может быть разное количество, зависит от конкретного постамата
 * - один заказ - одна коробка, она влезает в ячейку
 * - ячейки каждого постамата пронумерованы
 * - каждый постамат сам хранит своё состояние
 * <p>
 * Для отправки сообщения пользователю надо использовать клиент UserNotificationApi.
 */

/**
 * Синхронный клиент, вызывающий postalbox.notify.market.yandex.net
 * Реализацию интерфейса описывать не нужно.
 */
interface UserNotificationApi {
    // Передаем ID заказа (чтобы сервис понял, какому юзеру слать) и сам сгенерированный код
    void sendCode(String orderId, String receiveCode);
}

class PostalBox {
    private final UserNotificationApi notificationApi;

    // Состояние конкретного постамата (без static!)
    // Массив ячеек. Если null - свободна, иначе хранит orderId
    private final String[] cells;

    // Мапа для быстрого поиска заказа при получении: код_из_смс -> индекс_ячейки
    private final Map<String, Integer> receiveCodeToCellIndex = new HashMap<>();

    // Инициализируем постамат: передаем его вместимость и клиента для СМС
    public PostalBox(int capacity, UserNotificationApi notificationApi) {
        this.cells = new String[capacity];
        this.notificationApi = notificationApi;
    }

    /**
     * Курьер кладет заказ.
     */
    public Integer placeOrder(String orderId) {
        int emptyIndex = -1;

        // 1. Ищем свободную ячейку
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] == null) {
                emptyIndex = i;
                break;
            }
        }

        // Если мест нет, кидаем ошибку (курьер забирает заказ)
        if (emptyIndex == -1) {
            throw new RuntimeException("В постамате нет свободных ячеек");
        }

        // 2. Генерируем код получения (например, 6 случайных символов)
        String receiveCode = generateCode();

        // 3. Вызываем внешнее API
        try {
            notificationApi.sendCode(orderId, receiveCode);
        } catch (Exception e) {
            // Если СМС не ушло, кидаем ошибку.
            // Состояние массива cells мы еще не меняли, поэтому откат не нужен!
            throw new RuntimeException("Ошибка отправки СМС. Курьер забирает заказ", e);
        }

        // 4. Если СМС успешно отправлено, фиксируем состояние в памяти постамата
        cells[emptyIndex] = orderId;
        receiveCodeToCellIndex.put(receiveCode, emptyIndex);

        return emptyIndex;
    }

    /**
     * Пользователь забирает заказ.
     */
    public Integer getOrder(String receiveCode) {
        // 1. Ищем ячейку по коду
        Integer cellIndex = receiveCodeToCellIndex.get(receiveCode);

        if (cellIndex == null) {
            throw new IllegalArgumentException("Неверный код получения");
        }

        String orderId = cells[cellIndex];

        // 2. Выводим сообщение на экран (по условию)
        System.out.println("Ваш заказ " + orderId + " в ячейке " + cellIndex);

        // 3. Освобождаем ячейку
        cells[cellIndex] = null;
        receiveCodeToCellIndex.remove(receiveCode);

        // 4. Возвращаем номер ячейки, чтобы вызывающий код (железо) открыл дверцу
        return cellIndex;
    }

    private String generateCode() {
        // Простая генерация случайного кода для MVP
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}