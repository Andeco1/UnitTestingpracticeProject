package service;

import model.Order;
import model.Product;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class OrderService {
    private final InventoryService inventoryService;
    private final AtomicLong orderIdGenerator = new AtomicLong(0);

    public OrderService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public Order createOrder(Map<String, Integer> itemsToOrder) {
        Map<Product, Integer> processedItems = new HashMap<>();
        double totalOrderPrice = 0.0;

        for (Map.Entry<String, Integer> entry : itemsToOrder.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = inventoryService.findProductById(productId)
                    .orElseThrow(() -> new IllegalStateException("Продукт с ID " + productId + " не найден!"));

            if (product.getStockQuantity() < quantity) {
                throw new IllegalStateException("Недостаточно товара '" + product.getName() + "' на складе.");
            }

            processedItems.put(product, quantity);
            totalOrderPrice += product.getPrice() * quantity;
        }

        processedItems.forEach((product, quantity) -> inventoryService.updateStock(product.getId(), -quantity));

        long newOrderId = orderIdGenerator.incrementAndGet();
        return new Order(newOrderId, processedItems, totalOrderPrice);
    }

    public boolean canFulfillOrder(Map<String, Integer> itemsToOrder) {
        return itemsToOrder.entrySet().stream().allMatch(entry -> {
            return inventoryService.findProductById(entry.getKey())
                    .map(p -> p.getStockQuantity() >= entry.getValue())
                    .orElse(false);
        });
    }


    public double calculateCartPrice(Map<String, Integer> itemsToOrder) {
        return itemsToOrder.entrySet().stream()
                .mapToDouble(entry -> inventoryService.findProductById(entry.getKey())
                        .map(product -> product.getPrice() * product.getStockQuantity())
                        .orElse(0.0))
                .sum();
    }

    public int calculateTotalItems(Map<String, Integer> itemsToOrder) {
        return itemsToOrder.values().stream().mapToInt(Integer::intValue).sum();
    }

}