package sk.upjs.ics;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import sk.upjs.ics.payments.Payment;
import sk.upjs.ics.serviceRequests.ServiceRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class PaymentDialogController {

    @FXML private ComboBox<ServiceRequest> requestComboBox;
    @FXML private TextField amountField;
    @FXML private ComboBox<Payment.PaymentMethod> methodComboBox;
    @FXML private DatePicker paymentDatePicker;
    @FXML private Label balanceLabel;

    @FXML
    public void initialize() {
        List<ServiceRequest> requests =
                DaoFactory.INSTANCE.getServiceRequestDao().findAll();

        requestComboBox.setItems(FXCollections.observableArrayList(requests));
        requestComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ServiceRequest request) {
                if (request == null) return "";
                return "#" + request.id() + " - "
                        + request.customer().firstName() + " "
                        + request.customer().lastName() + " - "
                        + request.title();
            }

            @Override
            public ServiceRequest fromString(String value) {
                return null;
            }
        });

        methodComboBox.setItems(FXCollections.observableArrayList(
                Payment.PaymentMethod.values()
        ));
        methodComboBox.getSelectionModel().selectFirst();
        paymentDatePicker.setValue(LocalDate.now());

        requestComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> updateBalanceLabel()
        );
    }

    public void setPreselectedRequest(ServiceRequest request) {
        if (request != null) {
            requestComboBox.getSelectionModel().select(
                    requestComboBox.getItems().stream()
                            .filter(item -> item.id().equals(request.id()))
                            .findFirst()
                            .orElse(request)
            );
            updateBalanceLabel();
        }
    }

    private BigDecimal getAlreadyPaid(ServiceRequest request) {
        return DaoFactory.INSTANCE.getPaymentDao().findAll().stream()
                .filter(payment -> payment.serviceRequest().id().equals(request.id()))
                .map(Payment::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void updateBalanceLabel() {
        ServiceRequest request = requestComboBox.getValue();
        if (request == null) {
            balanceLabel.setText("Select a service request.");
            return;
        }

        BigDecimal totalPrice = request.price() == null
                ? BigDecimal.ZERO : request.price();
        BigDecimal paid = getAlreadyPaid(request);

        if (totalPrice.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal remaining = totalPrice.subtract(paid).max(BigDecimal.ZERO);
            balanceLabel.setText("Total: " + totalPrice
                    + " € | Paid: " + paid
                    + " € | Remaining: " + remaining + " €");
        } else {
            balanceLabel.setText("Total price is not set for this request.");
        }
    }

    @FXML
    private void onSaveClick() {
        ServiceRequest request = requestComboBox.getValue();
        if (request == null) {
            showError("Please select a service request.");
            return;
        }

        if (amountField.getText() == null || amountField.getText().isBlank()) {
            showError("Please enter the payment amount.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException exception) {
            showError("Please enter a valid payment amount.");
            return;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            showError("Payment amount must be greater than zero.");
            return;
        }

        if (amount.scale() > 2) {
            showError("Payment amount can have at most two decimal places.");
            return;
        }

        if (methodComboBox.getValue() == null) {
            showError("Please select a payment method.");
            return;
        }

        if (paymentDatePicker.getValue() == null) {
            showError("Please select the payment date.");
            return;
        }

        BigDecimal totalPrice = request.price() == null
                ? BigDecimal.ZERO : request.price();

        if (totalPrice.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal alreadyPaid = getAlreadyPaid(request);
            BigDecimal remaining = totalPrice.subtract(alreadyPaid);

            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                showError("This service request has already been fully paid.");
                return;
            }

            if (amount.compareTo(remaining) > 0) {
                showError("Payment cannot exceed the remaining amount: "
                        + remaining + " €.");
                return;
            }
        }

        Payment payment = new Payment(
                null,
                request,
                amount,
                methodComboBox.getValue(),
                LocalDateTime.of(paymentDatePicker.getValue(), LocalTime.now())
        );

        try {
            DaoFactory.INSTANCE.getPaymentDao().save(payment);
            closeWindow();
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showError("Could not save the payment. Check the database connection.");
        }
    }

    @FXML
    private void onCancelClick() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) amountField.getScene().getWindow()).close();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid Payment");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
