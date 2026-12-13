package sk.upjs.ics;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.spareParts.SparePart;
import sk.upjs.ics.users.User;

public class MainDashboardController {

    // Service requests
    @FXML private TableView<ServiceRequest> requestsTable;
    @FXML private TableColumn<ServiceRequest, Long> reqIdCol;
    @FXML private TableColumn<ServiceRequest, String> reqTitleCol;
    @FXML private TableColumn<ServiceRequest, String> reqCustomerCol;
    @FXML private TableColumn<ServiceRequest, String> reqDeviceCol;
    @FXML private TableColumn<ServiceRequest, String> reqStatusCol;
    @FXML private TableColumn<ServiceRequest, String> reqPriorityCol;
    @FXML private TableColumn<ServiceRequest, Object> reqPriceCol;

    // Spare parts
    @FXML private TableView<SparePart> partsTable;
    @FXML private TableColumn<SparePart, Long> partIdCol;
    @FXML private TableColumn<SparePart, String> partNameCol;
    @FXML private TableColumn<SparePart, String> partManufCol;
    @FXML private TableColumn<SparePart, Integer> partQtyCol;
    @FXML private TableColumn<SparePart, Object> partPriceCol;

    // Customers
    @FXML private TableView<User> customersTable;
    @FXML private TableColumn<User, Long> customerIdCol;
    @FXML private TableColumn<User, String> customerFirstNameCol;
    @FXML private TableColumn<User, String> customerLastNameCol;
    @FXML private TableColumn<User, String> customerPhoneCol;
    @FXML private TableColumn<User, String> customerEmailCol;

    @FXML
    public void initialize() {
        setupRequestsTable();
        setupPartsTable();
        setupCustomersTable();
        setupRequestDoubleClick();
        loadData();
    }

    private void setupRequestsTable() {
        reqIdCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().id()));
        reqTitleCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().title()));
        reqCustomerCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().customer().firstName() + " " + cell.getValue().customer().lastName()));
        reqDeviceCol.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().device().manufacturer() + " " + cell.getValue().device().model()));
        reqStatusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().status().name()));
        reqPriorityCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().priority().name()));
        reqPriceCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().price()));
    }

    private void setupPartsTable() {
        partIdCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().id()));
        partNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().name()));
        partManufCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().manufacturer()));
        partQtyCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().quantity()));
        partPriceCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().sellingPrice()));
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
                new SimpleStringProperty(cell.getValue().email()));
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
        requestsTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getServiceRequestDao().findAll()
        ));
        partsTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getSparePartDao().findAll()
        ));
        loadCustomers();
    }

    private void loadCustomers() {
        customersTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getUserDao().findAll().stream()
                        .filter(user -> user.role() == User.Role.CUSTOMER)
                        .toList()
        ));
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
}
