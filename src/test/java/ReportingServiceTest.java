import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.InventoryService;
import service.ReportingService;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ReportingServiceTest {
    private InventoryService inventory;
    private ReportingService reporting;

    @BeforeEach
    void setUp() {
        inventory = new InventoryService();
        reporting = new ReportingService(inventory);

        inventory.addProduct(new Product("p1", "Телефон", 10000, 0));
        inventory.addProduct(new Product("p2", "Ноутбук", 50000, 2));
        inventory.addProduct(new Product("p3", "Наушники", 2000, 1));
    }

    @Test
    @DisplayName("Отчеты на пустом инвентаре должны возвращать нулевые/пустые значения")
    void testReportsOnEmptyInventory() {
        InventoryService emptyInventory = new InventoryService();
        ReportingService emptyReporting = new ReportingService(emptyInventory);

        assertAll(
                () -> assertTrue(emptyReporting.getLowStockProductsReport(5).isEmpty()),
                () -> assertEquals(0.0, emptyReporting.getInventoryTotalValue()),
                () -> assertEquals(0, emptyReporting.getTotalStockCount()),
                () -> assertTrue(emptyReporting.getMostExpensiveProductsReport(5).isEmpty()),
                () -> assertEquals(0.0, emptyReporting.getAverageProductPrice()),
                () -> assertTrue(emptyReporting.getOutOfStockProducts().isEmpty())
        );
    }

    @Test
    @DisplayName("Отчет о товарах с низким остатком")
    void testGetLowStockProductsReport() {
        List<Product> lowStock = reporting.getLowStockProductsReport(1);
        assertEquals(2, lowStock.size());
        List<String> ids = lowStock.stream().map(Product::getId).collect(Collectors.toList());
        assertTrue(ids.containsAll(List.of("p1", "p3")));
    }

    @Test
    @DisplayName("Отчет о товарах с низким остатком (включая границу)")
    void testGetLowStockProductsReportBoundary() {
        List<Product> lowStock = reporting.getLowStockProductsReport(2);
        assertEquals(3, lowStock.size()); // Должны быть включены p1(0), p3(1), p2(2)
    }

    @Test
    @DisplayName("Отчет об общей стоимости инвентаря")
    void testGetInventoryTotalValue() {
        double total = reporting.getInventoryTotalValue();
        // (0*10000) + (2*50000) + (1*2000) = 102000
        assertEquals(102000, total);
    }

    @Test
    @DisplayName("Отчет об общем количестве товаров на складе")
    void testGetTotalStockCount() {
        int totalCount = reporting.getTotalStockCount();
        assertEquals(3, totalCount);
    }

    @Test
    @DisplayName("Отчет о самых дорогих товарах")
    void testGetMostExpensiveProductsReport() {
        List<Product> expensive = reporting.getMostExpensiveProductsReport(2);
        assertEquals(2, expensive.size());
        assertEquals("Ноутбук", expensive.get(0).getName());
        assertEquals("Телефон", expensive.get(1).getName());
    }

    @Test
    @DisplayName("Отчет о самых дорогих товарах, когда запрашиваемое количество больше имеющегося")
    void testGetMostExpensiveProductsReportCountMoreThanProducts() {
        List<Product> expensive = reporting.getMostExpensiveProductsReport(10);
        assertEquals(3, expensive.size());
        assertEquals("Ноутбук", expensive.get(0).getName());
    }

    @Test
    @DisplayName("Отчет о самых дорогих товарах с count=0")
    void testGetMostExpensiveProductsReportCountIsZero() {
        List<Product> expensive = reporting.getMostExpensiveProductsReport(0);
        assertTrue(expensive.isEmpty());
    }

    @Test
    @DisplayName("Отчет о товарах, которых нет в наличии")
    void testGetOutOfStockProducts() {
        List<Product> outOfStock = reporting.getOutOfStockProducts();
        assertEquals(1, outOfStock.size());
        assertEquals("Телефон", outOfStock.get(0).getName());
    }

    @Test
    @DisplayName("Отчет о товарах, которых нет в наличии (когда все товары есть)")
    void testGetOutOfStockProductsNoneFound() {
        inventory.updateStock("p1", 10);
        List<Product> outOfStock = reporting.getOutOfStockProducts();
        assertTrue(outOfStock.isEmpty());
    }

    @Test
    @DisplayName("Расчет средней цены продукта")
    void testGetAverageProductPrice() {
        double avg = reporting.getAverageProductPrice();
        // (10000 + 50000 + 2000) / 3 = 62000 / 3
        assertEquals(20666.66, avg, 0.01);
    }
}