package service;

import model.Product;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class InventoryService {
    private final Map<String, Product> products = new HashMap<>();

    public boolean addProduct(Product product) {
        if (products.containsKey(product.getId())) {
            System.out.println("Ошибка: Продукт с ID " + product.getId() + " уже существует.");
            return false;
        }
        products.put(product.getId(), product);
        return true;
    }

    public boolean updateStock(String productId, int quantityChange) {
        Product product = products.get(productId);
        if (product == null) {
            System.out.println("Ошибка: Продукт с ID " + productId + " не найден.");
            return false;
        }
        int newStock = product.getStockQuantity() + quantityChange;
        if (newStock < 0) {
            System.out.println("Ошибка: Недостаточно товара на складе для ID " + productId);
            return false;
        }
        product.setStockQuantity(newStock);
        return true;
    }

    public Optional<Product> findProductById(String productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public Product removeProduct(String productId) {
        return products.remove(productId);
    }

    public Map<String, Product> getAllProducts() {
        return Map.copyOf(products);
    }

    public List<Product> getProductsAbovePrice(double minPrice) {
        return products.values().stream()
                .filter(p -> p.getPrice() > minPrice)
                .collect(Collectors.toList());
    }

    public void clearInventory() {
        products.clear();
    }
}