package com.smartbite.models;

import com.smartbite.enums.FoodCategory;

public class FoodItem {
    private int itemId;
    private String name;
    private FoodCategory category;
    private double price;
    private boolean available;

    public FoodItem(int itemId, String name, FoodCategory category, double price, boolean available) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public FoodCategory getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public void setPrice(double price) { this.price = price; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        String status = available ? "Available" : "SOLD OUT";
        return String.format("[%d] %-20s | %-9s | Rs. %-6.2f | %s",
                itemId, name, category, price, status);
    }
}