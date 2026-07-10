package com.typingtest.controller;

import com.typingtest.dao.UserDAO;
import com.typingtest.model.User;
import com.typingtest.server.APIServer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         statusLabel;

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();
        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please fill in all fields."); return;
        }
        User user = new UserDAO().login(email, password);
        if (user != null) {
            APIServer.setLoggedInUser(user.getId(), user.getUsername());
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/fxml/dashboard.fxml"));
                Parent root = loader.load();
                DashboardController ctrl = loader.getController();
                ctrl.initUser(user);
                Stage stage = (Stage) emailField.getScene().getWindow();
                stage.setTitle("Dashboard");
                stage.setScene(new Scene(root, 700, 520));
                stage.setResizable(true);
            } catch (Exception e) { e.printStackTrace(); }
        } else {
            statusLabel.setText("Invalid email or password.");
        }
    }

    @FXML
    private void goToRegister() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/register.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 520));
        } catch (Exception e) { e.printStackTrace(); }
    }
}