import model.Order;
import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.InventoryService;
import service.OrderService;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    private InventoryService inventory;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        inventory = new InventoryService();
        orderService = new OrderService(inventory);

        inventory.addProduct(new Product("p1", "Телефон", 10000, 10));
        inventory.addProduct(new Product("p2", "Ноутбук", 50000, 5));
    }

    @Test
    @DisplayName("Успешное создание заказа и обновление остатков")
    void testCreateOrderSuccess() {
        Map<String, Integer> items = Map.of("p1", 2, "p2", 1);
        Order order = orderService.createOrder(items);

        assertAll(
                () -> assertNotNull(order),
                () -> assertEquals(2, order.getItems().size()),
                () -> assertEquals(70000.0, order.getTotalPrice()),
                () -> assertEquals(8, inventory.findProductById("p1").get().getStockQuantity()),
                () -> assertEquals(4, inventory.findProductById("p2").get().getStockQuantity())
        );
    }

    @Test
    @DisplayName("Создание заказа с точным количеством товара на складе")
    void testCreateOrderWithExactStock() {
        Map<String, Integer> items = Map.of("p2", 5);
        Order order = orderService.createOrder(items);
        assertNotNull(order);
        assertEquals(0, inventory.findProductById("p2").get().getStockQuantity());
    }

    @Test
    @DisplayName("Ошибка при создании заказа, если продукт не найден")
    void testCreateOrderProductNotFound() {
        Map<String, Integer> items = Map.of("pX", 1);
        var exception = assertThrows(IllegalStateException.class, () -> orderService.createOrder(items));
        assertEquals("Продукт с ID pX не найден!", exception.getMessage());
    }

    @Test
    @DisplayName("Ошибка при создании заказа, если товара недостаточно")
    void testCreateOrderInsufficientStock() {
        Map<String, Integer> items = Map.of("p2", 10);
        var exception = assertThrows(IllegalStateException.class, () -> orderService.createOrder(items));
        assertTrue(exception.getMessage().contains("Недостаточно товара 'Ноутбук'"));
    }

    @Test
    @DisplayName("Создание заказа с пустым списком продуктов")
    void testCreateOrderWithEmptyMap() {
        Order order = orderService.createOrder(Collections.emptyMap());
        assertNotNull(order);
        assertTrue(order.getItems().isEmpty());
        assertEquals(0.0, order.getTotalPrice());
    }

    @Test
    @DisplayName("Проверка возможности выполнения заказа (успех)")
    void testCanFulfillOrderTrue() {
        assertTrue(orderService.canFulfillOrder(Map.of("p1", 3, "p2", 2)));
    }

    @Test
    @DisplayName("Проверка возможности выполнения заказа при точном совпадении остатков")
    void testCanFulfillOrderTrueWithExactStock() {
        assertTrue(orderService.canFulfillOrder(Map.of("p1", 10, "p2", 5)));
    }

    @Test
    @DisplayName("Проверка возможности выполнения заказа (неудача)")
    void testCanFulfillOrderFalse() {
        assertFalse(orderService.canFulfillOrder(Map.of("p1", 100)));
    }

    @Test
    @DisplayName("Проверка возможности выполнения заказа, если продукт не найден")
    void testCanFulfillOrderProductNotFound() {
        assertFalse(orderService.canFulfillOrder(Map.of("pX", 1)));
    }

    @Test
    @DisplayName("Корректный расчет стоимости корзины")
    void testCalculateCartPriceCorrect() {
        double price = orderService.calculateCartPrice(Map.of("p1", 2, "p2", 3));
        assertEquals(350000, price);
    }

    @Test
    @DisplayName("Расчет стоимости корзины с несуществующим продуктом должен игнорировать его")
    void testCalculateCartPriceWithNonExistentProduct() {
        double price = orderService.calculateCartPrice(Map.of("p1", 2, "pX", 1));
        assertEquals(100000, price);
    }

    @Test
    @DisplayName("Расчет стоимости пустой корзины")
    void testCalculateCartPriceForEmptyCart() {
        double price = orderService.calculateCartPrice(Collections.emptyMap());
        assertEquals(0.0, price);
    }

    @Test
    @DisplayName("Расчет общего количества товаров в заказе")
    void testCalculateTotalItems() {
        int total = orderService.calculateTotalItems(Map.of("p1", 2, "p2", 3));
        assertEquals(5, total);
    }

    @Test
    @DisplayName("Расчет общего количества для пустого заказа")
    void testCalculateTotalItemsForEmptyMap() {
        int total = orderService.calculateTotalItems(Collections.emptyMap());
        assertEquals(0, total);
    }
}