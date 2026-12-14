package sk.upjs.ics;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sk.upjs.ics.users.User;

public class NewCustomerController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private Label errorLabel;
    @FXML private Label formTitle;
    @FXML private Button saveButton;

    private User createdCustomer;
    private User customerToEdit;

    public void setCustomerToEdit(User customer) {
        this.customerToEdit = customer;
        formTitle.setText("Edit Customer");
        saveButton.setText("Save changes");
        firstNameField.setText(customer.firstName());
        lastNameField.setText(customer.lastName());
        phoneField.setText(customer.phone());
        emailField.setText(customer.email() == null ? "" : customer.email());
    }

    public User getCreatedCustomer() {
        return createdCustomer;
    }

    @FXML
    private void onSaveClick() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty()) {
            showError("Please fill in first name, last name and phone.");
            return;
        }

        if (firstName.length() > 30 || lastName.length() > 30) {
            showError("First name and last name must not exceed 30 characters.");
            return;
        }

        if (phone.length() > 20) {
            showError("Phone must not exceed 20 characters.");
            return;
        }

        if (!phone.matches("^\\+?[0-9]{9,15}$")) {
            showError("Please enter a valid phone number.");
            return;
        }

        if (email.length() > 60) {
            showError("Email must not exceed 60 characters.");
            return;
        }

        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            showError("Please enter a valid email address.");
            return;
        }

        User customer = new User(
                customerToEdit == null ? null : customerToEdit.id(),
                firstName,
                lastName,
                phone,
                email.isEmpty() ? null : email,
                User.Role.CUSTOMER
        );

        try {
            createdCustomer = DaoFactory.INSTANCE.getUserDao().save(customer);
            closeWindow();
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showError("Could not save the customer: " + exception.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        closeWindow();
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    private void closeWindow() {
        Stage stage = (Stage) firstNameField.getScene().getWindow();
        stage.close();
    }
}
