package sk.upjs.ics;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import sk.upjs.ics.spareParts.SparePart;

import java.math.BigDecimal;

public class SparePartDialogController {

    @FXML private Label titleLabel;
    @FXML private TextField nameField;
    @FXML private TextField manufacturerField;
    @FXML private TextField categoryField;
    @FXML private TextField quantityField;
    @FXML private TextField purchasePriceField;
    @FXML private TextField sellingPriceField;
    @FXML private Label errorLabel;

    private SparePart partToEdit;

    public void setPartToEdit(SparePart part) {
        this.partToEdit = part;
        titleLabel.setText("Edit Spare Part");
        nameField.setText(part.name());
        manufacturerField.setText(part.manufacturer() == null ? "" : part.manufacturer());
        categoryField.setText(part.category() == null ? "" : part.category());
        quantityField.setText(String.valueOf(part.quantity()));
        purchasePriceField.setText(part.purchasePrice().toPlainString());
        sellingPriceField.setText(part.sellingPrice().toPlainString());
    }

    @FXML
    private void onSaveClick() {
        String name = nameField.getText().trim();
        String manufacturer = manufacturerField.getText().trim();
        String category = categoryField.getText().trim();
        String qtyText = quantityField.getText().trim();
        String purchaseText = purchasePriceField.getText().trim().replace(',', '.');
        String sellingText = sellingPriceField.getText().trim().replace(',', '.');

        if (name.isEmpty() || qtyText.isEmpty() || purchaseText.isEmpty() || sellingText.isEmpty()) {
            errorLabel.setText("Name, Quantity, Purchase Price, and Selling Price are required.");
            return;
        }

        int quantity;
        BigDecimal purchasePrice;
        BigDecimal sellingPrice;

        try {
            quantity = Integer.parseInt(qtyText);
            if (quantity < 0) {
                errorLabel.setText("Quantity cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Quantity must be a whole number.");
            return;
        }

        try {
            purchasePrice = new BigDecimal(purchaseText);
            sellingPrice = new BigDecimal(sellingText);
            if (purchasePrice.compareTo(BigDecimal.ZERO) < 0 || sellingPrice.compareTo(BigDecimal.ZERO) < 0) {
                errorLabel.setText("Prices cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Prices must be valid numbers (e.g. 45.50).");
            return;
        }

        SparePart part = new SparePart(
                partToEdit == null ? null : partToEdit.id(),
                name,
                manufacturer.isEmpty() ? null : manufacturer,
                category.isEmpty() ? null : category,
                quantity,
                purchasePrice,
                sellingPrice
        );

        try {
            DaoFactory.INSTANCE.getSparePartDao().save(part);
            closeWindow();
        } catch (RuntimeException e) {
            errorLabel.setText("Failed to save spare part: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) nameField.getScene().getWindow()).close();
    }
}