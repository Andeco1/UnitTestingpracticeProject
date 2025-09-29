import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.InventoryService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest {
    private InventoryService inventory;
    private final Product phone = new Product("p1", "Телефон", 10000, 10);
    private final Product tablet = new Product("p3", "Планшет", 15000, 20);


    @BeforeEach
    void setUp() {
        inventory = new InventoryService();
        inventory.addProduct(phone);
        inventory.addProduct(tablet);
    }

    @Test
    @DisplayName("Успешное добавление нового продукта")
    void testAddProductSuccess() {
        Product laptop = new Product("p2", "Ноутбук", 50000, 5);
        assertTrue(inventory.addProduct(laptop));
        assertEquals(Optional.of(laptop), inventory.findProductById("p2"));
    }

    @Test
    @DisplayName("Неуспешное добавление дублирующегося продукта")
    void testAddProductDuplicate() {
        Product duplicate = new Product("p1", "Телефон", 12000, 3);
        assertFalse(inventory.addProduct(duplicate));
        assertEquals(10, inventory.findProductById("p1").get().getStockQuantity());
    }

    @Test
    @DisplayName("Увеличение количества товара на складе")
    void testUpdateStockIncrease() {
        assertTrue(inventory.updateStock("p1", 5));
        assertEquals(15, inventory.findProductById("p1").get().getStockQuantity());
    }

    @Test
    @DisplayName("Уменьшение количества товара на складе")
    void testUpdateStockDecrease() {
        assertTrue(inventory.updateStock("p1", -3));
        assertEquals(7, inventory.findProductById("p1").get().getStockQuantity());
    }

    @Test
    @DisplayName("Уменьшение количества товара до нуля")
    void testUpdateStockToZero() {
        assertTrue(inventory.updateStock("p1", -10));
        assertEquals(0, inventory.findProductById("p1").get().getStockQuantity());
    }

    @Test
    @DisplayName("Неуспешное обновление, когда товара недостаточно")
    void testUpdateStockFailWhenNotEnough() {
        assertFalse(inventory.updateStock("p1", -20));
        assertEquals(10, inventory.findProductById("p1").get().getStockQuantity());
    }

    @Test
    @DisplayName("Неуспешное обновление для несуществующего продукта")
    void testUpdateStockForNonExistentProduct() {
        assertFalse(inventory.updateStock("non-existent-id", 5));
    }

    @Test
    @DisplayName("Успешное удаление продукта")
    void testRemoveProductSuccess() {
        Product removed = inventory.removeProduct("p1");
        assertNotNull(removed);
        assertEquals("p1", removed.getId());
        assertFalse(inventory.findProductById("p1").isPresent());
    }

    @Test
    @DisplayName("Удаление несуществующего продукта возвращает null")
    void testRemoveNonExistentProduct() {
        assertNull(inventory.removeProduct("non-existent-id"));
    }

    @Test
    @DisplayName("Получение всех продуктов возвращает неизменяемую карту")
    void testGetAllProductsIsUnmodifiable() {
        Map<String, Product> all = inventory.getAllProducts();
        assertEquals(2, all.size());
        assertThrows(UnsupportedOperationException.class, () -> all.put("p4", new Product("p4", "Мышь", 500, 50)));
    }

    @Test
    @DisplayName("Получение продуктов дороже указанной цены")
    void testGetProductsAbovePrice() {
        List<Product> expensive = inventory.getProductsAbovePrice(12000.0);
        assertEquals(1, expensive.size());
        assertEquals("p3", expensive.get(0).getId());
    }

    @Test
    @DisplayName("Получение продуктов дороже цены, равной цене одного из продуктов")
    void testGetProductsAbovePriceBoundary() {
        List<Product> expensive = inventory.getProductsAbovePrice(10000.0);
        assertEquals(1, expensive.size());
        assertEquals("p3", expensive.get(0).getId());
    }

    @Test
    @DisplayName("Получение пустого списка, если нет продуктов дороже указанной цены")
    void testGetProductsAbovePriceNoneFound() {
        List<Product> expensive = inventory.getProductsAbovePrice(100000.0);
        assertTrue(expensive.isEmpty());
    }

    @Test
    @DisplayName("Очистка инвентаря")
    void testClearInventory() {
        inventory.clearInventory();
        assertTrue(inventory.getAllProducts().isEmpty());
    }

    @Test
    @DisplayName("Поиск несуществующего продукта возвращает пустой Optional")
    void testFindProductByIdNotFound() {
        assertTrue(inventory.findProductById("non-existent-id").isEmpty());
    }
}