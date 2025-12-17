package controllers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Product;

public class ProductController {

    @FXML
    private FlowPane productContainer;
    @FXML
    private Button cartButton;
    @FXML
    private TextField searchField;

    private List<ProductCardData> allProductCards = new ArrayList<>();

    // Inner class to store product and its card node
    private static class ProductCardData {
        Product product;
        VBox card;

        ProductCardData(Product product, VBox card) {
            this.product = product;
            this.card = card;
        }
    }

    @FXML
    public void initialize() {
        loadProducts();
        setupSearchListener();
    }

    private void setupSearchListener() {
        // Add listener to search field for real-time filtering
        searchField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                filterProducts(newValue);
            }
        });
    }

    private void filterProducts(String searchText) {
        // Clear current display
        productContainer.getChildren().clear();

        if (searchText == null || searchText.trim().isEmpty()) {
            // Show all products if search is empty
            for (ProductCardData data : allProductCards) {
                productContainer.getChildren().add(data.card);
            }
        } else {
            // Filter products by name (case-insensitive)
            String searchLower = searchText.toLowerCase().trim();
            for (ProductCardData data : allProductCards) {
                String productName = data.product.getName().toLowerCase();
                if (productName.contains(searchLower)) {
                    productContainer.getChildren().add(data.card);
                }
            }
        }
    }

    private void loadProducts() {
        allProductCards.clear();
        productContainer.getChildren().clear();

        try (BufferedReader br = new BufferedReader(new FileReader("database/products.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // skip empty lines
                
                String[] parts = line.split(",");
                if (parts.length < 5) continue; // skip invalid lines (now expects: id,name,price,stock,image)

                // Format: id,name,price,stock,image
                int id = Integer.parseInt(parts[0].trim());
                String name = parts[1].trim();
                double price = Double.parseDouble(parts[2].trim());
                int stock = Integer.parseInt(parts[3].trim());
                String imagePath = parts[4].trim();

                // Create Product object
                Product product = new Product(id, name, price, stock, imagePath);

                // Load the product_card FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/product_card.fxml"));
                VBox productCard = loader.load();

                // Get controller to set data with Product object
                ProductCardController controller = loader.getController();
                controller.setData(product);

                // Store product and card for filtering
                allProductCards.add(new ProductCardData(product, productCard));

                // Add card to FlowPane
                productContainer.getChildren().add(productCard);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NumberFormatException e) {
            System.err.println("Error parsing product data: " + e.getMessage());
        }
    }

    @FXML
    private void goToCart(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/cart.fxml"));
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
    private void goToHistory(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/history.fxml"));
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
}