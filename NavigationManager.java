package com.parwana.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Central navigation manager — swaps scenes on the single primary stage.
 */
public class NavigationManager {

    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getStage() {
        return primaryStage;
    }

    /**
     * Navigate to a view by FXML filename, e.g. "auth.fxml", "command_center.fxml".
     */
    public static void navigateTo(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                NavigationManager.class.getResource("/com/parwana/view/" + fxmlFile)
            );
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setMaximized(true);
        } catch (IOException e) {
            System.err.println("[Parwana] Failed to navigate to " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
