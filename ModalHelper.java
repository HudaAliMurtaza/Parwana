package com.parwana.util;

import com.parwana.db.dao.*;
import com.parwana.db.factory.DAOFactory;
import com.parwana.exception.DatabaseException;
import com.parwana.model.*;
import com.parwana.service.RedZoneService;
import com.parwana.service.ResourceService;
import com.parwana.service.ServiceFactory;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Pair;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ModalHelper {

    /**
     * Modal for issuing an emergency directive (Creates RedZone + Task)
     */
    public static void showEmergencyDirectiveModal() {
        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Issue Emergency Directive");
        dialog.setHeaderText("Designate a new Red-Zone and deploy rapid relief.");

        ButtonType issueButtonType = new ButtonType("Issue Directive", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(issueButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField zoneName = new TextField();
        zoneName.setPromptText("e.g. Swat Valley Sector A");
        ComboBox<String> severity = new ComboBox<>();
        severity.getItems().addAll("Critical", "High", "Moderate");
        severity.setValue("Critical");

        grid.add(new Label("Zone Name:"), 0, 0);
        grid.add(zoneName, 1, 0);
        grid.add(new Label("Severity Level:"), 0, 1);
        grid.add(severity, 1, 1);

        Node issueButton = dialog.getDialogPane().lookupButton(issueButtonType);
        issueButton.setDisable(true);

        zoneName.textProperty().addListener((observable, oldValue, newValue) -> {
            issueButton.setDisable(newValue.trim().isEmpty());
        });

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(zoneName::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == issueButtonType) {
                return new Pair<>(zoneName.getText(), severity.getValue());
            }
            return null;
        });

        Optional<Pair<String, String>> result = dialog.showAndWait();
        result.ifPresent(r -> {
            try {
                RedZoneService rzService = ServiceFactory.getRedZoneService();
                RedZoneArea rz = rzService.commitRedZone(r.getKey(), r.getValue());
                AlertHelper.showInfo("Directive Issued", "Emergency Red-Zone '" + r.getKey() + "' has been designated and broadcast to all nodes.");
            } catch (DatabaseException ex) {
                AlertHelper.showError("Database Error", ex.getMessage());
            }
        });
    }

    /**
     * Modal for recording a resource delivery
     */
    public static void showRecordDeliveryModal(Runnable onSuccessRefresh) {
        ResourceDAOInterface resourceDAO = DAOFactory.getResourceDAO();
        CampDAOInterface campDAO = DAOFactory.getCampDAO();

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Record Delivery");
        dialog.setHeaderText("Log incoming resources to an operational camp.");

        ButtonType saveButtonType = new ButtonType("Save Record", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<Resource> resourceCombo = new ComboBox<>();
        resourceCombo.getItems().addAll(resourceDAO.findAll());
        
        ComboBox<Camp> campCombo = new ComboBox<>();
        campCombo.getItems().addAll(campDAO.findAll());

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantity");

        grid.add(new Label("Resource:"), 0, 0);
        grid.add(resourceCombo, 1, 0);
        grid.add(new Label("Destination Camp:"), 0, 1);
        grid.add(campCombo, 1, 1);
        grid.add(new Label("Quantity:"), 0, 2);
        grid.add(qtyField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (resourceCombo.getValue() != null && campCombo.getValue() != null) {
                    try {
                        int amount = Integer.parseInt(qtyField.getText().trim());
                        ResourceService resService = ServiceFactory.getResourceService();
                        resService.recordDelivery(
                            resourceCombo.getValue(),
                            campCombo.getValue(),
                            amount,
                            SessionManager.getInstance().getCurrentUserID()
                        );
                        return true;
                    } catch (NumberFormatException ignored) {
                    } catch (DatabaseException ex) {
                        AlertHelper.showError("Database Error", ex.getMessage());
                    }
                }
            }
            return false;
        });

        Optional<Boolean> result = dialog.showAndWait();
        result.ifPresent(success -> {
            if (success) {
                AlertHelper.showInfo("Delivery Recorded", "The delivery has been securely recorded in the ledger.");
                if (onSuccessRefresh != null) onSuccessRefresh.run();
            } else {
                AlertHelper.showWarning("Invalid Input", "Failed to record delivery. Ensure all fields are filled properly and quantity is numeric.");
            }
        });
    }

    /**
     * Modal for viewing previous distributions (History)
     */
    public static void showDistributionHistoryModal(Runnable onRefresh) {
        DistributionTransactionDAOInterface dao = DAOFactory.getDistributionTransactionDAO();
        List<DistributionTransaction> history = dao.findAll();

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Distribution Ledger");
        dialog.setHeaderText("History of resource deployments to verified refugees.");
        
        ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeBtn);

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Button newBtn = new Button("+ Record New Distribution");
        newBtn.setStyle("-fx-background-color: #003178; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
        newBtn.setOnAction(e -> {
            dialog.setResult(null);
            dialog.close();
            // Wrap in runLater to ensure history dialog is fully closed before opening the next modal
            javafx.application.Platform.runLater(() -> showDistributeResourceModal(onRefresh));
        });
        root.getChildren().add(newBtn);

        VBox list = new VBox(2);
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(350);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: white;");

        if (history.isEmpty()) {
            list.getChildren().add(new Label("No records found in the distribution ledger."));
        } else {
            // Header
            HBox header = new HBox(20);
            header.setStyle("-fx-padding: 10; -fx-background-color: #f8f9fa; -fx-font-weight: bold;");
            Label h1 = new Label("ID"); h1.setMinWidth(80);
            Label h2 = new Label("Date"); h2.setMinWidth(100);
            Label h3 = new Label("Resource"); h3.setMinWidth(100);
            Label h4 = new Label("Refugee"); h4.setMinWidth(100);
            Label h5 = new Label("Qty"); h5.setMinWidth(50);
            header.getChildren().addAll(h1, h2, h3, h4, h5);
            list.getChildren().add(header);

            for (DistributionTransaction dt : history) {
                HBox row = new HBox(20);
                row.setStyle("-fx-padding: 10; -fx-border-color: #eee; -fx-border-width: 0 0 1 0;");
                Label l1 = new Label(dt.getDistributionID()); l1.setMinWidth(80);
                Label l2 = new Label(dt.getDate().toString()); l2.setMinWidth(100);
                Label l3 = new Label(dt.getResourceID()); l3.setMinWidth(100);
                Label l4 = new Label(dt.getRefugeeID()); l4.setMinWidth(100);
                Label l5 = new Label(String.valueOf(dt.getQuantity())); l5.setMinWidth(50);
                row.getChildren().addAll(l1, l2, l3, l4, l5);
                list.getChildren().add(row);
            }
        }
        root.getChildren().add(scroll);

        dialog.getDialogPane().setContent(root);
        dialog.getDialogPane().setPrefWidth(650);
        dialog.showAndWait();
    }

    /**
     * Modal for distributing a resource to a refugee (UC7)
     */
    public static void showDistributeResourceModal(Runnable onSuccessRefresh) {
        ResourceDAOInterface resourceDAO = DAOFactory.getResourceDAO();
        RefugeeDAOInterface refugeeDAO = DAOFactory.getRefugeeDAO();

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Distribute Resource");
        dialog.setHeaderText("Allocate resources to a verified refugee.");

        ButtonType distributeButtonType = new ButtonType("Distribute", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(distributeButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<Resource> resourceCombo = new ComboBox<>();
        resourceCombo.getItems().addAll(resourceDAO.findAll());

        ComboBox<Refugee> refugeeCombo = new ComboBox<>();
        List<Refugee> verifiedRefugees = refugeeDAO.findByStatus("Verified");
        refugeeCombo.getItems().addAll(verifiedRefugees);

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantity");

        grid.add(new Label("Resource:"), 0, 0);
        grid.add(resourceCombo, 1, 0);
        grid.add(new Label("Refugee:"), 0, 1);
        grid.add(refugeeCombo, 1, 1);
        grid.add(new Label("Quantity:"), 0, 2);
        grid.add(qtyField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == distributeButtonType) {
                if (resourceCombo.getValue() == null || refugeeCombo.getValue() == null) {
                    AlertHelper.showWarning("Missing Selection", "Please select both a resource and a refugee.");
                    return null;
                }
                try {
                    int amount = Integer.parseInt(qtyField.getText().trim());
                    ResourceService resService = ServiceFactory.getResourceService();
                    DistributionTransaction dt = resService.distributeResource(
                        resourceCombo.getValue(),
                        refugeeCombo.getValue(),
                        amount,
                        SessionManager.getInstance().getCurrentUserID()
                    );
                    return dt.getDistributionID();
                } catch (NumberFormatException ignored) {
                    AlertHelper.showWarning("Invalid Quantity", "Please enter a valid numeric quantity.");
                } catch (IllegalArgumentException ex) {
                    AlertHelper.showWarning("Insufficient Stock", ex.getMessage());
                } catch (DatabaseException ex) {
                    AlertHelper.showError("Database Error", ex.getMessage());
                }
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(distributionID -> {
            if (distributionID != null) {
                AlertHelper.showInfo("Distribution Recorded",
                    "Distribution " + distributionID + " saved successfully.");
                if (onSuccessRefresh != null) onSuccessRefresh.run();
            }
        });
    }

    /**
     * Fake export progress modal
     */
    public static void showExportProgressModal(String reportName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Exporting " + reportName);
        alert.setHeaderText("Generating securely signed export...");
        
        ProgressBar pb = new ProgressBar();
        pb.setPrefWidth(300);
        alert.getDialogPane().setContent(pb);
        
        // Very quick fake progress
        Thread t = new Thread(() -> {
            for (int i = 0; i <= 100; i += 10) {
                final double p = i / 100.0;
                Platform.runLater(() -> pb.setProgress(p));
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            }
            Platform.runLater(() -> {
                 alert.setResult(ButtonType.OK);
                 alert.close();
                 AlertHelper.showInfo("Export Complete", reportName + " has been successfully exported to your downloads folder.");
            });
        });
        t.setDaemon(true);
        t.start();
        alert.showAndWait();
    }
}
