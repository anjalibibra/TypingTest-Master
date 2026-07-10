package com.typingtest.controller;

import com.typingtest.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label skillLabel;

    public void initUser(User user) {
        welcomeLabel.setText(
                "Welcome back, " + user.getUsername() + "!");
        loadSkillLevel();
    }

    private void loadSkillLevel() {
        new Thread(() -> {
            try {
                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        new URL(
                                                "http://localhost:9090/me")
                                                .openStream()));
                String json = reader.readLine();
                reader.close();
                int idx = json.indexOf("skillLevel");
                if (idx != -1) {
                    String sub   = json.substring(idx + 13);
                    String level = sub.substring(
                            0, sub.indexOf('"'));
                    Platform.runLater(() ->
                            skillLabel.setText(
                                    "Skill Level: " + level));
                }
            } catch (Exception ignored) {}
        }).start();
    }

    @FXML
    private void openTypingTest() {
        openPage("/web/typing_test.html",
                "⌨  Typing Test", 950, 680);
    }

    @FXML
    private void openLeaderboard() {
        openPage("/web/leaderboard.html",
                "🏆  Leaderboard", 750, 560);
    }

    @FXML
    private void openAnalytics() {
        openPage("/web/analytics.html",
                "📊  My Analytics", 900, 650);
    }

    // loads HTML from file:// directly
    // fetch calls to localhost:9090 still work
    // because APIServer has CORS enabled
    private void openPage(String resourcePath,
                          String title, int w, int h) {
        URL url = getClass().getResource(resourcePath);
        if (url == null) {
            System.err.println(
                    "File not found: " + resourcePath);
            return;
        }
        WebView wv = new WebView();
        wv.getEngine().load(url.toExternalForm());
        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(wv, w, h));
        stage.show();
    }

    @FXML
    private void logout() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) welcomeLabel
                    .getScene().getWindow();
            stage.setTitle(
                    "Typing Speed Analyzer — Login");
            stage.setScene(new Scene(root, 500, 420));
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}