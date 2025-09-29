package model;

import java.util.Map;

public class Order {
    private final long orderId;
    private final Map<Product, Integer> items; // Продукт и его количество в заказе
    private final double totalPrice;

    public Order(long orderId, Map<Product, Integer> items, double totalPrice) {
        this.orderId = orderId;
        this.items = items;
        this.totalPrice = totalPrice;
    }

    @Override
    public String toString() {
        return "Order{" + "orderId=" + orderId + ", items=" + items.size() + ", totalPrice=" + totalPrice + '}';
    }

    public long getOrderId() {
        return orderId;
    }

    public Map<Product, Integer> getItems() {
        return items;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}