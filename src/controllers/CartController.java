package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import models.Order;
import models.Product;
import services.OrderService;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartController {

    public static ArrayList<Product> cart = new ArrayList<>();
    public static String currentUser = "Guest"; // Default user name

    @FXML private ListView<String> cartList;
    @FXML private Label totalLabel;
    @FXML private Button checkoutButton;
    @FXML private Button backButton;

    private DecimalFormat df = new DecimalFormat("#.##");

    @FXML
    public void initialize() {
        refreshCart();
    }

    private void refreshCart() {
        cartList.getItems().clear();
        
        if (cart.isEmpty()) {
            cartList.getItems().add("Your cart is empty!");
            totalLabel.setText("Total: ৳0.00");
            return;
        }

        // Count quantities of each product
        Map<String, Integer> productCount = new HashMap<>();
        Map<String, Double> productPrice = new HashMap<>();
        
        for (Product p : cart) {
            String key = p.getName();
            productCount.put(key, productCount.getOrDefault(key, 0) + 1);
            productPrice.put(key, p.getPrice());
        }

        // Display items with quantities
        double total = 0;
        for (Map.Entry<String, Integer> entry : productCount.entrySet()) {
            String productName = entry.getKey();
            int quantity = entry.getValue();
            double price = productPrice.get(productName);
            double itemTotal = price * quantity;
            total += itemTotal;
            
            cartList.getItems().add(quantity + "x " + productName + " - ৳" + df.format(price) + " each = ৳" + df.format(itemTotal));
        }
        
        totalLabel.setText("Total: ৳" + df.format(total));
    }

    @FXML
    public void checkout() {
        if (cart.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Your cart is empty!");
            alert.show();
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Checkout");
        confirmAlert.setHeaderText("Place Order");
        confirmAlert.setContentText("Are you sure you want to checkout?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Calculate total
                double total = 0;
                for (Product p : cart) {
                    total += p.getPrice();
                }
                
                // Create order
                int orderId = OrderService.getNextOrderId();
                List<Product> orderItems = new ArrayList<>(cart);
                String date = OrderService.getCurrentDate();
                
                Order order = new Order(orderId, currentUser, orderItems, total, "PENDING", date);
                OrderService.saveOrder(order);
                
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION, 
                    "Order placed successfully!\nOrder ID: #" + orderId + "\nTotal: ৳" + df.format(total) + 
                    "\n\nYour order is pending admin approval.");
                successAlert.show();
                
                cart.clear();
                refreshCart();
            }
        });
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/product_list.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/views/product.css").toExternalForm());

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void clearCart() {
        if (cart.isEmpty()) {
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Clear Cart");
        confirmAlert.setHeaderText("Remove all items?");
        confirmAlert.setContentText("Are you sure you want to clear your cart?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                cart.clear();
                refreshCart();
            }
        });
    }
}
