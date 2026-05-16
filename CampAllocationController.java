package com.parwana.controller;

import com.parwana.exception.DatabaseException;
import com.parwana.model.Camp;
import com.parwana.model.Refugee;
import com.parwana.service.CampService;
import com.parwana.service.ServiceFactory;
import com.parwana.util.AlertHelper;
import com.parwana.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Controller for camp_allocation.fxml
 * Implements UC3: Allocate Camp to Refugee, UC11: Update Camp Capacity
 */
public class CampAllocationController {

    @FXML private AnchorPane campAllocationRoot;
    @FXML private VBox sidebar;

    // ── Navigation ──
    @FXML private Button navCommandCenter;
    @FXML private Button navRefugeeRegistry;
    @FXML private Button navCampAllocation;
    @FXML private Button navNgoTasking;
    @FXML private Button navResourceLedger;
    @FXML private Button navFundAllocation;

    // ── Allocation form ──
    @FXML private ComboBox<Refugee> refugeeCombo;
    @FXML private ComboBox<Camp> campCombo;
    @FXML private Button allocateBtn;
    @FXML private Label allocationStatusLabel;

    // ── Capacity update ──
    @FXML private ComboBox<Camp> capacityCampCombo;
    @FXML private TextField newCapacityField;
    @FXML private Button updateCapacityBtn;
    @FXML private Label currentCapacityLabel;

    // ── Directory List ──
    @FXML private VBox campDirectoryList;

    // ── Stats tiles ──
    @FXML private Label totalCampsValue;
    @FXML private Label overallSaturationValue;

    // Service layer — obtained via ServiceFactory (Low Coupling)
    private final CampService campService = ServiceFactory.getCampService();

    @FXML
    public void initialize() {
        // ── Navigation ──
        if (navCommandCenter != null) navCommandCenter.setOnAction(e -> NavigationManager.navigateTo("command_center.fxml"));
        if (navRefugeeRegistry != null) navRefugeeRegistry.setOnAction(e -> NavigationManager.navigateTo("refugee_registration.fxml"));
        if (navNgoTasking != null) navNgoTasking.setOnAction(e -> NavigationManager.navigateTo("ngo_tasking.fxml"));
        if (navResourceLedger != null) navResourceLedger.setOnAction(e -> NavigationManager.navigateTo("resource_ledger.fxml"));
        if (navFundAllocation != null) navFundAllocation.setOnAction(e -> NavigationManager.navigateTo("resource_ledger.fxml"));

        // Load verified refugees and camps
        loadRefugees();
        loadCamps();

        // Wire camp combo to show current capacity
        if (capacityCampCombo != null) {
            capacityCampCombo.setOnAction(e -> {
                Camp selected = capacityCampCombo.getValue();
                if (selected != null) {
                    currentCapacityLabel.setText("Current: " + selected.getOccupancy() + "/" + selected.getCapacity());
                }
            });
        }

        // Wire allocation button (UC3)
        allocateBtn.setOnAction(e -> handleAllocate());

        // Wire capacity update button (UC11)
        updateCapacityBtn.setOnAction(e -> handleUpdateCapacity());
    }

    /**
     * UC3: Allocate Camp to Refugee — delegates to CampService
     */
    private void handleAllocate() {
        Refugee refugee = refugeeCombo.getValue();
        Camp camp = campCombo.getValue();

        if (refugee == null || camp == null) {
            AlertHelper.showWarning("Selection Required", "Please select both a refugee and a camp.");
            return;
        }

        try {
            campService.allocateRefugeeToCamp(refugee, camp);
            allocationStatusLabel.setText("✅ " + refugee.getFullName() + " assigned to " + camp.getCampName());
            AlertHelper.showInfo("Allocation Complete",
                refugee.getFullName() + " has been assigned to " + camp.getCampName() + ".");
            loadRefugees();
            loadCamps();
        } catch (IllegalArgumentException ex) {
            AlertHelper.showError("No Capacity", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }

    /**
     * UC11: Update Camp Capacity — delegates to CampService
     */
    private void handleUpdateCapacity() {
        Camp camp = capacityCampCombo.getValue();
        String capStr = newCapacityField.getText().trim();

        if (camp == null) {
            AlertHelper.showWarning("No Camp", "Please select a camp to update.");
            return;
        }

        int newCapacity;
        try {
            newCapacity = Integer.parseInt(capStr);
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Invalid Input", "Please enter a valid positive number.");
            return;
        }

        try {
            campService.updateCampCapacity(camp, newCapacity);
            AlertHelper.showInfo("Capacity Updated",
                camp.getCampName() + " capacity updated to " + newCapacity + ".");
            newCapacityField.clear();
            loadCamps();
        } catch (IllegalArgumentException ex) {
            AlertHelper.showError("Invalid Capacity", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }

    private void loadRefugees() {
        if (refugeeCombo != null) {
            refugeeCombo.getItems().clear();
            List<Refugee> verified = campService.getVerifiedRefugees();
            refugeeCombo.getItems().addAll(verified);
            refugeeCombo.setButtonCell(new ListCell<Refugee>() {
                @Override protected void updateItem(Refugee r, boolean empty) {
                    super.updateItem(r, empty);
                    setText(empty || r == null ? "" : r.getFullName() + " [" + r.getRefugeeID() + "]");
                }
            });
            refugeeCombo.setCellFactory(lv -> new ListCell<Refugee>() {
                @Override protected void updateItem(Refugee r, boolean empty) {
                    super.updateItem(r, empty);
                    setText(empty || r == null ? "" : r.getFullName() + " [" + r.getRefugeeID() + "]");
                }
            });
        }
    }

    private void loadCamps() {
        List<Camp> camps = campService.getAllCamps();

        // Update stat tiles
        if (totalCampsValue != null) totalCampsValue.setText(String.valueOf(camps.size()));
        if (overallSaturationValue != null && !camps.isEmpty()) {
            double sat = campService.calculateSaturation(camps);
            overallSaturationValue.setText(String.format("%.1f%%", sat));
        }
        if (campCombo != null) {
            campCombo.getItems().clear();
            campCombo.getItems().addAll(camps);
        }
        if (capacityCampCombo != null) {
            capacityCampCombo.getItems().clear();
            capacityCampCombo.getItems().addAll(camps);
        }

        // Render dynamic directory list
        if (campDirectoryList != null) {
            campDirectoryList.getChildren().clear();
            for (Camp c : camps) {
                javafx.scene.layout.HBox row = new javafx.scene.layout.HBox();
                row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 14 0 14 0; -fx-border-color: transparent transparent #f4faff transparent; -fx-border-width: 0 0 1 0;");

                Label nameLbl = new Label(c.getCampName());
                nameLbl.getStyleClass().add("body-md");
                nameLbl.setMinWidth(150);
                javafx.scene.layout.HBox.setHgrow(nameLbl, javafx.scene.layout.Priority.ALWAYS);

                Label locLbl = new Label(c.getLocation());
                locLbl.getStyleClass().add("body-md");
                locLbl.setMinWidth(140);

                Label occLbl = new Label(c.getOccupancy() + " / " + c.getCapacity());
                occLbl.getStyleClass().add("body-md");
                occLbl.setMinWidth(100);

                String status = c.getOccupancy() >= c.getCapacity() ? "FULL" : "ACTIVE";
                Label statusLbl = new Label(status);
                if (status.equals("ACTIVE")) {
                    statusLbl.getStyleClass().addAll("chip", "chip-approved");
                } else {
                    statusLbl.getStyleClass().addAll("chip");
                    statusLbl.setStyle("-fx-background-color: #fce8e8; -fx-text-fill: #b30000;");
                }
                statusLbl.setMinWidth(80);

                row.getChildren().addAll(nameLbl, locLbl, occLbl, statusLbl);
                campDirectoryList.getChildren().add(row);
            }
        }
    }
}
