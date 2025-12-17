package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import models.Order;
import models.Product;
import services.OrderService;
import services.ProductService;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminController {

    // ===== TABLE =====
    @FXML private TableView<Product> table;
    @FXML private TableColumn<Product, String> nameCol;
    @FXML private TableColumn<Product, Double> priceCol;
    @FXML private TableColumn<Product, Integer> stockCol;
    @FXML private TableColumn<Product, String> imageCol;
    @FXML private TableColumn<Product, Void> actionCol;

    // ===== FORM =====
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private TextField imageField;

    // ===== ORDERS TABLE =====
    @FXML private TableView<Order> orderTable;
    @FXML private TableColumn<Order, Integer> orderIdCol;
    @FXML private TableColumn<Order, String> customerCol;
    @FXML private TableColumn<Order, String> itemsCol;
    @FXML private TableColumn<Order, Double> totalCol;
    @FXML private TableColumn<Order, String> statusCol;
    @FXML private TableColumn<Order, String> dateCol;
    @FXML private TableColumn<Order, Void> orderActionCol;

    private ObservableList<Product> products;
    private ObservableList<Order> orders;
    private DecimalFormat df = new DecimalFormat("#.##");

    // ===============================
    // INITIALIZE
    // ===============================
    @FXML
    public void initialize() {

        products = FXCollections.observableArrayList(
                ProductService.loadProducts()
        );

        // Bind columns
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        imageCol.setCellValueFactory(new PropertyValueFactory<>("image"));

        // Delete button column
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Delete");

            {
                btn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    if (p != null) {
                        // Confirm deletion
                        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                        confirmAlert.setTitle("Confirm Delete");
                        confirmAlert.setHeaderText("Delete Product");
                        confirmAlert.setContentText("Are you sure you want to delete: " + p.getName() + "?");
                        
                        confirmAlert.showAndWait().ifPresent(response -> {
                            if (response == ButtonType.OK) {
                                products.remove(p);
                                ProductService.saveProducts(products);
                                showAlert(Alert.AlertType.INFORMATION, "Product deleted successfully!");
                            }
                        });
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.setItems(products);

        // When row selected → fill form
        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> fillForm(newVal)
        );

        // Initialize Orders Table
        initializeOrdersTable();
    }

    // ===============================
    // ORDERS TABLE INITIALIZATION
    // ===============================
    private void initializeOrdersTable() {
        orders = FXCollections.observableArrayList(OrderService.loadOrders());

        // Bind order columns
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        itemsCol.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(order.getItemsString());
        });
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        // Format total column
        totalCol.setCellFactory(column -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText("৳" + df.format(total));
                    setStyle("-fx-alignment: CENTER-RIGHT;");
                }
            }
        });

        // Status column with color coding
        statusCol.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    setStyle("-fx-alignment: CENTER;");
                    if ("PENDING".equals(status)) {
                        setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold; -fx-alignment: CENTER;");
                    } else if ("ACCEPTED".equals(status)) {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-alignment: CENTER;");
                    } else if ("REJECTED".equals(status)) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-alignment: CENTER;");
                    }
                }
            }
        });

        // Action buttons column
        orderActionCol.setCellFactory(col -> new TableCell<>() {
            private final HBox buttonBox = new HBox(5);
            private final Button acceptBtn = new Button("✓ Accept");
            private final Button rejectBtn = new Button("✗ Reject");

            {
                acceptBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 5 10; -fx-cursor: hand;");
                rejectBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 5 10; -fx-cursor: hand;");
                
                acceptBtn.setOnAction(e -> {
                    Order order = getTableView().getItems().get(getIndex());
                    if (order != null && "PENDING".equals(order.getStatus())) {
                        acceptOrder(order);
                    }
                });

                rejectBtn.setOnAction(e -> {
                    Order order = getTableView().getItems().get(getIndex());
                    if (order != null && "PENDING".equals(order.getStatus())) {
                        rejectOrder(order);
                    }
                });

                buttonBox.getChildren().addAll(acceptBtn, rejectBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Order order = getTableView().getItems().get(getIndex());
                    if (order != null && "PENDING".equals(order.getStatus())) {
                        setGraphic(buttonBox);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        orderTable.setItems(orders);
    }

    // ===============================
    // ORDER ACTIONS
    // ===============================
    private void acceptOrder(Order order) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Accept Order");
        confirmAlert.setHeaderText("Accept Order #" + order.getOrderId());
        confirmAlert.setContentText("Are you sure you want to accept this order?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Decrease stock for products in the order
                decreaseProductStock(order);
                
                // Update order status
                OrderService.updateOrderStatus(order.getOrderId(), "ACCEPTED");
                
                // Refresh both orders and products tables
                refreshOrders();
                refreshProducts();
                
                showAlert(Alert.AlertType.INFORMATION, "Order #" + order.getOrderId() + " has been accepted!\nStock has been updated.");
            }
        });
    }

    private void decreaseProductStock(Order order) {
        List<Product> orderItems = order.getItems();
        List<Product> allProducts = ProductService.loadProducts();
        
        // Count quantity of each product in the order
        Map<Integer, Integer> productQuantities = new HashMap<>();
        for (Product orderItem : orderItems) {
            int productId = orderItem.getId();
            productQuantities.put(productId, productQuantities.getOrDefault(productId, 0) + 1);
        }
        
        // Decrease stock for each product
        boolean stockWarning = false;
        for (Product product : allProducts) {
            int productId = product.getId();
            if (productQuantities.containsKey(productId)) {
                int quantity = productQuantities.get(productId);
                int currentStock = product.getStock();
                int newStock = currentStock - quantity;
                
                if (newStock < 0) {
                    stockWarning = true;
                    newStock = 0; // Prevent negative stock
                }
                
                product.setStock(newStock);
            }
        }
        
        // Save updated products
        ProductService.saveProducts(allProducts);
        
        // Update the products observable list
        products.clear();
        products.addAll(allProducts);
        
        if (stockWarning) {
            Alert warning = new Alert(Alert.AlertType.WARNING, 
                "Warning: Some products had insufficient stock and were set to 0.");
            warning.show();
        }
    }

    private void refreshProducts() {
        products.clear();
        products.addAll(ProductService.loadProducts());
        table.refresh();
    }

    private void rejectOrder(Order order) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Reject Order");
        confirmAlert.setHeaderText("Reject Order #" + order.getOrderId());
        confirmAlert.setContentText("Are you sure you want to reject this order?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                OrderService.updateOrderStatus(order.getOrderId(), "REJECTED");
                refreshOrders();
                showAlert(Alert.AlertType.INFORMATION, "Order #" + order.getOrderId() + " has been rejected!");
            }
        });
    }

    private void refreshOrders() {
        orders.clear();
        orders.addAll(OrderService.loadOrders());
        orderTable.refresh();
    }

    @FXML
    private void refreshOrdersTable() {
        refreshOrders();
        showAlert(Alert.AlertType.INFORMATION, "Orders refreshed!");
    }

    // ===============================
    // FORM ACTIONS
    // ===============================
    @FXML
    private void addProduct() {
        // Validate input fields
        if (!validateInput()) {
            return;
        }

        try {
            // Get next available ID
            int nextId = ProductService.getNextId();
            
            Product p = new Product(
                    nextId,
                    nameField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(stockField.getText().trim()),
                    imageField.getText().trim()
            );

            products.add(p);
            ProductService.saveProducts(products);
            showAlert(Alert.AlertType.INFORMATION, "Product added successfully!");
            clear();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid number format. Please check price and stock fields.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error adding product: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void updateProduct() {
        Product p = table.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Please select a product to update.");
            return;
        }

        // Validate input fields
        if (!validateInput()) {
            return;
        }

        try {
            p.setName(nameField.getText().trim());
            p.setPrice(Double.parseDouble(priceField.getText().trim()));
            p.setStock(Integer.parseInt(stockField.getText().trim()));
            p.setImage(imageField.getText().trim());

            table.refresh();
            ProductService.saveProducts(products);
            showAlert(Alert.AlertType.INFORMATION, "Product updated successfully!");
            clear();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid number format. Please check price and stock fields.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error updating product: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===============================
    // HELPERS
    // ===============================
    private void fillForm(Product p) {
        if (p == null) return;

        nameField.setText(p.getName());
        priceField.setText(String.valueOf(p.getPrice()));
        stockField.setText(String.valueOf(p.getStock()));
        imageField.setText(p.getImage());
    }

    private void clear() {
        nameField.clear();
        priceField.clear();
        stockField.clear();
        imageField.clear();
        table.getSelectionModel().clearSelection();
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Product name cannot be empty.");
            return false;
        }
        if (priceField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Price cannot be empty.");
            return false;
        }
        if (stockField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Stock cannot be empty.");
            return false;
        }
        if (imageField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Image path cannot be empty.");
            return false;
        }

        // Validate numeric fields
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            if (price < 0) {
                showAlert(Alert.AlertType.ERROR, "Price cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid price format.");
            return false;
        }

        try {
            int stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) {
                showAlert(Alert.AlertType.ERROR, "Stock cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid stock format.");
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.show();
    }
}
