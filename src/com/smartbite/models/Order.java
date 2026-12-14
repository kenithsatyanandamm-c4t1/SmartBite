package com.smartbite.models;

import com.smartbite.enums.OrderStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Order {
    private static int orderSequence = 1001;

    private final String orderId;
    private Student student;
    private List<OrderItem> orderedItems;
    private TimeSlot slot;
    private double totalAmount;
    private String paymentMode;
    private boolean isPaid;
    private OrderStatus status;

    public static class OrderItem {
        private String itemName;
        private int quantity;
        private double priceAtOrderTime;

        public OrderItem(String itemName, int quantity, double priceAtOrderTime) {
            this.itemName = itemName;
            this.quantity = quantity;
            this.priceAtOrderTime = priceAtOrderTime;
        }

        @Override
        public String toString() {
            return quantity + "x " + itemName + " (@ Rs." + priceAtOrderTime + ")";
        }
    }

    public Order(Student student, Cart cart, TimeSlot slot, String paymentMode, boolean isPaid) {
        this.orderId = "SB-2026-" + (orderSequence++);
        this.student = student;
        this.slot = slot;
        this.totalAmount = cart.calculateTotal();
        this.paymentMode = paymentMode;
        this.isPaid = isPaid;
        this.status = OrderStatus.PLACED;
        this.orderedItems = new ArrayList<>();

        for (Map.Entry<FoodItem, Integer> entry : cart.getItems().entrySet()) {
            FoodItem f = entry.getKey();
            this.orderedItems.add(new OrderItem(f.getName(), entry.getValue(), f.getPrice()));
        }
    }

   public String getOrderId() { return orderId; }
public Student getStudent() { return student; }
public TimeSlot getSlot() { return slot; }
public double getTotalAmount() { return totalAmount; }
public String getPaymentMode() { return paymentMode; }
public boolean isPaid() { return isPaid; }
public OrderStatus getStatus() { return status; }
public String getItemsSummary() { return orderedItems.toString(); }

public void setPaid(boolean paid) { this.isPaid = paid; }
public void setStatus(OrderStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Order [%s] | Student: %s (%s) | Slot: %s | Items: %s | Total: Rs.%.2f | Pay: %s (%s) | Status: %s",
                orderId, student.getName(), student.getUsn(), slot.getTimeLabel(),
                orderedItems, totalAmount, paymentMode, (isPaid ? "PAID" : "PENDING"), status);
    }
}