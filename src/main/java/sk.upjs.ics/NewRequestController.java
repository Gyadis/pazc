package sk.upjs.ics;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.auth.Session;
import sk.upjs.ics.requestParts.RequestPart;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.spareParts.SparePart;
import sk.upjs.ics.users.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class NewRequestController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @FXML private Label formTitleLabel;
    @FXML private ComboBox<User> customerComboBox;
    @FXML private ComboBox<Device> deviceComboBox;
    @FXML private ComboBox<User> employeeComboBox;
    @FXML private ComboBox<ServiceRequest.Priority> priorityComboBox;
    @FXML private ComboBox<ServiceRequest.Status> statusComboBox;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private TextArea diagnosisArea;
    @FXML private TextField createdAtField;
    @FXML private TextField completedAtField;
    @FXML private TextField priceField;
    @FXML private Label errorLabel;
    @FXML private Button saveButton;

    @FXML private VBox partsSection;
    @FXML private ComboBox<SparePart> sparePartComboBox;
    @FXML private TextField partQtyField;
    @FXML private ListView<RequestPart> usedPartsListView;

    private List<Device> allDevices;
    private ServiceRequest requestToEdit;

    @FXML
    private void initialize() {

        List<User> allUsers = DaoFactory.INSTANCE.getUserDao().findAll();

        List<User> customers = allUsers.stream()
                .filter(user -> user.role() == User.Role.CUSTOMER)
                .toList();
        customerComboBox.setItems(FXCollections.observableArrayList(customers));

        List<User> employees = allUsers.stream()
                .filter(user -> user.role() == User.Role.EMPLOYEE || user.role() == User.Role.ADMIN)
                .toList();
        employeeComboBox.setItems(FXCollections.observableArrayList(employees));
        if (Session.getCurrentUser() != null
                && Session.getCurrentUser().role() == User.Role.EMPLOYEE) {
            employeeComboBox.setValue(Session.getCurrentUser());
        }

        allDevices = DaoFactory.INSTANCE.getDeviceDao().findAll();

        customerComboBox.valueProperty().addListener((obs, oldUser, selectedUser) -> {
            if (selectedUser != null) {
                List<Device> userDevices = allDevices.stream()
                        .filter(device -> device.user().id().equals(selectedUser.id()))
                        .toList();
                deviceComboBox.setItems(FXCollections.observableArrayList(userDevices));

                if (requestToEdit == null || oldUser == null
                        || !oldUser.id().equals(selectedUser.id())) {
                    if (!userDevices.isEmpty()) {
                        deviceComboBox.getSelectionModel().selectFirst();
                    }
                }
            } else {
                deviceComboBox.getItems().clear();
            }
        });

        priorityComboBox.setItems(FXCollections.observableArrayList(ServiceRequest.Priority.values()));
        statusComboBox.setItems(FXCollections.observableArrayList(ServiceRequest.Status.values()));

        priorityComboBox.setValue(ServiceRequest.Priority.NORMAL);
        statusComboBox.setValue(ServiceRequest.Status.RECEIVED);
        createdAtField.setText(LocalDateTime.now().format(DATE_TIME_FORMATTER));
        completedAtField.setText("");
        priceField.setText("0.00");

        partsSection.setVisible(false);
        partsSection.setManaged(false);
        reloadAvailableParts();
    }

    public void setRequestToEdit(ServiceRequest request) {

        partsSection.setVisible(true);
        partsSection.setManaged(true);
        loadUsedParts();
        this.requestToEdit = request;

        formTitleLabel.setText("Edit Service Request");
        saveButton.setText("Save Changes");

        customerComboBox.setValue(request.customer());
        deviceComboBox.setValue(request.device());
        employeeComboBox.setValue(request.employee());
        priorityComboBox.setValue(request.priority());
        statusComboBox.setValue(request.status());

        titleField.setText(request.title());
        descriptionArea.setText(request.problemDescription());
        diagnosisArea.setText(request.diagnosis() == null ? "" : request.diagnosis());
        createdAtField.setText(request.createdAt().format(DATE_TIME_FORMATTER));
        completedAtField.setText(request.completedAt() == null
                ? ""
                : request.completedAt().format(DATE_TIME_FORMATTER));
        priceField.setText(request.price() == null ? "0.00" : request.price().toPlainString());
    }

    @FXML
    private void onAddCustomerClick() {
        User createdCustomer = openNewCustomerWindow();
        if (createdCustomer != null) {
            customerComboBox.getItems().add(createdCustomer);
            customerComboBox.setValue(createdCustomer);
        }
    }

    private User openNewCustomerWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sk/upjs/ics/NewCustomer.fxml")
            );

            Scene scene = new Scene(loader.load());
            NewCustomerController controller = loader.getController();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("New Customer");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(customerComboBox.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            return controller.getCreatedCustomer();
        } catch (Exception exception) {
            exception.printStackTrace();
            showError("Could not open the new customer window.");
            return null;
        }
    }

    @FXML
    public void onSaveClick() {
        User customer = customerComboBox.getValue();
        Device device = deviceComboBox.getValue();
        User employee = employeeComboBox.getValue();
        ServiceRequest.Priority priority = priorityComboBox.getValue();
        ServiceRequest.Status status = statusComboBox.getValue();

        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String diagnosis = diagnosisArea.getText().trim();
        String createdAtText = createdAtField.getText().trim();
        String completedAtText = completedAtField.getText().trim();
        String priceText = priceField.getText().trim();

        if (customer == null || device == null || priority == null || status == null
                || title.isEmpty() || description.isEmpty() || createdAtText.isEmpty()
                || priceText.isEmpty()) {
            showError("Please fill in all required fields.");
            return;
        }

        LocalDateTime createdAt;
        LocalDateTime completedAt;
        BigDecimal price;

        try {
            createdAt = LocalDateTime.parse(createdAtText, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException exception) {
            showError("Created at must use the format yyyy-MM-ddTHH:mm:ss.");
            return;
        }

        try {
            completedAt = completedAtText.isEmpty()
                    ? null
                    : LocalDateTime.parse(completedAtText, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException exception) {
            showError("Completed at must use the format yyyy-MM-ddTHH:mm:ss, or be empty.");
            return;
        }

        try {
            price = new BigDecimal(priceText.replace(',', '.'));
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                showError("Price cannot be negative.");
                return;
            }
            if (price.compareTo(new BigDecimal("999999.99")) > 0) {
                showError("Price cannot exceed 999999.99.");
                return;
            }
        } catch (NumberFormatException exception) {
            showError("Price must be a valid number, for example 80.00.");
            return;
        }

        if (completedAt != null && completedAt.isBefore(createdAt)) {
            showError("Completed at cannot be earlier than Created at.");
            return;
        }

        ServiceRequest request = new ServiceRequest(
                requestToEdit == null ? null : requestToEdit.id(),
                customer,
                employee,
                device,
                title,
                description,
                diagnosis.isEmpty() ? null : diagnosis,
                status,
                priority,
                createdAt,
                completedAt,
                price
        );

        try {
            DaoFactory.INSTANCE.getServiceRequestDao().save(request);
            closeWindow();
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showError("Could not save the service request: " + exception.getMessage());
        }
    }

    @FXML
    private void onAddDeviceClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/NewDevice.fxml"));
            Scene scene = new Scene(loader.load());
            NewDeviceController controller = loader.getController();
            controller.setPreselectedOwner(customerComboBox.getValue());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("New Device");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(deviceComboBox.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            Device created = controller.getCreatedDevice();
            if (created != null) {
                allDevices.add(created);
                if (customerComboBox.getValue() != null
                        && customerComboBox.getValue().id().equals(created.user().id())) {
                    deviceComboBox.getItems().add(created);
                    deviceComboBox.setValue(created);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Could not open the new device window.");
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
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }

    private void reloadAvailableParts() {
        List<SparePart> available = DaoFactory.INSTANCE.getSparePartDao().findAll().stream()
                .filter(p -> p.quantity() > 0)
                .toList();
        sparePartComboBox.setItems(FXCollections.observableArrayList(available));
    }

    private void loadUsedParts() {
        if (requestToEdit == null) return;
        List<RequestPart> parts = DaoFactory.INSTANCE.getRequestPartDao().findAll().stream()
                .filter(rp -> rp.serviceRequest().id().equals(requestToEdit.id()))
                .toList();
        usedPartsListView.setItems(FXCollections.observableArrayList(parts));
    }

    @FXML
    private void onAddPartToRequestClick() {
        if (requestToEdit == null) return;
        SparePart selectedPart = sparePartComboBox.getValue();
        if (selectedPart == null) {
            showError("Select a spare part first.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(partQtyField.getText().trim());
            if (qty <= 0) {
                showError("Part quantity must be at least 1.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Part quantity must be a whole number.");
            return;
        }

        if (selectedPart.quantity() < qty) {
            showError("Not enough parts in stock (available: " + selectedPart.quantity() + ").");
            return;
        }

        RequestPart rp = new RequestPart(
                null,
                requestToEdit,
                selectedPart,
                qty,
                selectedPart.sellingPrice()
        );
        DaoFactory.INSTANCE.getRequestPartDao().save(rp);

        SparePart updatedStock = new SparePart(
                selectedPart.id(),
                selectedPart.name(),
                selectedPart.manufacturer(),
                selectedPart.category(),
                selectedPart.quantity() - qty,
                selectedPart.purchasePrice(),
                selectedPart.sellingPrice()
        );
        DaoFactory.INSTANCE.getSparePartDao().save(updatedStock);

        BigDecimal currentPrice = new BigDecimal(priceField.getText().trim().replace(',', '.'));
        BigDecimal addedCost = selectedPart.sellingPrice().multiply(BigDecimal.valueOf(qty));
        priceField.setText(currentPrice.add(addedCost).toPlainString());

        reloadAvailableParts();
        loadUsedParts();
        errorLabel.setText("");
    }

    @FXML
    private void onRemovePartFromRequestClick() {
        RequestPart selectedRp = usedPartsListView.getSelectionModel().getSelectedItem();
        if (selectedRp == null) return;

        DaoFactory.INSTANCE.getRequestPartDao().deleteById(selectedRp.id());

        SparePart stockPart = DaoFactory.INSTANCE.getSparePartDao()
                .findById(selectedRp.sparePart().id())
                .orElse(selectedRp.sparePart());
        SparePart restoredStock = new SparePart(
                stockPart.id(),
                stockPart.name(),
                stockPart.manufacturer(),
                stockPart.category(),
                stockPart.quantity() + selectedRp.quantity(),
                stockPart.purchasePrice(),
                stockPart.sellingPrice()
        );
        DaoFactory.INSTANCE.getSparePartDao().save(restoredStock);

        BigDecimal currentPrice = new BigDecimal(priceField.getText().trim().replace(',', '.'));
        BigDecimal removedCost = selectedRp.unitPrice().multiply(BigDecimal.valueOf(selectedRp.quantity()));
        BigDecimal newPrice = currentPrice.subtract(removedCost);
        priceField.setText(newPrice.max(BigDecimal.ZERO).toPlainString());

        reloadAvailableParts();
        loadUsedParts();
    }

}
