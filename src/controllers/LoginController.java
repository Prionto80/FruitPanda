package controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import utils.FileUtil;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    public void handleLogin(ActionEvent event) {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        boolean success = FileUtil.validateUser(user, pass);

        if (success) {
            // Store current user for cart orders
            CartController.currentUser = user;
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Login Successful!");
            alert.show();

            try {
                if(user.equals("admin") && pass.equals("admin123")){
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/admin.fxml"));
                    Parent root = loader.load();

                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    Scene scene = new Scene(root);

                    stage.setScene(scene);
                    stage.show();
                } else {
                    // Load the product list page
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/product_list.fxml"));
                    Parent root = loader.load();

                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    Scene scene = new Scene(root);
                    scene.getStylesheets().add(getClass().getResource("/views/product.css").toExternalForm());

                    stage.setScene(scene);
                    stage.show();
                }

            } catch (IOException e) {
                e.printStackTrace();
                Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Failed to load Product List page.");
                errorAlert.show();
            }

        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid Credentials!");
            alert.show();
        }
    }

    @FXML
    public void goToRegister(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/register.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/views/login.css").toExternalForm());

        stage.setScene(scene);
        stage.show();
    }
}
