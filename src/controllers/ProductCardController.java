package controllers;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.fxml.FXML;
import models.Product;
import java.text.DecimalFormat;

public class ProductCardController {

    @FXML private Label productName;
    @FXML private Label productPrice;
    @FXML private Label productStock;
    @FXML private ImageView productImage;
    @FXML private Label quantityLabel;

    private Product product;
    private int quantity = 1;
    private DecimalFormat df = new DecimalFormat("#.##");

    public void setData(Product product) {
        this.product = product;
        
        // Set product name - ensure it's not null and label is visible
        if (product != null && productName != null) {
            String name = product.getName();
            if (name != null && !name.isEmpty()) {
                productName.setText(name);
                productName.setVisible(true);
            } else {
                productName.setText("Unknown Product");
            }
        }
        
        if (productPrice != null) {
            productPrice.setText("৳" + df.format(product.getPrice()));
        }
        
        if (productStock != null) {
            productStock.setText("Stock: " + product.getStock());
        }
        
        if (quantityLabel != null) {
            quantityLabel.setText(String.valueOf(quantity));
        }
        
        try {
            if (productImage != null && product.getImage() != null) {
                productImage.setImage(new Image(getClass().getResourceAsStream("/" + product.getImage())));
            }
        } catch (Exception e) {
            System.out.println("Image not found: " + product.getImage());
        }
    }

    // Overloaded method for backward compatibility
    public void setData(String name, String price, String stock, String imagePath) {
        // This method is kept for compatibility but should use Product object instead
        productName.setText(name);
        productPrice.setText(price);
        productStock.setText(stock);
        try {
            productImage.setImage(new Image(getClass().getResourceAsStream("/" + imagePath)));
        } catch (Exception e) {
            System.out.println("Image not found: " + imagePath);
        }
    }

    @FXML
    private void addToCart() {
        if (product == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Product information is missing!");
            alert.show();
            return;
        }

        // Check stock availability
        if (product.getStock() < quantity) {
            Alert alert = new Alert(Alert.AlertType.WARNING, 
                "Insufficient stock! Available: " + product.getStock());
            alert.show();
            return;
        }

        // Add product to cart with quantity
        for (int i = 0; i < quantity; i++) {
            CartController.cart.add(product);
        }

        // Show success message
        Alert alert = new Alert(Alert.AlertType.INFORMATION, 
            "Added " + quantity + "x " + product.getName() + " to cart!");
        alert.show();

        // Reset quantity to 1
        quantity = 1;
        if (quantityLabel != null) {
            quantityLabel.setText("1");
        }
    }

    @FXML 
    private void decreaseQuantity() {
        if (quantity > 1) { 
            quantity--; 
            if (quantityLabel != null) {
                quantityLabel.setText(String.valueOf(quantity)); 
            }
        }
    }

    @FXML 
    private void increaseQuantity() {
        if (product != null && quantity < product.getStock()) {
            quantity++; 
            if (quantityLabel != null) {
                quantityLabel.setText(String.valueOf(quantity)); 
            }
        } else if (product != null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, 
                "Cannot exceed available stock: " + product.getStock());
            alert.show();
        }
    }
}
