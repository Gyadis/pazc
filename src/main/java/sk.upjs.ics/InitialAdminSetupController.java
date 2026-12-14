package sk.upjs.ics;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sk.upjs.ics.auth.AuthService;

public class InitialAdminSetupController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;

    @FXML
    private void onSaveClick() {
        String password = passwordField.getText();
        if (!password.equals(confirmPasswordField.getText())) {
            errorLabel.setText("Passwords do not match.");
            return;
        }
        try {
            new AuthService().setInitialAdminPassword(emailField.getText(), password);
            ((Stage) emailField.getScene().getWindow()).close();
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        ((Stage) emailField.getScene().getWindow()).close();
    }
}
