package com.smartbite.main;

import com.smartbite.enums.FoodCategory;
import com.smartbite.enums.OrderStatus;
import com.smartbite.exceptions.CanteenException;
import com.smartbite.models.*;
import com.smartbite.payment.*;
import com.smartbite.utils.*;

import java.util.Scanner;

public class MainApp {
    private static Repository<User> userRepo = new Repository<>();
    private static Repository<FoodItem> menuRepo = new Repository<>();
    private static Repository<Order> orderRepo = new Repository<>();

    private static TimeSlot[] timeSlots = new TimeSlot[3];
    private static Scanner sc = new Scanner(System.in);
    private static int nextFoodId = 105;

    public static void main(String[] args) {
        seedInitialData();

        while (true) {
            System.out.println("\n==========================================");
            System.out.println("   SMARTBITE - COLLEGE CANTEEN SYSTEM     ");
            System.out.println("==========================================");
            System.out.println("1. Student Login");
            System.out.println("2. Register New Student");
            System.out.println("3. Canteen Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1 -> handleLogin(false);
                case 2 -> registerStudent();
                case 3 -> handleLogin(true);
                case 4 -> {
                    System.out.println("Exiting SmartBite. Thank you!");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void seedInitialData() {
        userRepo.add(new Student("1RV25CS001", "Rahul", "pass123", "CSE"));
        userRepo.add(new Student("1RV25IS014", "Ananya", "pass123", "ISE"));
        userRepo.add(new Admin("ADMIN01", "Ramesh", "admin123", "Canteen Manager"));

        menuRepo.add(new FoodItem(101, "Masala Dosa", FoodCategory.BREAKFAST, 45.0, true));
        menuRepo.add(new FoodItem(102, "Idli Vada (2 Pc)", FoodCategory.BREAKFAST, 35.0, true));
        menuRepo.add(new FoodItem(103, "Veg Fried Rice", FoodCategory.LUNCH, 70.0, true));
        menuRepo.add(new FoodItem(104, "Filter Coffee", FoodCategory.SNACKS, 20.0, true));

        timeSlots[0] = new TimeSlot(1, "10:45 AM (Short Break)", 5);
        timeSlots[1] = new TimeSlot(2, "01:00 PM (Lunch Break)", 8);
        timeSlots[2] = new TimeSlot(3, "04:15 PM (Evening Break)", 5);
    }

    private static void registerStudent() {
        System.out.print("Enter USN: ");
        String usn = sc.nextLine().trim().toUpperCase();
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Branch: ");
        String branch = sc.nextLine().trim().toUpperCase();
        System.out.print("Create Password: ");
        String pass = sc.nextLine().trim();

        userRepo.add(new Student(usn, name, pass, branch));
        System.out.println("Registration successful! You can now log in.");
    }

    private static void handleLogin(boolean isAdminLogin) {
        System.out.print(isAdminLogin ? "Enter Admin ID: " : "Enter Student USN: ");
        String id = sc.nextLine().trim().toUpperCase();
        System.out.print("Enter Password: ");
        String pass = sc.nextLine().trim();

        for (User u : userRepo.getAll()) {
            if (u.getUserId().equalsIgnoreCase(id) && u.authenticate(pass)) {
                if (isAdminLogin && u instanceof Admin admin) {
                    adminMenu(admin);
                    return;
                } else if (!isAdminLogin && u instanceof Student student) {
                    studentMenu(student);
                    return;
                }
            }
        }
        System.out.println("Authentication failed! Check credentials.");
    }

    private static void studentMenu(Student student) {
        Cart cart = new Cart();
        student.displayDashboardHeader();

        while (true) {
            System.out.println("\n--- STUDENT MENU ---");
            System.out.println("1. View Full Menu");
            System.out.println("2. Filter Menu by Category");
            System.out.println("3. Add Item to Cart");
            System.out.println("4. View Cart & Checkout");
            System.out.println("5. Track My Orders");
            System.out.println("6. Cancel an Order");
            System.out.println("7. Logout");
            System.out.print("Choice: ");

            int ch = readInt();
            try {
                switch (ch) {
                    case 1 -> displayMenu(null);
                    case 2 -> {
                        System.out.print("Enter Category (BREAKFAST, LUNCH, SNACKS, DINNER): ");
                        String catStr = sc.nextLine().trim().toUpperCase();
                        FoodCategory cat = FoodCategory.valueOf(catStr);
                        displayMenu(cat);
                    }
                    case 3 -> {
                        displayMenu(null);
                        System.out.print("Enter Food Item ID: ");
                        int itemId = readInt();
                        FoodItem selected = findFoodById(itemId);
                        if (selected == null) {
                            throw new CanteenException("Food Item ID not found.");
                        }
                        System.out.print("Enter Quantity: ");
                        int qty = readInt();
                        cart.addItem(selected, qty);
                        System.out.println("Added to cart!");
                    }
                    case 4 -> checkoutFlow(student, cart);
                    case 5 -> viewStudentOrders(student);
                    case 6 -> cancelStudentOrder(student);
                    case 7 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: Invalid category name entered.");
            } catch (CanteenException e) {
                System.out.println("Canteen Notice: " + e.getMessage());
            }
        }
    }

    private static void displayMenu(FoodCategory filter) {
        System.out.println("\n--- CANTEEN MENU ---");
        for (FoodItem item : menuRepo.getAll()) {
            if (filter == null || item.getCategory() == filter) {
                System.out.println(item);
            }
        }
    }

    private static void checkoutFlow(Student student, Cart cart) throws CanteenException {
        if (cart.isEmpty()) {
            throw new CanteenException("Your cart is empty. Add items before checkout.");
        }
        cart.viewCart();

        for (FoodItem item : cart.getItems().keySet()) {
            if (!item.isAvailable()) {
                throw new CanteenException(item.getName() + " just went out of stock! Please clear/update cart.");
            }
        }

        System.out.println("\nSelect Collection Time Slot:");
        for (TimeSlot slot : timeSlots) {
            System.out.println(slot);
        }
        System.out.print("Enter Slot ID: ");
        int slotId = readInt();
        TimeSlot chosenSlot = null;
        for (TimeSlot slot : timeSlots) {
            if (slot.getSlotId() == slotId) chosenSlot = slot;
        }
        if (chosenSlot == null) throw new CanteenException("Invalid Slot ID.");

        chosenSlot.reserveSlot();

        System.out.println("\nSelect Payment Method: 1. Online (UPI)  2. Cash on Collection");
        int payChoice = readInt();
        Payment paymentMethod;

        if (payChoice == 1) {
            System.out.print("Enter UPI ID (e.g., rahul@upi): ");
            String upi = sc.nextLine().trim();
            paymentMethod = new OnlinePayment(upi);
        } else {
            paymentMethod = new CashPayment();
        }

        double amount = cart.calculateTotal();
        boolean isPaid;
        try {
            isPaid = paymentMethod.processPayment(amount);
        } catch (CanteenException e) {
            chosenSlot.releaseSlot();
            throw e;
        }

        Order newOrder = new Order(student, cart, chosenSlot, paymentMethod.getPaymentMode(), isPaid);
        orderRepo.add(newOrder);
        paymentMethod.printReceipt(newOrder.getOrderId(), amount, isPaid);
        cart.clear();

        OrderProcessorThread kitchenThread = new OrderProcessorThread(newOrder);
        kitchenThread.start();
        System.out.println("Order placed! Kitchen auto-acceptance thread running (" + kitchenThread.getState() + ").");
    }

    private static void viewStudentOrders(Student student) {
        System.out.println("\n--- YOUR ORDERS ---");
        boolean found = false;
        for (Order o : orderRepo.getAll()) {
            if (o.getStudent().getUsn().equals(student.getUsn())) {
                System.out.println(o);
                found = true;
            }
        }
        if (!found) System.out.println("No orders placed yet.");
    }

    private static void cancelStudentOrder(Student student) throws CanteenException {
        viewStudentOrders(student);
        System.out.print("Enter Order ID to cancel (e.g., SB-2026-1001): ");
        String oid = sc.nextLine().trim().toUpperCase();

        for (Order o : orderRepo.getAll()) {
            if (o.getOrderId().equals(oid) && o.getStudent().getUsn().equals(student.getUsn())) {
                if (o.getStatus() == OrderStatus.PREPARING || o.getStatus() == OrderStatus.READY || o.getStatus() == OrderStatus.COLLECTED) {
                    throw new CanteenException("Cannot cancel! Order is already " + o.getStatus());
                }
                if (o.getStatus() == OrderStatus.CANCELLED) {
                    throw new CanteenException("Order is already cancelled.");
                }
                o.setStatus(OrderStatus.CANCELLED);
                o.getSlot().releaseSlot();
                System.out.println("Order " + oid + " cancelled successfully. Slot freed.");
                return;
            }
        }
        throw new CanteenException("Order ID not found under your account.");
    }

    private static void adminMenu(Admin admin) {
        admin.displayDashboardHeader();

        while (true) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. View All Orders");
            System.out.println("2. Update Order Status");
            System.out.println("3. Mark Cash Payment as Received");
            System.out.println("4. Add New Menu Item");
            System.out.println("5. Toggle Item Availability (Available / Sold Out)");
            System.out.println("6. View Daily Sales Summary");
            System.out.println("7. Logout");
            System.out.print("Choice: ");

            int ch = readInt();
            try {
                switch (ch) {
                    case 1 -> {
                        System.out.println("\n--- ALL CANTEEN ORDERS ---");
                        if (orderRepo.count() == 0) System.out.println("No orders yet.");
                        for (Order o : orderRepo.getAll()) System.out.println(o);
                    }
                    case 2 -> {
                        System.out.print("Enter Order ID: ");
                        String oid = sc.nextLine().trim().toUpperCase();
                        Order order = findOrderById(oid);
                        if (order == null) throw new CanteenException("Order not found.");

                        System.out.println("Available Statuses: PLACED, ACCEPTED, PREPARING, READY, COLLECTED, CANCELLED");
                        System.out.print("Enter New Status: ");
                        OrderStatus newStatus = OrderStatus.valueOf(sc.nextLine().trim().toUpperCase());
                        order.setStatus(newStatus);
                        System.out.println("Order " + oid + " updated to " + newStatus);
                    }
                    case 3 -> {
                        System.out.print("Enter Order ID for Cash Collection: ");
                        String oid = sc.nextLine().trim().toUpperCase();
                        Order order = findOrderById(oid);
                        if (order == null) throw new CanteenException("Order not found.");
                        order.setPaid(true);
                        System.out.println("Payment marked as PAID for " + oid);
                    }
                    case 4 -> {
                        System.out.print("Item Name: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Category (BREAKFAST, LUNCH, SNACKS, DINNER): ");
                        FoodCategory cat = FoodCategory.valueOf(sc.nextLine().trim().toUpperCase());
                        System.out.print("Price (Rs.): ");
                        double price = Double.parseDouble(sc.nextLine().trim());
                        menuRepo.add(new FoodItem(nextFoodId++, name, cat, price, true));
                        System.out.println("Food item added to menu!");
                    }
                    case 5 -> {
                        displayMenu(null);
                        System.out.print("Enter Item ID to toggle availability: ");
                        int id = readInt();
                        FoodItem item = findFoodById(id);
                        if (item == null) throw new CanteenException("Item not found.");
                        item.setAvailable(!item.isAvailable());
                        System.out.println(item.getName() + " is now " + (item.isAvailable() ? "AVAILABLE" : "SOLD OUT"));
                    }
                    case 6 -> printDailySalesReport();
                    case 7 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Input Error: Invalid enum/number format.");
            } catch (CanteenException e) {
                System.out.println("Admin Alert: " + e.getMessage());
            }
        }
    }

    private static void printDailySalesReport() {
        int totalOrders = 0;
        int cancelledOrders = 0;
        double totalRevenue = 0.0;
        double pendingCash = 0.0;

        for (Order o : orderRepo.getAll()) {
            if (o.getStatus() == OrderStatus.CANCELLED) {
                cancelledOrders++;
            } else {
                totalOrders++;
                if (o.isPaid()) totalRevenue += o.getTotalAmount();
                else pendingCash += o.getTotalAmount();
            }
        }

        System.out.println("\n--- DAILY SALES SUMMARY ---");
        System.out.println("Active/Completed Orders : " + totalOrders);
        System.out.println("Cancelled Orders        : " + cancelledOrders);
        System.out.printf("Collected Revenue       : Rs. %.2f%n", totalRevenue);
        System.out.printf("Pending Cash Collection : Rs. %.2f%n", pendingCash);
        System.out.println("---------------------------");
    }

    private static FoodItem findFoodById(int id) {
        for (FoodItem f : menuRepo.getAll()) {
            if (f.getItemId() == id) return f;
        }
        return null;
    }

    private static Order findOrderById(String oid) {
        for (Order o : orderRepo.getAll()) {
            if (o.getOrderId().equalsIgnoreCase(oid)) return o;
        }
        return null;
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}