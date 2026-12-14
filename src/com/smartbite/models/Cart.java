package com.smartbite.models;

import com.smartbite.exceptions.CanteenException;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {
    private Map<FoodItem, Integer> items = new LinkedHashMap<>();

    public void addItem(FoodItem item, int quantity) throws CanteenException {
        if (!item.isAvailable()) {
            throw new CanteenException(item.getName() + " is currently sold out.");
        }
        if (quantity <= 0) {
            throw new CanteenException("Quantity must be at least 1.");
        }
        int existingQty = items.getOrDefault(item, 0);
        items.put(item, existingQty + quantity);
    }

    public Map<FoodItem, Integer> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    public double calculateTotal() {
        Double total = 0.0;
        for (Map.Entry<FoodItem, Integer> entry : items.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }

    public void viewCart() {
        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        System.out.println("\n--- YOUR CART ---");
        for (Map.Entry<FoodItem, Integer> entry : items.entrySet()) {
            FoodItem f = entry.getKey();
            int qty = entry.getValue();
            System.out.printf("%-20s x %d = Rs. %.2f%n", f.getName(), qty, f.getPrice() * qty);
        }
        System.out.printf("Total Amount: Rs. %.2f%n", calculateTotal());
    }
}