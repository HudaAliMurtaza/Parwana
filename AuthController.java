package com.parwana.controller;

import com.parwana.db.dao.UserDAOInterface;
import com.parwana.db.factory.DAOFactory;
import com.parwana.exception.DatabaseException;
import com.parwana.model.User;
import com.parwana.util.AlertHelper;
import com.parwana.util.NavigationManager;
import com.parwana.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Controller for auth.fxml — Implements UC12: Authenticate User
 */
public class AuthController {

    @FXML private AnchorPane authRoot;
    @FXML private VBox authLeftPanel;
    @FXML private Label activeNodesLabel;
    @FXML private Label responseTimeLabel;
    @FXML private VBox authRightPanel;
    @FXML private TextField usernameField;
    @FXML private PasswordField credentialKeyField;
    @FXML private CheckBox rememberSessionCheck;
    @FXML private Button loginBtn;
    @FXML private HBox emergencyBypassBox;
    @FXML private HBox authFooterBar;
    @FXML private Label advisoryText;
    @FXML private Label versionBadge;
    @FXML private Label secureNodeBadge;

    // Protected Variation: depend on interface, not concrete class
    private final UserDAOInterface userDAO = DAOFactory.getUserDAO();

    @FXML
    public void initialize() {
        // Wire the login button
        loginBtn.setOnAction(e -> handleLogin());

        // Allow Enter key to trigger login
        credentialKeyField.setOnAction(e -> handleLogin());

        // Emergency bypass (prototype: direct access to command center)
        emergencyBypassBox.setOnMouseClicked(e -> {
            SessionManager.getInstance().setCurrentUser(new User("EMERGENCY", "emergency", "", "Admin", "Active"));
            NavigationManager.navigateTo("command_center.fxml");
        });
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = credentialKeyField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            AlertHelper.showWarning("Validation", "Please enter both username and credential key.");
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);

            if (user != null) {
                // Success — create session and navigate
                SessionManager.getInstance().setCurrentUser(user);
                NavigationManager.navigateTo("command_center.fxml");
            } else {
                // Failure — show error
                AlertHelper.showError("Authentication Failed",
                    "Invalid credentials or account inactive. Please try again.");
                credentialKeyField.clear();
            }
        } catch (DatabaseException ex) {
            AlertHelper.showError("Database Error", ex.getMessage());
        }
    }
}
