package sk.upjs.ics;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.users.User;

import java.util.List;

public class NewDeviceController {

    @FXML private ComboBox<User> ownerComboBox;
    @FXML private ComboBox<Device.DeviceType> typeComboBox;
    @FXML private TextField manufacturerField;
    @FXML private TextField modelField;
    @FXML private TextField serialField;
    @FXML private TextArea descriptionArea;
    @FXML private Label errorLabel;

    private Device createdDevice;

    @FXML
    private void initialize() {
        List<User> customers = DaoFactory.INSTANCE.getUserDao().findAll().stream()
                .filter(u -> u.role() == User.Role.CUSTOMER)
                .toList();
        ownerComboBox.setItems(FXCollections.observableArrayList(customers));
        typeComboBox.setItems(FXCollections.observableArrayList(Device.DeviceType.values()));
        typeComboBox.getSelectionModel().selectFirst();
    }

    public void setPreselectedOwner(User owner) {
        if (owner != null) {
            ownerComboBox.setValue(owner);
        }
    }

    public Device getCreatedDevice() {
        return createdDevice;
    }

    private Device deviceToEdit;

    public void setDeviceToEdit(Device device) {
        this.deviceToEdit = device;
        ownerComboBox.setValue(device.user());
        typeComboBox.setValue(device.deviceType());
        manufacturerField.setText(device.manufacturer());
        modelField.setText(device.model());
        serialField.setText(device.serialNumber() == null ? "" : device.serialNumber());
        descriptionArea.setText(device.description() == null ? "" : device.description());
    }

    @FXML
    private void onSaveClick() {
        User owner = ownerComboBox.getValue();
        Device.DeviceType type = typeComboBox.getValue();
        String manufacturer = manufacturerField.getText().trim();
        String model = modelField.getText().trim();
        String serial = serialField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (owner == null || type == null || manufacturer.isEmpty() || model.isEmpty()) {
            errorLabel.setText("Owner, Device Type, Manufacturer, and Model are required.");
            return;
        }

        Device device = new Device(
                deviceToEdit == null ? null : deviceToEdit.id(),
                owner,
                type,
                manufacturer,
                model,
                serial.isEmpty() ? null : serial,
                description.isEmpty() ? null : description
        );

        try {
            createdDevice = DaoFactory.INSTANCE.getDeviceDao().save(device);
            closeWindow();
        } catch (RuntimeException e) {
            errorLabel.setText("Failed to save device: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) modelField.getScene().getWindow()).close();
    }
}