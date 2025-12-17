package services;

import models.Order;
import models.Product;
import services.ProductService;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class OrderService {

    private static final String FILE = "database/orders.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void saveOrder(Order order) {
        try {
            // Ensure directory exists
            File file = new File(FILE);
            file.getParentFile().mkdirs();
            
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE, true))) {
                bw.write(order.toFileString());
                bw.newLine();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Order> loadOrders() {
        List<Order> orders = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.split(",");
                if (parts.length < 6) continue; // Minimum: orderId,customerName,total,status,date,itemCount
                
                try {
                    int orderId = Integer.parseInt(parts[0].trim());
                    String customerName = parts[1].trim();
                    double total = Double.parseDouble(parts[2].trim());
                    String status = parts[3].trim();
                    String date = parts[4].trim();
                    int itemCount = Integer.parseInt(parts[5].trim());
                    
                    Order order = new Order(orderId, customerName, total, status, date);
                    
                    // Load product items if present
                    if (parts.length > 6) {
                        List<Product> orderItems = new ArrayList<>();
                        List<Product> allProducts = ProductService.loadProducts();
                        for (int i = 6; i < parts.length && i < 6 + itemCount; i++) {
                            String itemStr = parts[i].trim();
                            if (itemStr.contains(":")) {
                                String[] itemParts = itemStr.split(":");
                                int productId = Integer.parseInt(itemParts[0]);
                                // Find product by ID
                                for (Product p : allProducts) {
                                    if (p.getId() == productId) {
                                        orderItems.add(p);
                                        break;
                                    }
                                }
                            }
                        }
                        order.setItems(orderItems);
                    }
                    
                    orders.add(order);
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing order: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet, return empty list
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return orders;
    }

    public static void updateOrderStatus(int orderId, String newStatus) {
        List<Order> orders = loadOrders();
        
        try {
            // Ensure directory exists
            File file = new File(FILE);
            file.getParentFile().mkdirs();
            
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE))) {
                for (Order order : orders) {
                    if (order.getOrderId() == orderId) {
                        order.setStatus(newStatus);
                    }
                    bw.write(order.toFileString());
                    bw.newLine();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int getNextOrderId() {
        List<Order> orders = loadOrders();
        int maxId = 0;
        for (Order order : orders) {
            if (order.getOrderId() > maxId) {
                maxId = order.getOrderId();
            }
        }
        return maxId + 1;
    }

    public static String getCurrentDate() {
        return LocalDateTime.now().format(DATE_FORMATTER);
    }
}

