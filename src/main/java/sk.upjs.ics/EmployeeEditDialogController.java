package sk.upjs.ics;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sk.upjs.ics.auth.AuthService;
import sk.upjs.ics.users.User;

public class EmployeeEditDialogController {
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private PasswordField newPasswordField;
    @FXML private Label errorLabel;

    private User employee;

    public void setEmployee(User employee) {
        this.employee = employee;
        firstNameField.setText(employee.firstName());
        lastNameField.setText(employee.lastName());
        phoneField.setText(employee.phone());
        emailField.setText(employee.email() == null ? "" : employee.email());
    }

    @FXML
    private void onSaveClick() {
        try {
            new AuthService().updateEmployee(employee.id(),
                    firstNameField.getText(), lastNameField.getText(),
                    phoneField.getText(), emailField.getText(), newPasswordField.getText());
            close();
        } catch (RuntimeException exception) {
            errorLabel.setText(exception.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        close();
    }

    private void close() {
        ((Stage) firstNameField.getScene().getWindow()).close();
    }
}
