package com.parwana.controller;

import com.parwana.db.dao.*;
import com.parwana.db.factory.DAOFactory;
import com.parwana.exception.DatabaseException;
import com.parwana.model.NGO;
import com.parwana.model.Task;
import com.parwana.service.NgoService;
import com.parwana.service.ServiceFactory;
import com.parwana.util.AlertHelper;
import com.parwana.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Controller for ngo_tasking.fxml
 * Implements UC4: Register NGO, UC5: Assign Relief Task
 */
public class NgoTaskingController {

    // ── Sidebar ──
    @FXML private VBox sidebar;
    @FXML private Button navCommandCenter;
    @FXML private Button navRefugeeRegistry;
    @FXML private Button navCampAllocation;
    @FXML private Button navNgoTasking;
    @FXML private Button navResourceLedger;
    @FXML private Button issueEmergencyDirectiveBtn;

    // ── Top bar ──
    @FXML private TextField directivesSearchField;
    @FXML private Button rapidDeploymentBtn;
    @FXML private Button exportManifestBtn;
    @FXML private Button registerNewNgoBtn;

    // ── NGO Registration form ──
    @FXML private TextField ngoLegalNameField;
    @FXML private TextField ngoLicenseNumberField;
    @FXML private ComboBox<String> ngoCapabilityCombo;
    @FXML private ComboBox<String> ngoResponseTierCombo;
    @FXML private Button submitNgoRegistrationBtn;

    // ── Task Assignment ──
    @FXML private ComboBox<NGO> deployNgoCombo;
    @FXML private Button deferTaskBtn;
    @FXML private Button executeAssignmentBtn;

    // ── Verified Partner List ──
    @FXML private VBox verifiedPartnerList;

    // ── Kanban ──
    @FXML private ProgressBar mobileClinicProgress;

    // ── Alert ──
    @FXML private HBox criticalAlertToast;
    @FXML private Button broadcastAlertBtn;

    @FXML private AnchorPane ngoTaskingRoot;

    // Service layer — obtained via ServiceFactory (Low Coupling)
    private final NgoService ngoService = ServiceFactory.getNgoService();

    @FXML
    public void initialize() {
        // Populate capability options
        if (ngoCapabilityCombo != null) {
            ngoCapabilityCombo.getItems().addAll("Medical", "Transport", "Food", "Shelter",
                "WASH", "Education", "Protection", "Logistics");
        }

        // Populate response tier options
        if (ngoResponseTierCombo != null) {
            ngoResponseTierCombo.getItems().addAll(
                "Tier 1 (Rapid)", "Tier 2 (Standard)", "Tier 3 (Extended)");
        }

        // Populate approved NGOs in the deploy combo
        loadApprovedNGOs();

        // ── Wire buttons ──
        if (navCommandCenter != null) navCommandCenter.setOnAction(e -> NavigationManager.navigateTo("command_center.fxml"));
        if (navRefugeeRegistry != null) navRefugeeRegistry.setOnAction(e -> NavigationManager.navigateTo("refugee_registration.fxml"));
        if (navCampAllocation != null) navCampAllocation.setOnAction(e -> NavigationManager.navigateTo("camp_allocation.fxml"));
        if (navResourceLedger != null) navResourceLedger.setOnAction(e -> NavigationManager.navigateTo("resource_ledger.fxml"));

        submitNgoRegistrationBtn.setOnAction(e -> handleRegisterNGO());
        executeAssignmentBtn.setOnAction(e -> handleAssignTask());

        if (issueEmergencyDirectiveBtn != null) issueEmergencyDirectiveBtn.setOnAction(e -> com.parwana.util.ModalHelper.showEmergencyDirectiveModal());
        if (rapidDeploymentBtn != null) rapidDeploymentBtn.setOnAction(e -> AlertHelper.showInfo("Rapid Deployment", "Activating Global Mercy Ops and Red Cross for immediate deployment to Sector Echo-9."));
        if (exportManifestBtn != null) exportManifestBtn.setOnAction(e -> com.parwana.util.ModalHelper.showExportProgressModal("NGO Capabilities Manifest"));
        if (registerNewNgoBtn != null) registerNewNgoBtn.setOnAction(e -> ngoLegalNameField.requestFocus());

        if (deferTaskBtn != null) {
            deferTaskBtn.setOnAction(e ->
                AlertHelper.showInfo("Deferred", "Task deferred for reassignment."));
        }

        if (broadcastAlertBtn != null) {
            broadcastAlertBtn.setOnAction(e ->
                AlertHelper.showInfo("Broadcast", "Critical alert broadcast to all active nodes."));
        }
    }

    /**
     * UC4: Register NGO — delegates to NgoService
     */
    private void handleRegisterNGO() {
        String legalName = ngoLegalNameField.getText().trim();
        String licenseNumber = ngoLicenseNumberField.getText().trim();
        String capability = ngoCapabilityCombo.getValue();

        try {
            NGO ngo = ngoService.registerNGO(legalName, licenseNumber, capability);
            AlertHelper.showInfo("NGO Registered",
                "\"" + ngo.getOrganizationName() + "\" registered successfully.\nID: " + ngo.getNgoID() + "\nStatus: Approved");
            ngoLegalNameField.clear();
            ngoLicenseNumberField.clear();
            ngoCapabilityCombo.setValue(null);
            ngoResponseTierCombo.setValue(null);
            loadApprovedNGOs();
        } catch (IllegalArgumentException ex) {
            AlertHelper.showWarning("Validation Error", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }

    /**
     * UC5: Assign Relief Task to NGO — delegates to NgoService
     */
    private void handleAssignTask() {
        NGO selectedNGO = deployNgoCombo.getValue();

        if (selectedNGO == null) {
            AlertHelper.showWarning("No NGO Selected", "Please select an approved NGO partner to deploy.");
            return;
        }

        try {
            Task task = ngoService.assignTask(selectedNGO);
            AlertHelper.showInfo("Task Assigned",
                "Task " + task.getTaskID() + " assigned to " + selectedNGO.getOrganizationName() +
                "\nStatus: Assigned");
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }

    private void loadApprovedNGOs() {
        if (deployNgoCombo != null) {
            deployNgoCombo.getItems().clear();
            deployNgoCombo.getItems().addAll(ngoService.getApprovedNGOs());
        }

        if (verifiedPartnerList != null) {
            verifiedPartnerList.getChildren().clear();
            for (NGO ngo : ngoService.getAllNGOs()) {
                javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(12);
                row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 10 0 10 0; -fx-border-color: transparent transparent #f4faff transparent; -fx-border-width: 0 0 1 0;");

                javafx.scene.layout.HBox nameBox = new javafx.scene.layout.HBox(10);
                nameBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                nameBox.setMinWidth(200);
                javafx.scene.layout.HBox.setHgrow(nameBox, javafx.scene.layout.Priority.ALWAYS);

                String initials = ngo.getOrganizationName().length() >= 2 ? ngo.getOrganizationName().substring(0, 2).toUpperCase() : "NG";
                javafx.scene.control.Label icon = new javafx.scene.control.Label(initials);
                String color = ngo.getOrganizationName().length() % 2 == 0 ? "#4a6fa5" : "#1b6c3a";
                icon.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 50%; -fx-min-width: 34px; -fx-min-height: 34px; -fx-alignment: CENTER; -fx-text-fill: #ffffff; -fx-font-weight: 700;");

                javafx.scene.layout.VBox nameTextVbox = new javafx.scene.layout.VBox(2);
                javafx.scene.control.Label nameLbl = new javafx.scene.control.Label(ngo.getOrganizationName());
                nameLbl.getStyleClass().add("headline-sm");
                javafx.scene.control.Label idLbl = new javafx.scene.control.Label("ID: " + ngo.getNgoID());
                idLbl.getStyleClass().add("label-sm");
                nameTextVbox.getChildren().addAll(nameLbl, idLbl);
                nameBox.getChildren().addAll(icon, nameTextVbox);

                javafx.scene.layout.HBox statusBox = new javafx.scene.layout.HBox(6);
                statusBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                statusBox.setMinWidth(140);
                javafx.scene.control.Label sLbl = new javafx.scene.control.Label(ngo.getStatus());
                if (ngo.getStatus().equalsIgnoreCase("Approved")) sLbl.getStyleClass().addAll("chip", "chip-approved");
                else {
                    sLbl.getStyleClass().add("chip");
                    sLbl.setStyle("-fx-background-color: #fce8e8; -fx-text-fill: #b30000;");
                }
                statusBox.getChildren().addAll(new javafx.scene.control.Label(ngo.getStatus().equalsIgnoreCase("Approved") ? "✅" : "🔄"), sLbl);

                javafx.scene.layout.HBox specBox = new javafx.scene.layout.HBox(6);
                specBox.setMinWidth(140);
                javafx.scene.control.Label spLbl = new javafx.scene.control.Label(ngo.getCapability());
                spLbl.getStyleClass().add("chip");
                specBox.getChildren().add(spLbl);

                javafx.scene.control.Label act = new javafx.scene.control.Label("—");
                act.getStyleClass().add("label-sm");
                act.setMinWidth(80);

                row.getChildren().addAll(nameBox, statusBox, specBox, act);
                verifiedPartnerList.getChildren().add(row);
            }
        }
    }
}
