package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Table_dialogController {

    @FXML private Label titleLabel;
    @FXML private TextField tableNumberField;
    @FXML private TextField capacityField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private Label errorLabel;

    private Stage dialogStage;
    private Tables_tabController.Table table;
    private boolean isNewTable = true;

    @FXML
    private void initialize() {
        // Thiết lập các trạng thái cho ComboBox
        ObservableList<String> statuses = FXCollections.observableArrayList(
            "Trống", "Đang dùng", "Đã đặt"
        );
        statusComboBox.setItems(statuses);
        statusComboBox.setValue("Trống"); // Mặc định là Trống
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setTable(Tables_tabController.Table table) {
        this.table = table;
        isNewTable = (table == null);

        if (!isNewTable) {
            // Chế độ sửa
            titleLabel.setText("Cập nhật thông tin bàn");
            tableNumberField.setText(table.getTableNumber());
            capacityField.setText(String.valueOf(table.getCapacity()));
            statusComboBox.setValue(table.getStatus());
        } else {
            // Chế độ thêm mới
            titleLabel.setText("Thêm bàn mới");
        }
    }

    @FXML
    private void handleSave() {
        // Validate input
        String tableNumber = tableNumberField.getText().trim();
        String capacityText = capacityField.getText().trim();
        String status = statusComboBox.getValue();

        if (tableNumber.isEmpty() || capacityText.isEmpty() || status == null) {
            errorLabel.setText("Vui lòng nhập đầy đủ thông tin.");
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityText);
            if (capacity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            errorLabel.setText("Sức chứa phải là số nguyên dương.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isNewTable) {
                // Thêm bàn mới
                String sql = "INSERT INTO tables (table_number, capacity, status) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, tableNumber);
                stmt.setInt(2, capacity);
                stmt.setString(3, status);
                stmt.executeUpdate();
            } else {
                // Cập nhật bàn
                String sql = "UPDATE tables SET table_number = ?, capacity = ?, status = ? WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, tableNumber);
                stmt.setInt(2, capacity);
                stmt.setString(3, status);
                stmt.setInt(4, table.getIdValue());
                stmt.executeUpdate();
            }

            dialogStage.close();

        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Lỗi: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
}
