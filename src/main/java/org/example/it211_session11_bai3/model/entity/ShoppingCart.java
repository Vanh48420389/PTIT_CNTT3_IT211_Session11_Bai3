package org.example.it211_session11_bai3.model.entity;

import java.util.List;

public class ShoppingCart {
    private String userId;
    private List<CartItem> items;
    private double totalAmount;

    public ShoppingCart(String userId, List<CartItem> items) {
        this.userId = userId;
        this.items = items;
        this.totalAmount = 0.0;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public void calculateTotal() {
        this.totalAmount = items.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }
}