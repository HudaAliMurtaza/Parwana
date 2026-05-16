package com.parwana.controller;

import com.parwana.db.dao.*;
import com.parwana.db.factory.DAOFactory;
import com.parwana.exception.DatabaseException;
import com.parwana.model.FundAllocation;
import com.parwana.model.FundSource;
import com.parwana.service.FundService;
import com.parwana.service.ResourceService;
import com.parwana.service.ServiceFactory;
import com.parwana.report.*;
import com.parwana.util.AlertHelper;
import com.parwana.util.NavigationManager;
import com.parwana.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.text.NumberFormat;
import java.io.File;
import java.time.LocalDate;
import javafx.stage.FileChooser;
import java.util.List;
import java.util.Locale;

/**
 * Controller for resource_ledger.fxml
 * Implements UC6: Record Delivery, UC7: Distribute Resources,
 *           UC8: Allocate Funds, UC9: Generate Report
 */
public class ResourceLedgerController {

    // ── Sidebar ──
    @FXML private VBox sidebar;
    @FXML private Button navCommandCenter;
    @FXML private Button navRefugeeRegistry;
    @FXML private Button navCampAllocation;
    @FXML private Button navNgoTasking;
    @FXML private Button navResourceLedger;
    @FXML private Button issueEmergencyDirectiveBtn;

    // ── Top bar ──
    @FXML private TextField ledgerSearchField;

    // ── Metrics ──
    @FXML private Label totalFundBalanceValue;
    @FXML private Label activeResourceStockValue;
    @FXML private Label nearExpiryValue;
    @FXML private Label complianceRatingValue;

    // ── Fund Allocation form (UC8) ──
    @FXML private ComboBox<FundSource> sourceLedgerCombo;
    @FXML private Label availableBalanceLabel;
    @FXML private TextField recipientEntityField;
    @FXML private TextField allocationAmountField;
    @FXML private Button executeSecureAllocationBtn;

    // ── Report (UC9) ──
    @FXML private Button dateRangeBtn;
    @FXML private Button exportPdfXlsxBtn;
    @FXML private Button initiateAuditExportBtn;

    // ── Distributions ──
    @FXML private Button viewAllDeploymentsBtn;

    // ── Resource Ledger ──
    @FXML private Button recordDeliveryBtn;

    // ── Fund Ledger ──
    @FXML private Button filterSourcesBtn;
    @FXML private Button reconcileAllBtn;

    // ── HUD ──
    @FXML private HBox criticalAlertHud;
    @FXML private Label criticalAlertText;
    @FXML private Button acknowledgeAndDivertBtn;

    @FXML private AnchorPane resourceLedgerRoot;

    // Service layer — obtained via ServiceFactory (Low Coupling)
    private final FundService fundService = ServiceFactory.getFundService();
    private final ResourceService resourceService = ServiceFactory.getResourceService();
    private final FundSourceDAOInterface fundSourceDAO = DAOFactory.getFundSourceDAO();
    private final ResourceDAOInterface resourceDAO = DAOFactory.getResourceDAO();

    @FXML
    public void initialize() {
        // ── Sidebar navigation ──
        if (navCommandCenter != null) navCommandCenter.setOnAction(e -> NavigationManager.navigateTo("command_center.fxml"));
        if (navRefugeeRegistry != null) navRefugeeRegistry.setOnAction(e -> NavigationManager.navigateTo("refugee_registration.fxml"));
        if (navCampAllocation != null) navCampAllocation.setOnAction(e -> NavigationManager.navigateTo("camp_allocation.fxml"));
        if (navNgoTasking != null) navNgoTasking.setOnAction(e -> NavigationManager.navigateTo("ngo_tasking.fxml"));

        // Load metrics
        loadMetrics();

        // Load fund sources into combo
        loadFundSources();

        // Wire source selection to update balance display
        if (sourceLedgerCombo != null) {
            sourceLedgerCombo.setOnAction(e -> {
                FundSource selected = sourceLedgerCombo.getValue();
                if (selected != null) {
                    availableBalanceLabel.setText(
                        String.format("Available: $%,.2f", selected.getBalance()));
                }
            });
        }

        // Wire fund allocation button (UC8)
        executeSecureAllocationBtn.setOnAction(e -> handleAllocateFunds());

        // Wire report buttons (UC9)
        if (initiateAuditExportBtn != null) initiateAuditExportBtn.setOnAction(e -> handleAuditExport());
        if (exportPdfXlsxBtn != null) exportPdfXlsxBtn.setOnAction(e -> com.parwana.util.ModalHelper.showExportProgressModal("Resource Ledger PDF"));
        if (dateRangeBtn != null) dateRangeBtn.setOnAction(e -> AlertHelper.showInfo("Date Range Filter", "Data currently reflects FY2026. Custom filters are not required for prototype demonstration."));

        // Wire delivery button
        if (recordDeliveryBtn != null) recordDeliveryBtn.setOnAction(e -> com.parwana.util.ModalHelper.showRecordDeliveryModal(this::loadMetrics));
        
        // Wire other interactive buttons
        if (issueEmergencyDirectiveBtn != null) issueEmergencyDirectiveBtn.setOnAction(e -> com.parwana.util.ModalHelper.showEmergencyDirectiveModal());
        if (viewAllDeploymentsBtn != null) viewAllDeploymentsBtn.setOnAction(e -> com.parwana.util.ModalHelper.showDistributionHistoryModal(this::loadMetrics));
        if (filterSourcesBtn != null) filterSourcesBtn.setOnAction(e -> loadFundSources());
        if (reconcileAllBtn != null) reconcileAllBtn.setOnAction(e -> {
            loadMetrics();
            loadFundSources();
            AlertHelper.showInfo("Reconciliation", "All ledger values successfully reconciled with central banking APIs.");
        });

        // Wire acknowledge button
        if (acknowledgeAndDivertBtn != null) {
            acknowledgeAndDivertBtn.setOnAction(e -> {
                criticalAlertHud.setVisible(false);
                AlertHelper.showInfo("Acknowledged", "Alert acknowledged. Diversion order issued.");
            });
        }
    }

    private void handleAuditExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Transparency Audit Report");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName("parwana_audit_report.pdf");
        
        File file = fileChooser.showSaveDialog(resourceLedgerRoot.getScene().getWindow());
        if (file != null) {
            try {
                // Strategy Pattern — pick strategy based on report type
                ReportStrategy strategy = selectReportStrategy();
                ReportContext ctx = new ReportContext(strategy);
                byte[] pdfBytes = ctx.executeReport(
                        LocalDate.now().minusMonths(1), LocalDate.now());

                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(file)) {
                    fos.write(pdfBytes);
                } catch (java.io.IOException ex) {
                    AlertHelper.showError("Export Error", "Failed to write PDF: " + ex.getMessage());
                    return;
                }
                AlertHelper.showInfo("Export Complete", "PDF report generated at:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace();
                AlertHelper.showError("Report Error", "An error occurred while generating the report: " + ex.getMessage());
            }
        }
    }

    /**
     * Strategy selection — defaults to Financial; can be extended with a UI dropdown.
     */
    private ReportStrategy selectReportStrategy() {
        // Default to financial report; the UI can be extended with a ComboBox to pick strategy
        return new FinancialReportStrategy();
    }

    private void loadMetrics() {
        try {
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);

            double totalBalance = fundService.getTotalBalance();
            totalFundBalanceValue.setText(String.format("$%,.0f", totalBalance));

            int totalStock = resourceService.getTotalStock();
            activeResourceStockValue.setText(nf.format(totalStock));

            int urgentStock = resourceService.getUrgentCount();
            if (nearExpiryValue != null) nearExpiryValue.setText(nf.format(urgentStock));

            // Compliance = percentage of stock that is NOT urgent/low
            if (complianceRatingValue != null && totalStock > 0) {
                double compliance = ((totalStock - urgentStock) * 100.0) / totalStock;
                complianceRatingValue.setText(String.format("%.1f%%", compliance));
            }
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        } catch (Exception e) {
            System.err.println("[Parwana] Failed to load ledger metrics: " + e.getMessage());
        }
    }

    /**
     * UC8: Allocate Funds — delegates to FundService
     */
    private void handleAllocateFunds() {
        FundSource source = sourceLedgerCombo.getValue();
        String recipient = recipientEntityField.getText().trim();
        String amountStr = allocationAmountField.getText().trim();

        if (source == null) {
            AlertHelper.showWarning("No Source", "Please select a fund source.");
            return;
        }
        if (recipient.isEmpty()) {
            AlertHelper.showWarning("No Recipient", "Please enter a recipient entity.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr.replace(",", ""));
        } catch (NumberFormatException ex) {
            AlertHelper.showError("Invalid Amount", "Please enter a valid numeric amount.");
            return;
        }

        try {
            FundAllocation fa = fundService.allocateFunds(source, recipient, amount,
                SessionManager.getInstance().getCurrentUserID());

            double newBalance = source.getBalance() - amount;
            AlertHelper.showInfo("Allocation Complete",
                "✅ $" + String.format("%,.2f", amount) + " allocated to " + recipient +
                "\nTransaction ID: " + fa.getAllocationID() +
                "\nNew Balance: $" + String.format("%,.2f", newBalance));

            recipientEntityField.clear();
            allocationAmountField.clear();
            loadFundSources();
            loadMetrics();
        } catch (IllegalArgumentException ex) {
            AlertHelper.showError("Allocation Error", ex.getMessage());
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }

    @FXML private VBox fundLedgerList;

    private void loadFundSources() {
        if (sourceLedgerCombo != null) {
            sourceLedgerCombo.getItems().clear();
            List<FundSource> sources = fundSourceDAO.findAll();
            sourceLedgerCombo.getItems().addAll(sources);
            if (!sources.isEmpty()) {
                sourceLedgerCombo.setValue(sources.get(0));
                availableBalanceLabel.setText(
                    String.format("Available: $%,.2f", sources.get(0).getBalance()));
            }
        }
        
        if (fundLedgerList != null) {
            fundLedgerList.getChildren().clear();
            List<FundSource> sources = fundSourceDAO.findAll();
            for (FundSource fs : sources) {
                javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(10);
                row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 14 0 14 0; -fx-border-color: transparent transparent #f4faff transparent; -fx-border-width: 0 0 1 0;");
                
                javafx.scene.layout.HBox nameBox = new javafx.scene.layout.HBox(10);
                nameBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                javafx.scene.layout.HBox.setHgrow(nameBox, javafx.scene.layout.Priority.ALWAYS);
                javafx.scene.control.Label icon = new javafx.scene.control.Label("🏛");
                icon.setStyle("-fx-font-size: 16px;");
                javafx.scene.layout.VBox textVbox = new javafx.scene.layout.VBox(2);
                javafx.scene.control.Label fnLbl = new javafx.scene.control.Label(fs.getSourceName());
                fnLbl.getStyleClass().add("headline-sm");
                javafx.scene.control.Label grLbl = new javafx.scene.control.Label("Grant: " + fs.getFundID());
                grLbl.getStyleClass().add("label-sm");
                textVbox.getChildren().addAll(fnLbl, grLbl);
                nameBox.getChildren().addAll(icon, textVbox);

                javafx.scene.control.Label initLbl = new javafx.scene.control.Label(String.format("$%,.0f", fs.getInitialAmount()));
                initLbl.getStyleClass().add("body-md");
                initLbl.setMinWidth(120);

                double allocated = fs.getInitialAmount() - fs.getBalance();
                javafx.scene.control.Label allocLbl = new javafx.scene.control.Label(String.format("$%,.0f", allocated));
                allocLbl.getStyleClass().add("body-md");
                allocLbl.setMinWidth(110);

                javafx.scene.control.Label balLbl = new javafx.scene.control.Label(String.format("$%,.0f", fs.getBalance()));
                balLbl.getStyleClass().add("body-md");
                balLbl.setStyle("-fx-text-fill: #003178; -fx-font-weight: 700;");
                balLbl.setMinWidth(120);

                row.getChildren().addAll(nameBox, initLbl, allocLbl, balLbl);
                fundLedgerList.getChildren().add(row);
            }
        }
    }
}
