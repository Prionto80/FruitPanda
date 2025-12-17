package controllers;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private static final String FILE_PATH = "database/users.txt";

    @FXML
    public void goToLogin(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/views/login.css").toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void registerUser() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Fields cannot be empty").show();
            return;
        }

        try {
            Files.createDirectories(Paths.get("database"));

            try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_PATH, true))) {
                writer.write(username + "," + password);
                writer.newLine();
            }

            new Alert(Alert.AlertType.INFORMATION,
                    "User registered successfully").show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
