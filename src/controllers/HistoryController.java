package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import models.Order;
import services.OrderService;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class HistoryController {

    @FXML private TableView<Order> historyTable;
    @FXML private TableColumn<Order, Integer> orderIdCol;
    @FXML private TableColumn<Order, String> itemsCol;
    @FXML private TableColumn<Order, Double> totalCol;
    @FXML private TableColumn<Order, String> statusCol;
    @FXML private TableColumn<Order, String> dateCol;
    @FXML private Label statusMessageLabel;

    private ObservableList<Order> userOrders;
    private DecimalFormat df = new DecimalFormat("#.##");

    @FXML
    public void initialize() {
        loadUserOrders();
        setupTable();
    }

    private void loadUserOrders() {
        String currentUser = CartController.currentUser;
        List<Order> allOrders = OrderService.loadOrders();
        
        // Filter orders for current user
        List<Order> filteredOrders = allOrders.stream()
            .filter(order -> order.getCustomerName().equals(currentUser))
            .collect(Collectors.toList());
        
        userOrders = FXCollections.observableArrayList(filteredOrders);
    }

    private void setupTable() {
        // Bind columns
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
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

        // Show status message when row is selected
        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateStatusMessage(newVal);
            }
        });

        historyTable.setItems(userOrders);
    }

    private void updateStatusMessage(Order order) {
        String message = "";
        String status = order.getStatus();
        
        if ("PENDING".equals(status)) {
            message = "⏳ Your order #" + order.getOrderId() + " is pending admin approval.";
        } else if ("ACCEPTED".equals(status)) {
            message = "✅ Your order #" + order.getOrderId() + " has been accepted by admin!";
        } else if ("REJECTED".equals(status)) {
            message = "❌ Your order #" + order.getOrderId() + " has been rejected by admin.";
        }
        
        statusMessageLabel.setText(message);
        
        // Set color based on status
        if ("PENDING".equals(status)) {
            statusMessageLabel.setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else if ("ACCEPTED".equals(status)) {
            statusMessageLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else if ("REJECTED".equals(status)) {
            statusMessageLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 14px;");
        }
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
    private void refreshHistory() {
        loadUserOrders();
        historyTable.refresh();
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "History refreshed!");
        alert.show();
    }
}

