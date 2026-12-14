package com.smartbite.models;

import com.smartbite.exceptions.CanteenException;

public class TimeSlot {
    private int slotId;
    private String timeLabel;
    private int maxCapacity;
    private int currentOrders;

    public TimeSlot(int slotId, String timeLabel, int maxCapacity) {
        this.slotId = slotId;
        this.timeLabel = timeLabel;
        this.maxCapacity = maxCapacity;
        this.currentOrders = 0;
    }

    public int getSlotId() { return slotId; }
    public String getTimeLabel() { return timeLabel; }
    public boolean hasCapacity() { return currentOrders < maxCapacity; }

    public void reserveSlot() throws CanteenException {
        if (!hasCapacity()) {
            throw new CanteenException("Slot " + timeLabel + " is full! Choose another slot.");
        }
        currentOrders++;
    }

    public void releaseSlot() {
        if (currentOrders > 0) currentOrders--;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (Booked: %d/%d)", slotId, timeLabel, currentOrders, maxCapacity);
    }
}