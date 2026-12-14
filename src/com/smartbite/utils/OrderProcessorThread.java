package com.smartbite.utils;

import com.smartbite.enums.OrderStatus;
import com.smartbite.models.Order;

public class OrderProcessorThread extends Thread {
    private Order order;

    public OrderProcessorThread(Order order) {
        super("KitchenThread-" + order.getOrderId());
        this.order = order;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(1500);
            if (order.getStatus() == OrderStatus.PLACED) {
                order.setStatus(OrderStatus.ACCEPTED);
            }
        } catch (InterruptedException e) {
            System.out.println("Kitchen thread interrupted for " + order.getOrderId());
        }
    }
}