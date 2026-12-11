package sk.upjs.ics;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.users.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class NewRequestController {

    @FXML private ComboBox<User> customerComboBox;
    @FXML private ComboBox<Device> deviceComboBox;
    @FXML private ComboBox<ServiceRequest.Priority> priorityComboBox;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private Label errorLabel;

    private List<Device> allDevices;

    @FXML
    private void initialize() {
        List<User> customers = DaoFactory.INSTANCE.getUserDao().findAll().stream()
                .filter(u -> u.role() == User.Role.CUSTOMER)
                .toList();
        customerComboBox.setItems(FXCollections.observableArrayList(customers));

        allDevices = DaoFactory.INSTANCE.getDeviceDao().findAll();
        customerComboBox.valueProperty().addListener((obs, oldUser, selectedUser) -> {
            if (selectedUser != null) {
                List<Device> userDevices = allDevices.stream()
                        .filter(d -> d.user().id().equals(selectedUser.id()))
                        .toList();
                deviceComboBox.setItems(FXCollections.observableArrayList(userDevices));
                if (!userDevices.isEmpty()) {
                    deviceComboBox.getSelectionModel().selectFirst();
                }
            } else {
                deviceComboBox.getItems().clear();
            }
        });

        priorityComboBox.setItems(FXCollections.observableArrayList(ServiceRequest.Priority.values()));
        priorityComboBox.setValue(ServiceRequest.Priority.NORMAL);

    }

    @FXML
    public void onSaveClick() {
        User customer = customerComboBox.getValue();
        Device device = deviceComboBox.getValue();
        ServiceRequest.Priority priority = priorityComboBox.getValue();
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (customer == null || device == null || title.isEmpty() || description.isEmpty()) {
            errorLabel.setText("Please fill in all fields (Customer, Device, Title, and Description).");
            return;
        }

        ServiceRequest newRequest = new ServiceRequest(
                null,
                customer,
                null,
                device,
                title,
                description,
                null,
                ServiceRequest.Status.RECEIVED,
                priority,
                LocalDateTime.now(),
                null,
                BigDecimal.ZERO
        );

        DaoFactory.INSTANCE.getServiceRequestDao().save(newRequest);
        closeWindow();
    }

    @FXML
    private void onCancelClick() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }

}
