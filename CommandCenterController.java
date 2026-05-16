package com.parwana.controller;

import com.parwana.db.dao.*;
import com.parwana.db.factory.DAOFactory;
import com.parwana.exception.DatabaseException;
import com.parwana.model.RedZoneArea;
import com.parwana.model.Task;
import com.parwana.service.DashboardMetrics;
import com.parwana.service.RedZoneService;
import com.parwana.service.ServiceFactory;
import com.parwana.util.AlertHelper;
import com.parwana.util.AppEventBus;
import com.parwana.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.scene.web.WebEngine;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Controller for command_center.fxml
 * Dashboard metrics + Red-Zone designation (UC10) + navigation hub
 */
public class CommandCenterController {

    // ── Sidebar nav ──
    @FXML private Button navCommandCenter;
    @FXML private Button navRefugeeRegistry;
    @FXML private Button navCampAllocation;
    @FXML private Button navNgoTasking;
    @FXML private Button navResourceLedger;
    @FXML private Button navFundAllocation;
    @FXML private Button issueEmergencyDirectiveBtn;

    // ── Top bar ──
    @FXML private TextField globalSearchField;
    @FXML private Button rapidDeploymentBtn;

    // ── Metrics ──
    @FXML private Label totalRefugeesValue;
    @FXML private Label totalRefugeesDelta;
    @FXML private Label globalFundingValue;
    @FXML private Label globalFundingCapLabel;
    @FXML private Label operationalCampsValue;
    @FXML private Label redZoneDensityValue;

    // ── Red-Zone form ──
    @FXML private Button severityLowBtn;
    @FXML private Button severityHighBtn;
    @FXML private Button severityCritBtn;
    @FXML private Label targetCoordinatesLabel;
    @FXML private Button commitRedZoneBtn;

    // ── Feed ──
    @FXML private Label feedCountBadge;
    @FXML private VBox commandFeedList;
    @FXML private VBox incursionZoneList;
    @FXML private Label personnelEvacLabel;

    // ── HUD bar ──
    @FXML private HBox systemHudBar;
    @FXML private Label hudAlertText;
    @FXML private Label hudNodeTx;
    @FXML private Button viewAllNodesBtn;

    // ── Mapping ──
    @FXML private WebView mapWebView;

    @FXML private AnchorPane commandCenterRoot;
    @FXML private VBox sidebar;

    private String selectedSeverity = "High";

    // Service + DAO interfaces — obtained via factories (Low Coupling)
    private final RedZoneService redZoneService = ServiceFactory.getRedZoneService();
    private final TaskDAOInterface taskDAO = DAOFactory.getTaskDAO();
    private final RedZoneAreaDAOInterface rzDAO = DAOFactory.getRedZoneAreaDAO();

    @FXML
    public void initialize() {
        // ── Load dashboard metrics from DB ──
        loadMetrics();

        // ── Observer Pattern: subscribe to stats_changed for live refresh ──
        AppEventBus.subscribe(AppEventBus.STATS_CHANGED,
            () -> javafx.application.Platform.runLater(this::loadMetrics));

        // ── Initialize Map ──
        if (mapWebView != null) {
            setupInteractiveMap();
        }

        // ── Sidebar navigation ──
        navRefugeeRegistry.setOnAction(e -> NavigationManager.navigateTo("refugee_registration.fxml"));
        navCampAllocation.setOnAction(e -> NavigationManager.navigateTo("camp_allocation.fxml"));
        navNgoTasking.setOnAction(e -> NavigationManager.navigateTo("ngo_tasking.fxml"));
        navResourceLedger.setOnAction(e -> NavigationManager.navigateTo("resource_ledger.fxml"));
        navFundAllocation.setOnAction(e -> NavigationManager.navigateTo("resource_ledger.fxml"));

        // ── Severity buttons ──
        severityLowBtn.setOnAction(e -> selectSeverity("Low", severityLowBtn));
        severityHighBtn.setOnAction(e -> selectSeverity("High", severityHighBtn));
        severityCritBtn.setOnAction(e -> selectSeverity("Critical", severityCritBtn));

        // ── Commit Red-Zone (UC10) ──
        commitRedZoneBtn.setOnAction(e -> handleCommitRedZone());

        // ── Secondary actions ──
        if (rapidDeploymentBtn != null) rapidDeploymentBtn.setOnAction(e -> AlertHelper.showInfo("Rapid Deployment", "Rapid deployment module activated. Awaiting NGO routing parameters..."));
        if (viewAllNodesBtn != null) viewAllNodesBtn.setOnAction(e -> AlertHelper.showInfo("Node Status", "Displaying all 142 integrated operational sector nodes."));
        if (issueEmergencyDirectiveBtn != null) issueEmergencyDirectiveBtn.setOnAction(e -> com.parwana.util.ModalHelper.showEmergencyDirectiveModal());
    }

    private void setupInteractiveMap() {
        WebEngine webEngine = mapWebView.getEngine();
        java.net.URL url = getClass().getResource("/com/parwana/web/map.html");
        if (url != null) {
            webEngine.load(url.toExternalForm());
            webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                    webEngine.executeScript("addRedZoneMarker(35.2227, 72.4258, 'Swat Valley Flash Flood');");
                    webEngine.executeScript("addRedZoneMarker(24.7561, 67.9621, 'Tharparkar Drought Zone');");
                    webEngine.executeScript("addRedZoneMarker(26.4254, 67.8687, 'Dadu-Sehwan Indundation');");
                    webEngine.executeScript("fitBounds();");
                }
            });
        } else {
            System.err.println("Could not find /com/parwana/web/map.html");
        }
    }

    private void loadMetrics() {
        try {
            DashboardMetrics metrics = redZoneService.loadDashboardMetrics();

            NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
            totalRefugeesValue.setText(nf.format(metrics.getRefugeeCount()));

            double totalFunding = metrics.getTotalFunding();
            if (totalFunding >= 1_000_000_000) {
                globalFundingValue.setText(String.format("$%.1fB", totalFunding / 1_000_000_000));
            } else if (totalFunding >= 1_000_000) {
                globalFundingValue.setText(String.format("$%.1fM", totalFunding / 1_000_000));
            } else {
                globalFundingValue.setText(String.format("$%,.0f", totalFunding));
            }

            operationalCampsValue.setText(String.valueOf(metrics.getCampCount()));
            redZoneDensityValue.setText(metrics.getRedZoneCount() + " Active");
            
            // Dynamic UI lists rendering
            if (commandFeedList != null) {
                commandFeedList.getChildren().clear();
                List<Task> tasks = taskDAO.findAll();
                if (feedCountBadge != null) feedCountBadge.setText(String.valueOf(tasks.size()));
                for (Task t : tasks) {
                    javafx.scene.layout.VBox feedItem = new javafx.scene.layout.VBox(4);
                    feedItem.getStyleClass().add("feed-item");
                    feedItem.setStyle("-fx-padding: 12 16 12 16;");
                    javafx.scene.layout.HBox header = new javafx.scene.layout.HBox(4);
                    javafx.scene.control.Label dot = new javafx.scene.control.Label("●");
                    String dotColor = t.getStatus().equals("Completed") ? "#1b6c3a" : t.getStatus().equals("In_Progress") ? "#e68a00" : "#003178";
                    dot.setStyle("-fx-text-fill: " + dotColor + "; -fx-font-size: 8px; -fx-padding: 4 0 0 0;");
                    javafx.scene.text.TextFlow tf = new javafx.scene.text.TextFlow();
                    javafx.scene.layout.HBox.setHgrow(tf, javafx.scene.layout.Priority.ALWAYS);
                    javafx.scene.text.Text act1 = new javafx.scene.text.Text(t.getNgoID() + " ");
                    act1.getStyleClass().add("feed-actor");
                    javafx.scene.text.Text act2 = new javafx.scene.text.Text(t.getDescription());
                    act2.getStyleClass().add("body-md");
                    javafx.scene.text.Text statusTag = new javafx.scene.text.Text(" [" + t.getStatus().replace("_", " ") + "]");
                    statusTag.setStyle("-fx-fill: " + dotColor + "; -fx-font-weight: 700;");
                    tf.getChildren().addAll(act1, act2, statusTag);
                    header.getChildren().addAll(dot, tf);
                    String timeStr = t.getStartDate() != null ? t.getStartDate().toString() : "Pending";
                    javafx.scene.control.Label time = new javafx.scene.control.Label(timeStr + " → " + (t.getExpectedCompletion() != null ? t.getExpectedCompletion().toString() : "TBD"));
                    time.getStyleClass().add("feed-time");
                    time.setStyle("-fx-padding: 0 0 0 14;");
                    feedItem.getChildren().addAll(header, time);
                    commandFeedList.getChildren().add(feedItem);
                }
            }

            if (incursionZoneList != null) {
                incursionZoneList.getChildren().clear();
                List<RedZoneArea> zones = rzDAO.findAll();
                java.text.NumberFormat nfPop = java.text.NumberFormat.getNumberInstance(Locale.US);
                for (RedZoneArea rz : zones) {
                    javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(16);
                    row.setStyle("-fx-padding: 18 20 18 20;");
                    row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    
                    javafx.scene.layout.VBox iconBox = new javafx.scene.layout.VBox();
                    String iconBg = rz.getSeverityLevel().equalsIgnoreCase("Critical") ? "#ffe4e4" : rz.getSeverityLevel().equalsIgnoreCase("High") ? "#fff3e0" : "#e9f6fd";
                    iconBox.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 10px; -fx-min-width: 40px; -fx-min-height: 40px; -fx-alignment: CENTER;");
                    String iconChar = rz.getSeverityLevel().equalsIgnoreCase("Critical") ? "🔴" : rz.getSeverityLevel().equalsIgnoreCase("High") ? "🟠" : "🟡";
                    javafx.scene.control.Label icL = new javafx.scene.control.Label(iconChar);
                    icL.setStyle("-fx-font-size: 16px;");
                    iconBox.getChildren().add(icL);
                    
                    javafx.scene.layout.VBox textBox = new javafx.scene.layout.VBox(4);
                    javafx.scene.layout.HBox.setHgrow(textBox, javafx.scene.layout.Priority.ALWAYS);
                    javafx.scene.control.Label titleL = new javafx.scene.control.Label(rz.getAreaName());
                    titleL.getStyleClass().add("headline-sm");
                    javafx.scene.control.Label detailL = new javafx.scene.control.Label(rz.getHazardDetails());
                    detailL.getStyleClass().add("label-sm");
                    detailL.setWrapText(true);
                    javafx.scene.layout.HBox pInfo = new javafx.scene.layout.HBox(8);
                    pInfo.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    javafx.scene.control.Label popL = new javafx.scene.control.Label("👥 " + nfPop.format(rz.getAffectedPopulation()) + " affected");
                    popL.getStyleClass().add("label-sm");
                    javafx.scene.control.Label pDot = new javafx.scene.control.Label("●");
                    String sevColor = rz.getSeverityLevel().equalsIgnoreCase("Critical") ? "#9d0011" : rz.getSeverityLevel().equalsIgnoreCase("High") ? "#e68a00" : "#4a6fa5";
                    pDot.setStyle("-fx-text-fill: " + sevColor + "; -fx-font-size: 8px;");
                    javafx.scene.control.Label sevL = new javafx.scene.control.Label(rz.getSeverityLevel().toUpperCase());
                    sevL.getStyleClass().add("label-sm");
                    sevL.setStyle("-fx-text-fill: " + sevColor + "; -fx-font-weight: 700;");
                    pInfo.getChildren().addAll(popL, pDot, sevL);
                    textBox.getChildren().addAll(titleL, detailL, pInfo);
                    
                    javafx.scene.control.Button defBtn = new javafx.scene.control.Button("DEFER");
                    defBtn.getStyleClass().add("btn-secondary");
                    javafx.scene.control.Button depBtn = new javafx.scene.control.Button("DEPLOY");
                    depBtn.getStyleClass().add("btn-primary");
                    depBtn.setStyle("-fx-background-color: #9d0011; -fx-text-fill: white;");
                    
                    row.getChildren().addAll(iconBox, textBox, defBtn, depBtn);
                    incursionZoneList.getChildren().add(row);
                    
                    javafx.scene.control.Separator sep = new javafx.scene.control.Separator();
                    sep.getStyleClass().add("separator");
                    sep.setStyle("-fx-padding: 0 20 0 20;");
                    incursionZoneList.getChildren().add(sep);
                }
            }

        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        } catch (Exception e) {
            System.err.println("[Parwana] Failed to load metrics: " + e.getMessage());
        }
    }

    private void selectSeverity(String level, Button activeBtn) {
        selectedSeverity = level;
        severityLowBtn.getStyleClass().removeAll("btn-primary");
        severityHighBtn.getStyleClass().removeAll("btn-primary");
        severityCritBtn.getStyleClass().removeAll("btn-primary");
        if (!severityLowBtn.getStyleClass().contains("btn-secondary")) severityLowBtn.getStyleClass().add("btn-secondary");
        if (!severityHighBtn.getStyleClass().contains("btn-secondary")) severityHighBtn.getStyleClass().add("btn-secondary");
        if (!severityCritBtn.getStyleClass().contains("btn-secondary")) severityCritBtn.getStyleClass().add("btn-secondary");
        activeBtn.getStyleClass().removeAll("btn-secondary");
        if (!activeBtn.getStyleClass().contains("btn-primary")) activeBtn.getStyleClass().add("btn-primary");
    }

    private void handleCommitRedZone() {
        try {
            String coordinates = targetCoordinatesLabel.getText();
            String areaName = "Zone " + redZoneService.generateNextID() + " (" + coordinates + ")";

            RedZoneArea rz = redZoneService.commitRedZone(areaName, selectedSeverity);
            AlertHelper.showInfo("Red-Zone Committed",
                "Area " + rz.getAreaName() + " marked as " + selectedSeverity + " severity.");
            loadMetrics();
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }
}
