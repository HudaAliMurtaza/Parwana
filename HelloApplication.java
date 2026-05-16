package com.parwana.reliefsystem;

import com.parwana.db.DatabaseInitializer;
import com.parwana.util.NavigationManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Initialize database tables and seed data
        DatabaseInitializer.initialize();

        // Store the primary stage for navigation
        NavigationManager.setStage(stage);

        // Load the auth (login) screen
        FXMLLoader fxmlLoader = new FXMLLoader(
            getClass().getResource("/com/parwana/view/auth.fxml")
        );
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root, 1200, 800);

        stage.setTitle("Parwana — Refugee Relief Management System");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}
