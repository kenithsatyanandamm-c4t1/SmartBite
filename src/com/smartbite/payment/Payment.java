package com.smartbite.payment;

import com.smartbite.exceptions.CanteenException;

public interface Payment {
    boolean processPayment(double amount) throws CanteenException;
    String getPaymentMode();

    default void printReceipt(String orderId, double amount, boolean isPaid) {
        System.out.println("\n--- PAYMENT RECEIPT ---");
        System.out.println("Order ID : " + orderId);
        System.out.println("Mode     : " + getPaymentMode());
        System.out.printf("Amount   : Rs. %.2f%n", amount);
        System.out.println("Status   : " + (isPaid ? "PAID" : "PENDING (Pay at Counter)"));
        System.out.println("-----------------------");
    }

    static boolean isValidAmount(double amount) {
        return amount > 0.0;
    }
}