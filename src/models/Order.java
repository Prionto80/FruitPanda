package models;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private int orderId;
    private String customerName;
    private List<Product> items;
    private double total;
    private String status; // PENDING, ACCEPTED, REJECTED
    private String date;

    public Order(int orderId, String customerName, List<Product> items, double total, String status, String date) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.total = total;
        this.status = status;
        this.date = date;
    }

    // Constructor for loading from file
    public Order(int orderId, String customerName, double total, String status, String date) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.items = new ArrayList<>();
        this.total = total;
        this.status = status;
        this.date = date;
    }

    public String toFileString() {
        // Format: orderId,customerName,total,status,date,itemCount,item1,item2,...
        StringBuilder sb = new StringBuilder();
        sb.append(orderId).append(",")
          .append(customerName).append(",")
          .append(total).append(",")
          .append(status).append(",")
          .append(date).append(",")
          .append(items.size());
        
        for (Product item : items) {
            sb.append(",").append(item.getId()).append(":").append(item.getName());
        }
        
        return sb.toString();
    }

    // Getters and Setters
    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public List<Product> getItems() { return new ArrayList<>(items); }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public String getDate() { return date; }

    public void setStatus(String status) { this.status = status; }
    public void setItems(List<Product> items) { 
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>(); 
    }

    public String getItemsString() {
        if (items.isEmpty()) return "No items";
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i).getName());
        }
        return sb.toString();
    }
}
