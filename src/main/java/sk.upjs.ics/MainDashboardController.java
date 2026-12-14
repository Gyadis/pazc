package sk.upjs.ics;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.Tab;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sk.upjs.ics.auth.Session;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.payments.Payment;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.spareParts.SparePart;
import sk.upjs.ics.users.User;

import java.math.BigDecimal;
import java.util.Map;
import java.util.HashMap;

public class MainDashboardController {

    @FXML private Label currentUserLabel;
    @FXML private Button manageEmployeesButton;

    // Service requests
    @FXML private TableView<ServiceRequest> requestsTable;
    @FXML private TableColumn<ServiceRequest, Long> reqIdCol;
    @FXML private TableColumn<ServiceRequest, String> reqTitleCol;
    @FXML private TableColumn<ServiceRequest, String> reqCustomerCol;
    @FXML private TableColumn<ServiceRequest, String> reqEmployeeCol;
    @FXML private TableColumn<ServiceRequest, String> reqDeviceCol;

    @FXML private Tab myRequestsTab;
    @FXML private TableView<ServiceRequest> myRequestsTable;
    @FXML private TableColumn<ServiceRequest, Long> myReqIdCol;
    @FXML private TableColumn<ServiceRequest, String> myReqTitleCol;
    @FXML private TableColumn<ServiceRequest, String> myReqCustomerCol;
    @FXML private TableColumn<ServiceRequest, String> myReqDeviceCol;
    @FXML private TableColumn<ServiceRequest, String> myReqStatusCol;
    @FXML private TableColumn<ServiceRequest, String> myReqPriorityCol;
    @FXML private TableColumn<ServiceRequest, Object> myReqPriceCol;
    @FXML private TableColumn<ServiceRequest, String> reqStatusCol;
    @FXML private TableColumn<ServiceRequest, String> reqPriorityCol;
    @FXML private TableColumn<ServiceRequest, Object> reqPriceCol;
    @FXML private TableColumn<ServiceRequest, Object> reqPaidCol;
    @FXML private TableColumn<ServiceRequest, Object> reqRemainingCol;
    @FXML private TableColumn<ServiceRequest, String> reqPaymentStatusCol;

    private Map<Long, BigDecimal> paidAmountsByRequest = new HashMap<>();

    // Devices
    @FXML private TableView<Device> devicesTable;
    @FXML private TableColumn<Device, Long> devIdCol;
    @FXML private TableColumn<Device, String> devOwnerCol;
    @FXML private TableColumn<Device, String> devTypeCol;
    @FXML private TableColumn<Device, String> devManufCol;
    @FXML private TableColumn<Device, String> devModelCol;
    @FXML private TableColumn<Device, String> devSerialCol;
    @FXML private TableColumn<Device, String> devDescCol;

    // Spare parts
    @FXML private TableView<SparePart> partsTable;
    @FXML private TableColumn<SparePart, Long> partIdCol;
    @FXML private TableColumn<SparePart, String> partNameCol;
    @FXML private TableColumn<SparePart, String> partManufCol;
    @FXML private TableColumn<SparePart, Integer> partQtyCol;
    @FXML private TableColumn<SparePart, Object> partPriceCol;

    // Payments
    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Long> paymentIdCol;
    @FXML private TableColumn<Payment, Long> paymentRequestCol;
    @FXML private TableColumn<Payment, String> paymentCustomerCol;
    @FXML private TableColumn<Payment, Object> paymentAmountCol;
    @FXML private TableColumn<Payment, String> paymentMethodCol;
    @FXML private TableColumn<Payment, String> paymentDateCol;

    // Customers
    @FXML private TableView<User> customersTable;
    @FXML private TableColumn<User, Long> customerIdCol;
    @FXML private TableColumn<User, String> customerFirstNameCol;
    @FXML private TableColumn<User, String> customerLastNameCol;
    @FXML private TableColumn<User, String> customerPhoneCol;
    @FXML private TableColumn<User, String> customerEmailCol;

    @FXML private Tab employeesTab;
    @FXML private TableView<User> employeesTable;
    @FXML private TableColumn<User, Long> employeeIdCol;
    @FXML private TableColumn<User, String> employeeFirstNameCol;
    @FXML private TableColumn<User, String> employeeLastNameCol;
    @FXML private TableColumn<User, String> employeePhoneCol;
    @FXML private TableColumn<User, String> employeeEmailCol;

    @FXML
    public void initialize() {
        if (Session.getCurrentUser() == null) {
            throw new IllegalStateException("No authenticated user in session.");
        }
        User loggedIn = Session.getCurrentUser();
        currentUserLabel.setText(loggedIn.firstName() + " " + loggedIn.lastName()
                + " (" + loggedIn.role() + ")");
        manageEmployeesButton.setVisible(Session.isAdmin());
        manageEmployeesButton.setManaged(Session.isAdmin());
        employeesTab.setDisable(!Session.isAdmin());
        if (!Session.isAdmin()) {
            employeesTab.getTabPane().getTabs().remove(employeesTab);
        }
        boolean showMyRequests = loggedIn.role() == User.Role.EMPLOYEE
                || loggedIn.role() == User.Role.ADMIN;
        if (!showMyRequests) {
            myRequestsTab.getTabPane().getTabs().remove(myRequestsTab);
        }

        setupDevicesTable();
        setupRequestsTable();
        setupMyRequestsTable();
        setupPartsTable();
        setupCustomersTable();
        setupEmployeesTable();
        setupPaymentsTable();
        setupRequestDoubleClick();
        loadData();
    }

    @FXML
    private void onManageEmployeesClick() {
        if (!Session.isAdmin()) {
            showAccessDenied();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/EmployeeDialog.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Create Employee");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(requestsTable.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();
            loadData();
        } catch (Exception e) {
            showError("Could not open employee form: " + e.getMessage());
        }
    }

    @FXML
    private void onLogoutClick() {
        Session.clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/Login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) requestsTable.getScene().getWindow();
            stage.setTitle("TechFix - Sign in");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (Exception e) {
            showError("Could not return to login: " + e.getMessage());
        }
    }

    private void showAccessDenied() {
        showError("This action is available only to an administrator.");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TechFix");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupRequestsTable() {
        reqIdCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().id()));
        reqTitleCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().title()));
        reqCustomerCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().customer().firstName() + " " + cell.getValue().customer().lastName()));
        reqEmployeeCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().employee() == null
                        ? "not assigned"
                        : cell.getValue().employee().firstName() + " "
                                + cell.getValue().employee().lastName()));
        reqDeviceCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().device().manufacturer() + " " + cell.getValue().device().model()));
        reqStatusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().status().name()));
        reqPriorityCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().priority().name()));
        reqPriceCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().price()));

        reqPaidCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(
                getPaidAmount(cell.getValue().id())));
        reqRemainingCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(
                getRemainingAmount(cell.getValue())));
        reqPaymentStatusCol.setCellValueFactory(cell -> new SimpleStringProperty(
                getPaymentStatus(cell.getValue())));
    }

    private void setupMyRequestsTable() {
        myReqIdCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().id()));
        myReqTitleCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().title()));
        myReqCustomerCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().customer().firstName() + " "
                        + cell.getValue().customer().lastName()));
        myReqDeviceCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().device().manufacturer() + " "
                        + cell.getValue().device().model()));
        myReqStatusCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().status().name()));
        myReqPriorityCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().priority().name()));
        myReqPriceCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().price()));

        myRequestsTable.setRowFactory(table -> {
            TableRow<ServiceRequest> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openEditRequestWindow(row.getItem());
                }
            });
            return row;
        });
    }

    private BigDecimal getPaidAmount(Long requestId) {
        return paidAmountsByRequest.getOrDefault(requestId, BigDecimal.ZERO);
    }

    private BigDecimal getRemainingAmount(ServiceRequest request) {
        if (request.price() == null) {
            return null;
        }
        return request.price().subtract(getPaidAmount(request.id())).max(BigDecimal.ZERO);
    }

    private String getPaymentStatus(ServiceRequest request) {
        if (request.price() == null || request.price().compareTo(BigDecimal.ZERO) <= 0) {
            return "NOT PRICED";
        }

        BigDecimal paid = getPaidAmount(request.id());
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            return "UNPAID";
        }
        if (paid.compareTo(request.price()) >= 0) {
            return "PAID";
        }
        return "PARTIALLY PAID";
    }

    private void setupPartsTable() {
        partIdCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().id()));
        partNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().name()));
        partManufCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().manufacturer()));
        partQtyCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().quantity()));
        partPriceCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().sellingPrice()));

        partsTable.setRowFactory(tv -> {
            TableRow<SparePart> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openPartDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void setupCustomersTable() {
        customerIdCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().id()));
        customerFirstNameCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().firstName()));
        customerLastNameCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().lastName()));
        customerPhoneCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().phone()));
        customerEmailCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().email() == null ? "" : cell.getValue().email()));
        customersTable.setRowFactory(table -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openCustomerEditDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void setupEmployeesTable() {
        employeeIdCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().id()));
        employeeFirstNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().firstName()));
        employeeLastNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().lastName()));
        employeePhoneCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().phone()));
        employeeEmailCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().email() == null ? "" : cell.getValue().email()));
        employeesTable.setRowFactory(table -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty() && Session.isAdmin()) {
                    openEmployeeEditDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void setupRequestDoubleClick() {
        requestsTable.setRowFactory(table -> {
            TableRow<ServiceRequest> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openEditRequestWindow(row.getItem());
                }
            });
            return row;
        });
    }

    private void loadData() {
        requestsTable.refresh();
        paidAmountsByRequest = new HashMap<>();
        for (Payment payment : DaoFactory.INSTANCE.getPaymentDao().findAll()) {
            Long requestId = payment.serviceRequest().id();
            paidAmountsByRequest.merge(requestId, payment.amount(), BigDecimal::add);
        }

        devicesTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getDeviceDao().findAll()
        ));
        var allRequests = DaoFactory.INSTANCE.getServiceRequestDao().findAll();
        requestsTable.setItems(FXCollections.observableArrayList(allRequests));

        User loggedIn = Session.getCurrentUser();
        if (loggedIn != null) {
            myRequestsTable.setItems(FXCollections.observableArrayList(
                    allRequests.stream()
                            .filter(request -> request.employee() != null
                                    && request.employee().id().equals(loggedIn.id()))
                            .toList()
            ));
        }
        partsTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getSparePartDao().findAll()
        ));
        loadCustomers();
        loadEmployees();
        loadPayments();
    }

    private void loadPayments() {
        paymentsTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getPaymentDao().findAll()
        ));
    }

    private void setupPaymentsTable() {
        paymentIdCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().id()));
        paymentRequestCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().serviceRequest().id()));
        paymentCustomerCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().serviceRequest().customer().firstName() + " "
                        + cell.getValue().serviceRequest().customer().lastName()));
        paymentAmountCol.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(cell.getValue().amount()));
        paymentMethodCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().paymentMethod().name()));
        paymentDateCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().paymentDate().toString()));
    }

    private void loadCustomers() {
        customersTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getUserDao().findAll().stream()
                        .filter(user -> user.role() == User.Role.CUSTOMER)
                        .toList()
        ));
    }

    private void loadEmployees() {
        if (Session.isAdmin()) {
            employeesTable.setItems(FXCollections.observableArrayList(
                    DaoFactory.INSTANCE.getUserDao().findAll().stream()
                            .filter(user -> user.role() == User.Role.EMPLOYEE)
                            .toList()
            ));
        }
    }

    private void openCustomerEditDialog(User customer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/NewCustomer.fxml"));
            Scene scene = new Scene(loader.load());
            NewCustomerController controller = loader.getController();
            controller.setCustomerToEdit(customer);
            Stage stage = new Stage();
            stage.setTitle("Edit Customer");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(customersTable.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();
            loadData();
        } catch (Exception e) {
            showError("Could not open customer editor: " + e.getMessage());
        }
    }

    private void openEmployeeEditDialog(User employee) {
        if (!Session.isAdmin()) {
            showAccessDenied();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/EmployeeEditDialog.fxml"));
            Scene scene = new Scene(loader.load());
            EmployeeEditDialogController controller = loader.getController();
            controller.setEmployee(employee);
            Stage stage = new Stage();
            stage.setTitle("Edit Employee");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(employeesTable.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();
            loadData();
        } catch (Exception e) {
            showError("Could not open employee editor: " + e.getMessage());
        }
    }

    @FXML
    private void onRefreshClick() {
        loadData();
    }

    @FXML
    private void onNewRequestClick() {
        openRequestWindow(null);
    }

    @FXML
    private void onNewCustomerClick() {
        openNewCustomerWindow();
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
            dialogStage.initOwner(customersTable.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            loadCustomers();
            return controller.getCreatedCustomer();
        } catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    private void openEditRequestWindow(ServiceRequest request) {
        openRequestWindow(request);
    }

    private void openRequestWindow(ServiceRequest requestToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sk/upjs/ics/NewRequest.fxml")
            );

            Scene scene = new Scene(loader.load());
            NewRequestController controller = loader.getController();

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(requestsTable.getScene().getWindow());
            dialogStage.setScene(scene);

            if (requestToEdit == null) {
                dialogStage.setTitle("New Service Request");
            } else {
                dialogStage.setTitle("Edit Service Request");
                controller.setRequestToEdit(requestToEdit);
            }

            dialogStage.showAndWait();
            loadData();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @FXML
    private void onPaySelectedRequestClick() {
        ServiceRequest selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a service request first.");
            return;
        }
        openPaymentDialog(selected);
    }

    @FXML
    private void onNewPaymentClick() {
        openPaymentDialog(null);
    }

    @FXML
    private void onDeletePaymentClick() {
        Payment selected = paymentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a payment first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Payment");
        confirmation.setHeaderText("Delete selected payment?");
        confirmation.setContentText("This payment will be removed from the payment history.");
        confirmation.showAndWait().ifPresent(button -> {
            if (button == javafx.scene.control.ButtonType.OK) {
                DaoFactory.INSTANCE.getPaymentDao().deleteById(selected.id());
                loadData();
            }
        });
    }

    private void openPaymentDialog(ServiceRequest preselectedRequest) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/sk/upjs/ics/PaymentDialog.fxml")
            );
            Scene scene = new Scene(loader.load());
            PaymentDialogController controller = loader.getController();
            controller.setPreselectedRequest(preselectedRequest);

            Stage stage = new Stage();
            stage.setTitle("Register Payment");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(requestsTable.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();

            loadData();
        } catch (Exception exception) {
            exception.printStackTrace();
            showError("Could not open the payment window.");
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupDevicesTable() {
        devIdCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().id()));
        devOwnerCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().user().firstName() + " " + cell.getValue().user().lastName()));
        devTypeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().deviceType().name()));
        devManufCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().manufacturer()));
        devModelCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().model()));
        devSerialCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().serialNumber() == null ? "" : cell.getValue().serialNumber()));
        devDescCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().description() == null ? "" : cell.getValue().description()));

        devicesTable.setRowFactory(tv -> {
            TableRow<Device> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openDeviceWindow(row.getItem());
                }
            });
            return row;
        });
    }

    @FXML
    private void onAddDeviceClick() {
        openDeviceWindow(null);
    }

    private void openDeviceWindow(Device deviceToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/NewDevice.fxml"));
            Scene scene = new Scene(loader.load());
            NewDeviceController controller = loader.getController();
            if (deviceToEdit != null) {
                controller.setDeviceToEdit(deviceToEdit);
            }

            Stage stage = new Stage();
            stage.setTitle(deviceToEdit == null ? "New Device" : "Edit Device");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(devicesTable.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();

            loadData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onDeleteDeviceClick() {
        Device selected = devicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            DaoFactory.INSTANCE.getDeviceDao().deleteById(selected.id());
            loadData();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Cannot Delete Device");
            alert.setHeaderText("Device is linked to existing service requests");
            alert.setContentText("Delete or reassign the service requests for this device first.");
            alert.showAndWait();
        }
    }

    @FXML
    private void onAddPartClick() {
        openPartDialog(null);
    }

    private void openPartDialog(SparePart partToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/SparePartDialog.fxml"));
            Scene scene = new Scene(loader.load());
            SparePartDialogController controller = loader.getController();
            if (partToEdit != null) {
                controller.setPartToEdit(partToEdit);
            }

            Stage stage = new Stage();
            stage.setTitle(partToEdit == null ? "Add Spare Part" : "Edit Spare Part");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(partsTable.getScene().getWindow());
            stage.setScene(scene);
            stage.showAndWait();

            loadData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onRestockPartClick() {
        SparePart selected = partsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        SparePart updated = new SparePart(
                selected.id(),
                selected.name(),
                selected.manufacturer(),
                selected.category(),
                selected.quantity() + 1,
                selected.purchasePrice(),
                selected.sellingPrice()
        );
        DaoFactory.INSTANCE.getSparePartDao().save(updated);
        loadData();
    }

    @FXML
    private void onDeletePartClick() {
        SparePart selected = partsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            DaoFactory.INSTANCE.getSparePartDao().deleteById(selected.id());
            loadData();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Cannot Delete Spare Part");
            alert.setHeaderText("Part is used in existing service requests");
            alert.setContentText("This spare part cannot be deleted because it is referenced in request parts.");
            alert.showAndWait();
        }
    }
}