package sk.upjs.ics;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.spareParts.SparePart;

public class MainDashboardController {

    // requests
    @FXML private TableView<ServiceRequest> requestsTable;
    @FXML private TableColumn<ServiceRequest, Long> reqIdCol;
    @FXML private TableColumn<ServiceRequest, String> reqTitleCol;
    @FXML private TableColumn<ServiceRequest, String> reqCustomerCol;
    @FXML private TableColumn<ServiceRequest, String> reqDeviceCol;
    @FXML private TableColumn<ServiceRequest, String> reqStatusCol;
    @FXML private TableColumn<ServiceRequest, String> reqPriorityCol;
    @FXML private TableColumn<ServiceRequest, Object> reqPriceCol;

    // parts
    @FXML private TableView<SparePart> partsTable;
    @FXML private TableColumn<SparePart, Long> partIdCol;
    @FXML private TableColumn<SparePart, String> partNameCol;
    @FXML private TableColumn<SparePart, String> partManufCol;
    @FXML private TableColumn<SparePart, Integer> partQtyCol;
    @FXML private TableColumn<SparePart, Object> partPriceCol;

    @FXML
    public void initialize() {
        setupRequestsTable();
        setupPartsTable();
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

    private void loadData() {
        requestsTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getServiceRequestDao().findAll()
        ));
        partsTable.setItems(FXCollections.observableArrayList(
                DaoFactory.INSTANCE.getSparePartDao().findAll()
        ));
    }

    @FXML
    private void onRefreshClick() {
        loadData();
    }

    @FXML
    private void onNewRequestClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/sk/upjs/ics/NewRequest.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("New Service Request");
            dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialogStage.setScene(new javafx.scene.Scene(loader.load()));
            dialogStage.showAndWait();

            loadData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
