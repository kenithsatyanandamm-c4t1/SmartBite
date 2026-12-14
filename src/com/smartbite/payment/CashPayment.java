package com.smartbite.payment;

import com.smartbite.exceptions.CanteenException;

public class CashPayment implements Payment {
    @Override
    public boolean processPayment(double amount) throws CanteenException {
        if (!Payment.isValidAmount(amount)) {
            throw new CanteenException("Invalid payment amount.");
        }
        return false;
    }

    @Override
    public String getPaymentMode() {
        return "CASH ON COLLECTION";
    }
}