package service;

import model.Product;
import java.util.List;
import java.util.stream.Collectors;

public class ReportingService {
    private final InventoryService inventoryService;

    public ReportingService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    public List<Product> getLowStockProductsReport(int stockThreshold) {
        return inventoryService.getAllProducts().values().stream()
                .filter(p -> p.getStockQuantity() <= stockThreshold)
                .collect(Collectors.toList());
    }
    public double getInventoryTotalValue() {
        return inventoryService.getAllProducts().values().stream()
                .mapToDouble(p -> p.getPrice() * p.getStockQuantity())
                .sum();
    }

    public int getTotalStockCount() {
        return inventoryService.getAllProducts().values().stream()
                .mapToInt(Product::getStockQuantity)
                .sum();
    }

    public List<Product> getMostExpensiveProductsReport(int count) {
        return inventoryService.getAllProducts().values().stream()
                .sorted((p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()))
                .limit(count)
                .collect(Collectors.toList());
    }

    public double getAverageProductPrice() {
        return inventoryService.getAllProducts().values().stream()
                .mapToDouble(Product::getPrice)
                .average()
                .orElse(0.0);
    }

    public List<Product> getOutOfStockProducts() {
        return inventoryService.getAllProducts().values().stream()
                .filter(p -> p.getStockQuantity() == 0)
                .collect(Collectors.toList());
    }
}