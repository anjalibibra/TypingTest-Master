package com.typingtest.controller;

import com.typingtest.dao.UserDAO;
import com.typingtest.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField     usernameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private Label         statusLabel;

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String pass     = passwordField.getText();
        String confirm  = confirmField.getText();

        if (username.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            showError("All fields are required."); return;
        }
        if (username.length() < 3) {
            showError("Username must be at least 3 characters."); return;
        }
        if (!email.contains("@")) {
            showError("Enter a valid email."); return;
        }
        if (pass.length() < 6) {
            showError("Password must be at least 6 characters."); return;
        }
        if (!pass.equals(confirm)) {
            showError("Passwords do not match."); return;
        }
        if (new UserDAO().register(new User(username, email, pass))) {
            showSuccess("Account created! Please login.");
        } else {
            showError("Username or email already taken.");
        }
    }

    @FXML
    private void goToLogin() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root, 500, 420));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showError(String msg) {
        statusLabel.setStyle("-fx-text-fill: #f38ba8;");
        statusLabel.setText(msg);
    }

    private void showSuccess(String msg) {
        statusLabel.setStyle("-fx-text-fill: #a6e3a1; -fx-font-weight: bold;");
        statusLabel.setText(msg);
    }
}