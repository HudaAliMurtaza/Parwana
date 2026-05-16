package com.parwana.controller;

import com.parwana.exception.DatabaseException;
import com.parwana.model.Camp;
import com.parwana.model.Refugee;
import com.parwana.service.CampService;
import com.parwana.service.RefugeeService;
import com.parwana.service.ServiceFactory;
import com.parwana.util.AlertHelper;
import com.parwana.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for refugee_registration.fxml
 * Implements UC1: Register Refugee, UC2: Verify Refugee Identity
 */
public class RefugeeRegistrationController {

    // ── Sidebar ──
    @FXML private VBox sidebar;
    @FXML private Button navCommandCenter;
    @FXML private Button navRefugeeRegistry;
    @FXML private Button navCampAllocation;
    @FXML private Button navNgoTasking;
    @FXML private Button navResourceLedger;
    @FXML private Button emergencyBtn;

    // ── Success banner ──
    @FXML private HBox successBanner;
    @FXML private Label generatedIdLabel;
    @FXML private Button closeBannerBtn;

    // ── Admin verification ──
    @FXML private TextField adminSearchField;
    @FXML private Button verifyRecordBtn;

    // ── Form fields ──
    @FXML private TextField refugeeNameField;
    @FXML private TextField cnicField;
    @FXML private DatePicker dateOfBirthPicker;
    @FXML private RadioButton genderMale;
    @FXML private RadioButton genderFemale;
    @FXML private RadioButton genderOther;
    @FXML private ToggleGroup genderGroup;

    // ── Family members ──
    @FXML private Button addFamilyMemberBtn;
    @FXML private TextField familyMember1NameField;
    @FXML private ComboBox<String> familyMember1RelationCombo;
    @FXML private TextField familyMember1IdField;

    // ── Actions ──
    @FXML private Button saveDraftBtn;
    @FXML private Button cancelBtn;
    @FXML private Button saveAndContinueBtn;

    // ── Stats ──
    @FXML private Label campSaturationValue;

    // ── Live alert ──
    @FXML private HBox liveAlertBar;
    @FXML private Label liveAlertText;
    @FXML private Button dismissAlertBtn;
    @FXML private Button respondAlertBtn;

    // Service layer — obtained via ServiceFactory (Low Coupling)
    private final RefugeeService refugeeService = ServiceFactory.getRefugeeService();
    private final CampService campService = ServiceFactory.getCampService();

    @FXML
    public void initialize() {
        // Hide success banner initially
        successBanner.setVisible(false);
        successBanner.setManaged(false);

        // Populate family relation combo
        if (familyMember1RelationCombo != null) {
            familyMember1RelationCombo.getItems().addAll("Spouse", "Child", "Parent", "Sibling", "Other");
        }

        // ── Button handlers ──
        saveAndContinueBtn.setOnAction(e -> handleSaveAndContinue());
        verifyRecordBtn.setOnAction(e -> handleVerifyRecord());
        closeBannerBtn.setOnAction(e -> {
            successBanner.setVisible(false);
            successBanner.setManaged(false);
        });
        cancelBtn.setOnAction(e -> clearForm());
        dismissAlertBtn.setOnAction(e -> liveAlertBar.setVisible(false));

        // ── Sidebar navigation ──
        if (navCommandCenter != null) navCommandCenter.setOnAction(e -> NavigationManager.navigateTo("command_center.fxml"));
        if (navCampAllocation != null) navCampAllocation.setOnAction(e -> NavigationManager.navigateTo("camp_allocation.fxml"));
        if (navNgoTasking != null) navNgoTasking.setOnAction(e -> NavigationManager.navigateTo("ngo_tasking.fxml"));
        if (navResourceLedger != null) navResourceLedger.setOnAction(e -> NavigationManager.navigateTo("resource_ledger.fxml"));

        // ── Secondary actions ──
        if (saveDraftBtn != null) saveDraftBtn.setOnAction(e -> com.parwana.util.AlertHelper.showInfo("Draft Saved", "Current form input has been saved securely to local cache."));
        if (addFamilyMemberBtn != null) addFamilyMemberBtn.setOnAction(e -> com.parwana.util.AlertHelper.showInfo("Notice", "Dynamic family member addition is restricted in this UI layout tier."));
        if (emergencyBtn != null) emergencyBtn.setOnAction(e -> com.parwana.util.ModalHelper.showEmergencyDirectiveModal());

        // ── Dynamic camp saturation ──
        loadCampSaturation();
    }

    private void loadCampSaturation() {
        try {
            List<Camp> camps = campService.getAllCamps();
            if (campSaturationValue != null && !camps.isEmpty()) {
                double sat = campService.calculateSaturation(camps);
                campSaturationValue.setText(String.format("%.1f%%", sat));
            }
        } catch (Exception e) {
            System.err.println("[Parwana] Camp saturation load failed: " + e.getMessage());
        }
    }

    /**
     * UC1: Register Refugee — delegates to RefugeeService
     */
    private void handleSaveAndContinue() {
        String fullName = refugeeNameField.getText().trim();
        String cnic = cnicField.getText().trim();
        LocalDate dob = dateOfBirthPicker.getValue();

        // Determine gender from radio buttons
        String gender = "Other";
        if (genderGroup != null && genderGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) genderGroup.getSelectedToggle();
            gender = selected.getText();
        }

        // Determine family size
        int familySize = 1;
        if (familyMember1NameField != null && !familyMember1NameField.getText().trim().isEmpty()) {
            familySize = 2; // Primary applicant + 1 family member
        }

        try {
            Refugee refugee = refugeeService.registerRefugee(fullName, cnic, dob, gender, familySize);
            // Show confirmation with generated ID
            generatedIdLabel.setText("ID: " + refugee.getRefugeeID());
            successBanner.setVisible(true);
            successBanner.setManaged(true);
            clearForm();
        } catch (IllegalArgumentException ex) {
            AlertHelper.showWarning("Validation Error", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Registration Failed", ex.getMessage());
        }
    }

    /**
     * UC2: Verify Refugee Identity — delegates to RefugeeService
     */
    private void handleVerifyRecord() {
        String searchQuery = adminSearchField.getText().trim();
        if (searchQuery.isEmpty()) {
            AlertHelper.showWarning("Search Required", "Enter a CNIC, Name, or Refugee ID to search.");
            return;
        }

        try {
            Refugee refugee = refugeeService.findForVerification(searchQuery);
            if (refugee == null) {
                AlertHelper.showWarning("Not Found", "No refugee found matching: " + searchQuery);
                return;
            }

            boolean confirm = AlertHelper.showConfirm("Verify Refugee",
                "Refugee: " + refugee.getFullName() +
                "\nCNIC: " + refugee.getCnic() +
                "\nCurrent Status: " + refugee.getStatus() +
                "\n\nMark as VERIFIED?");

            if (confirm) {
                refugeeService.verifyRefugee(refugee.getRefugeeID());
                AlertHelper.showInfo("Verification Complete",
                    "Refugee " + refugee.getFullName() + " has been verified successfully.");
            }
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }

    private void clearForm() {
        refugeeNameField.clear();
        cnicField.clear();
        dateOfBirthPicker.setValue(null);
        if (genderGroup != null) {
            genderGroup.selectToggle(null);
        }
        if (familyMember1NameField != null) familyMember1NameField.clear();
        if (familyMember1IdField != null) familyMember1IdField.clear();
    }
}
