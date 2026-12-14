package com.smartbite.payment;

import com.smartbite.exceptions.CanteenException;

public class OnlinePayment implements Payment {
    private String upiId;

    public OnlinePayment(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public boolean processPayment(double amount) throws CanteenException {
        if (!Payment.isValidAmount(amount)) {
            throw new CanteenException("Invalid payment amount.");
        }
        if (upiId == null || !upiId.contains("@")) {
            throw new CanteenException("Invalid UPI ID format. Payment failed.");
        }
        System.out.println("Connecting to UPI gateway for " + upiId + "...");
        return true;
    }

    @Override
    public String getPaymentMode() {
        return "ONLINE (UPI: " + upiId + ")";
    }
}