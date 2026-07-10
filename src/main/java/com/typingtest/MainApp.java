package com.typingtest;

import com.typingtest.server.APIServer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // START SERVER FIRST ← this is important!
        APIServer.start();

        Parent root = FXMLLoader.load(
                getClass().getResource("/fxml/login.fxml"));

        primaryStage.setTitle("Typing Speed Analyzer");
        primaryStage.setScene(new Scene(root, 500, 420));
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // shuts down server when app closes
        APIServer.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
