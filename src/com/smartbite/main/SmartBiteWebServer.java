package com.smartbite.main;

import com.smartbite.enums.FoodCategory;
import com.smartbite.enums.OrderStatus;
import com.smartbite.exceptions.CanteenException;
import com.smartbite.models.*;
import com.smartbite.payment.*;
import com.smartbite.utils.*;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class SmartBiteWebServer {
    private static final Repository<User> userRepo = new Repository<>();
    private static final Repository<FoodItem> menuRepo = new Repository<>();
    private static final Repository<Order> orderRepo = new Repository<>();
    private static final TimeSlot[] timeSlots = new TimeSlot[4];
    private static int nextFoodId = 107;

    public static void main(String[] args) throws IOException {
        seedData();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", exchange -> {
            byte[] html = Files.readAllBytes(Path.of("web/index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html);
            }
        });

        server.createContext("/api/login", SmartBiteWebServer::handleLogin);
        server.createContext("/api/register", SmartBiteWebServer::handleRegister);
        server.createContext("/api/menu", SmartBiteWebServer::handleGetMenu);
        server.createContext("/api/slots", SmartBiteWebServer::handleGetSlots);
        server.createContext("/api/orders", SmartBiteWebServer::handleGetOrders);
        server.createContext("/api/order/place", SmartBiteWebServer::handlePlaceOrder);
        server.createContext("/api/order/cancel", SmartBiteWebServer::handleCancelOrder);
        server.createContext("/api/admin/menu/add", SmartBiteWebServer::handleAdminAddMenu);
        server.createContext("/api/admin/menu/edit", SmartBiteWebServer::handleAdminEditMenu);
        server.createContext("/api/admin/menu/delete", SmartBiteWebServer::handleAdminDeleteMenu);
        server.createContext("/api/admin/order/status", SmartBiteWebServer::handleAdminOrderStatus);
        server.createContext("/api/admin/order/paid", SmartBiteWebServer::handleAdminMarkPaid);

        server.setExecutor(null);
        server.start();
        System.out.println("====================================================");
        System.out.println(" SmartBite Web App is LIVE at: http://localhost:8080");
        System.out.println(" Open Chrome/Edge and visit: http://localhost:8080");
        System.out.println("====================================================");
    }

    private static void seedData() {
        userRepo.add(new Student("1RV25CS001", "Rahul", "pass123", "CSE"));
        userRepo.add(new Student("1RV25IS014", "Ananya", "pass123", "ISE"));
        userRepo.add(new Admin("ADMIN01", "Ramesh", "admin123", "Canteen Manager"));

        menuRepo.add(new FoodItem(101, "Masala Dosa", FoodCategory.BREAKFAST, 45.0, true));
        menuRepo.add(new FoodItem(102, "Idli Vada (2 Pc)", FoodCategory.BREAKFAST, 35.0, true));
        menuRepo.add(new FoodItem(103, "Veg Fried Rice", FoodCategory.LUNCH, 70.0, true));
        menuRepo.add(new FoodItem(104, "South Indian Meals", FoodCategory.LUNCH, 85.0, true));
        menuRepo.add(new FoodItem(105, "Filter Coffee", FoodCategory.SNACKS, 20.0, true));
        menuRepo.add(new FoodItem(106, "Chapati Curry", FoodCategory.DINNER, 60.0, true));

        timeSlots[0] = new TimeSlot(1, "10:45 AM (Short Break)", 5);
        timeSlots[1] = new TimeSlot(2, "01:00 PM (Lunch Break)", 8);
        timeSlots[2] = new TimeSlot(3, "04:15 PM (Evening Break)", 5);
        timeSlots[3] = new TimeSlot(4, "07:30 PM (Dinner Slot)", 5);
    }

    private static void handleLogin(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        String id = p.getOrDefault("id", "").trim();
        String pass = p.getOrDefault("password", "").trim();
        String role = p.getOrDefault("role", "STUDENT");

        for (User u : userRepo.getAll()) {
            if (u.getUserId().equalsIgnoreCase(id) && u.authenticate(pass)) {
                if ("ADMIN".equals(role) && u instanceof Admin) {
                    sendJson(ex, 200, "{\"ok\":true,\"role\":\"ADMIN\",\"id\":\"" + esc(u.getUserId()) + "\",\"name\":\"" + esc(u.getName()) + "\"}");
                    return;
                } else if ("STUDENT".equals(role) && u instanceof Student s) {
                    sendJson(ex, 200, "{\"ok\":true,\"role\":\"STUDENT\",\"id\":\"" + esc(s.getUsn()) + "\",\"name\":\"" + esc(s.getName()) + "\",\"branch\":\"" + esc(s.getBranch()) + "\"}");
                    return;
                }
            }
        }
        sendJson(ex, 401, "{\"ok\":false,\"error\":\"Invalid ID/USN or password.\"}");
    }

    private static void handleRegister(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        String usn = p.getOrDefault("usn", "").trim().toUpperCase();
        String name = p.getOrDefault("name", "").trim();
        String branch = p.getOrDefault("branch", "").trim().toUpperCase();
        String pass = p.getOrDefault("password", "").trim();

        if (usn.isEmpty() || name.isEmpty() || pass.isEmpty()) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"All fields are required.\"}");
            return;
        }
        for (User u : userRepo.getAll()) {
            if (u.getUserId().equalsIgnoreCase(usn)) {
                sendJson(ex, 400, "{\"ok\":false,\"error\":\"USN already registered.\"}");
                return;
            }
        }
        userRepo.add(new Student(usn, name, pass, branch.isEmpty() ? "GEN" : branch));
        sendJson(ex, 200, "{\"ok\":true,\"message\":\"Registered successfully! Please login.\"}");
    }

    private static void handleGetMenu(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (FoodItem f : menuRepo.getAll()) {
            if (!first) sb.append(",");
            first = false;
            sb.append(String.format("{\"id\":%d,\"name\":\"%s\",\"category\":\"%s\",\"price\":%.2f,\"available\":%b}",
                    f.getItemId(), esc(f.getName()), f.getCategory().name(), f.getPrice(), f.isAvailable()));
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handleGetSlots(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < timeSlots.length; i++) {
            TimeSlot s = timeSlots[i];
            if (i > 0) sb.append(",");
            sb.append(String.format("{\"id\":%d,\"label\":\"%s\",\"available\":%b,\"display\":\"%s\"}",
                    s.getSlotId(), esc(s.getTimeLabel()), s.hasCapacity(), esc(s.toString())));
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handleGetOrders(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        String filterUsn = null;
        if (query != null && query.startsWith("usn=")) {
            filterUsn = URLDecoder.decode(query.substring(4), StandardCharsets.UTF_8);
        }

        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Order o : orderRepo.getAll()) {
            if (filterUsn != null && !o.getStudent().getUsn().equalsIgnoreCase(filterUsn)) continue;
            if (!first) sb.append(",");
            first = false;
            sb.append(String.format("{\"orderId\":\"%s\",\"studentName\":\"%s\",\"usn\":\"%s\",\"slot\":\"%s\",\"items\":\"%s\",\"total\":%.2f,\"paymentMode\":\"%s\",\"paid\":%b,\"status\":\"%s\"}",
                    esc(o.getOrderId()), esc(o.getStudent().getName()), esc(o.getStudent().getUsn()),
                    esc(o.getSlot().getTimeLabel()), esc(o.getItemsSummary()), o.getTotalAmount(),
                    esc(o.getPaymentMode()), o.isPaid(), o.getStatus().name()));
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private static void handlePlaceOrder(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        try {
            String usn = p.getOrDefault("usn", "");
            Student student = null;
            for (User u : userRepo.getAll()) {
                if (u instanceof Student s && s.getUsn().equalsIgnoreCase(usn)) student = s;
            }
            if (student == null) throw new CanteenException("Student session invalid.");

            String itemsRaw = p.getOrDefault("items", "");
            if (itemsRaw.isEmpty()) throw new CanteenException("Your cart is empty.");

            Cart cart = new Cart();
            for (String pair : itemsRaw.split(",")) {
                String[] parts = pair.split(":");
                int itemId = Integer.parseInt(parts[0]);
                int qty = Integer.parseInt(parts[1]);
                FoodItem item = findFood(itemId);
                if (item == null) throw new CanteenException("Food item not found.");
                cart.addItem(item, qty);
            }

            int slotId = Integer.parseInt(p.getOrDefault("slotId", "0"));
            TimeSlot chosenSlot = null;
            for (TimeSlot s : timeSlots) {
                if (s.getSlotId() == slotId) chosenSlot = s;
            }
            if (chosenSlot == null) throw new CanteenException("Please select a valid collection slot.");
            chosenSlot.reserveSlot();

            String payType = p.getOrDefault("payType", "CASH");
            Payment paymentMethod = "ONLINE".equals(payType)
                    ? new OnlinePayment(p.getOrDefault("upiId", ""))
                    : new CashPayment();

            boolean isPaid;
            try {
                isPaid = paymentMethod.processPayment(cart.calculateTotal());
            } catch (CanteenException e) {
                chosenSlot.releaseSlot();
                throw e;
            }

            Order order = new Order(student, cart, chosenSlot, paymentMethod.getPaymentMode(), isPaid);
            orderRepo.add(order);
            new OrderProcessorThread(order).start();

            sendJson(ex, 200, "{\"ok\":true,\"orderId\":\"" + esc(order.getOrderId()) + "\",\"paid\":" + isPaid + "}");
        } catch (Exception e) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private static void handleCancelOrder(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        String oid = p.getOrDefault("orderId", "");
        try {
            for (Order o : orderRepo.getAll()) {
                if (o.getOrderId().equalsIgnoreCase(oid)) {
                    if (o.getStatus() == OrderStatus.PREPARING || o.getStatus() == OrderStatus.READY || o.getStatus() == OrderStatus.COLLECTED) {
                        throw new CanteenException("Cannot cancel! Kitchen is already " + o.getStatus());
                    }
                    if (o.getStatus() == OrderStatus.CANCELLED) {
                        throw new CanteenException("Order is already cancelled.");
                    }
                    o.setStatus(OrderStatus.CANCELLED);
                    o.getSlot().releaseSlot();
                    sendJson(ex, 200, "{\"ok\":true}");
                    return;
                }
            }
            throw new CanteenException("Order not found.");
        } catch (CanteenException e) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private static void handleAdminAddMenu(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        try {
            String name = p.getOrDefault("name", "").trim();
            FoodCategory cat = FoodCategory.valueOf(p.getOrDefault("category", "BREAKFAST").toUpperCase());
            double price = Double.parseDouble(p.getOrDefault("price", "0"));
            if (name.isEmpty() || price <= 0) throw new CanteenException("Enter a valid item name and price.");
            menuRepo.add(new FoodItem(nextFoodId++, name, cat, price, true));
            sendJson(ex, 200, "{\"ok\":true}");
        } catch (Exception e) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private static void handleAdminEditMenu(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        try {
            int id = Integer.parseInt(p.getOrDefault("id", "0"));
            FoodItem item = findFood(id);
            if (item == null) throw new CanteenException("Menu item not found.");

            if (p.containsKey("price") && !p.get("price").isBlank()) {
                double newPrice = Double.parseDouble(p.get("price"));
                if (newPrice <= 0) throw new CanteenException("Price must be greater than 0.");
                item.setPrice(newPrice);
            }
            if (p.containsKey("available")) {
                item.setAvailable(Boolean.parseBoolean(p.get("available")));
            }
            sendJson(ex, 200, "{\"ok\":true}");
        } catch (Exception e) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + esc(e.getMessage()) + "\"}");
        }
    }

    private static void handleAdminDeleteMenu(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        int id = Integer.parseInt(p.getOrDefault("id", "0"));
        menuRepo.getAll().removeIf(f -> f.getItemId() == id);
        sendJson(ex, 200, "{\"ok\":true}");
    }

    private static void handleAdminOrderStatus(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        String oid = p.getOrDefault("orderId", "");
        OrderStatus st = OrderStatus.valueOf(p.getOrDefault("status", "ACCEPTED"));
        for (Order o : orderRepo.getAll()) {
            if (o.getOrderId().equalsIgnoreCase(oid)) {
                o.setStatus(st);
                sendJson(ex, 200, "{\"ok\":true}");
                return;
            }
        }
        sendJson(ex, 404, "{\"ok\":false,\"error\":\"Order not found.\"}");
    }

    private static void handleAdminMarkPaid(HttpExchange ex) throws IOException {
        Map<String, String> p = parseForm(ex);
        String oid = p.getOrDefault("orderId", "");
        for (Order o : orderRepo.getAll()) {
            if (o.getOrderId().equalsIgnoreCase(oid)) {
                o.setPaid(true);
                sendJson(ex, 200, "{\"ok\":true}");
                return;
            }
        }
        sendJson(ex, 404, "{\"ok\":false,\"error\":\"Order not found.\"}");
    }

    private static FoodItem findFood(int id) {
        for (FoodItem f : menuRepo.getAll()) if (f.getItemId() == id) return f;
        return null;
    }

    private static Map<String, String> parseForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}