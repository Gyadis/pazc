package sk.upjs.ics;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sk.upjs.ics.auth.AuthService;
import sk.upjs.ics.auth.Session;

public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button initialSetupButton;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        try {
            initialSetupButton.setDisable(!authService.isInitialAdminSetupAvailable());
        } catch (RuntimeException e) {
            initialSetupButton.setDisable(true);
            errorLabel.setText("Database setup is required before login. Check the authentication migration SQL.");
        }
    }

    @FXML
    private void onLoginClick() {
        authService.authenticate(emailField.getText(), passwordField.getText()).ifPresentOrElse(user -> {
            Session.setCurrentUser(user);
            openDashboard();
        }, () -> errorLabel.setText("Invalid email or password, or this account has no access."));
    }

    @FXML
    private void onInitialSetupClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/InitialAdminSetup.fxml"));
            Stage dialog = new Stage();
            dialog.setTitle("Initial administrator setup");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(emailField.getScene().getWindow());
            dialog.setScene(new Scene(loader.load()));
            dialog.showAndWait();
            initialSetupButton.setDisable(!authService.isInitialAdminSetupAvailable());
        } catch (Exception e) {
            errorLabel.setText("Could not open administrator setup: " + e.getMessage());
        }
    }

    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/MainDashboard.fxml"));
            Scene scene = new Scene(loader.load(), 1100, 700);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle("TechFix - Service Center");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setWidth(1100);
            stage.setHeight(700);
            stage.centerOnScreen();
        } catch (Exception e) {
            Session.clear();
            errorLabel.setText("Could not open the application: " + e.getMessage());
        }
    }
}
