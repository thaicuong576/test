package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import java.io.IOException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class Tables_tabController {

    @FXML private TableView<Table> tablesTable;
    @FXML private TableColumn<Table, String> tableNumberCol;
    @FXML private TableColumn<Table, Integer> tableCapacityCol;
    @FXML private TableColumn<Table, String> tableStatusCol;
    
    @FXML private Button addTableBtn;
    @FXML private Button editTableBtn;
    @FXML private Button deleteTableBtn;

    private final ObservableList<Table> tableList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupTableView();
        loadTables();

        addTableBtn.setOnAction(e -> handleAddTable());
        editTableBtn.setOnAction(e -> handleEditTable());
        deleteTableBtn.setOnAction(e -> handleDeleteTable());
    }

    private void setupTableView() {
        tableNumberCol.setCellValueFactory(new PropertyValueFactory<>("tableNumber"));
        tableCapacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        tableStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Tô màu theo trạng thái
        tableStatusCol.setCellFactory(column -> new TableCell<Table, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "Trống":
                            setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                            break;
                        case "Đang dùng":
                            setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                            break;
                        case "Đã đặt":
                            setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
    }

    private void loadTables() {
        tableList.clear();
        String sql = "SELECT id, table_number, capacity, status FROM tables ORDER BY table_number";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tableList.add(new Table(
                    rs.getInt("id"),
                    rs.getString("table_number"),
                    rs.getInt("capacity"),
                    rs.getString("status")
                ));
            }
            tablesTable.setItems(tableList);
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Lỗi khi tải danh sách bàn: " + e.getMessage()).showAndWait();
        }
    }

    private void handleAddTable() {
        showTableDialog(null);
    }

    private void handleEditTable() {
        Table selectedTable = tablesTable.getSelectionModel().getSelectedItem();
        if (selectedTable == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn một bàn để sửa.").showAndWait();
            return;
        }
        showTableDialog(selectedTable);
    }

    private void handleDeleteTable() {
        Table selectedTable = tablesTable.getSelectionModel().getSelectedItem();
        if (selectedTable == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn một bàn để xóa.").showAndWait();
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Bạn có chắc muốn xóa bàn '" + selectedTable.getTableNumber() + "' không?",
            ButtonType.YES,
            ButtonType.NO
        );
        confirmation.setTitle("Xác nhận xóa");
        confirmation.setHeaderText(null);
        
        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "DELETE FROM tables WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selectedTable.getIdValue());
                stmt.executeUpdate();
                
                loadTables();
                new Alert(Alert.AlertType.INFORMATION, "Đã xóa bàn thành công.").showAndWait();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Lỗi khi xóa bàn: " + e.getMessage()).showAndWait();
            }
        }
    }

    private void showTableDialog(Table table) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/mycoffeeshop/fxml/table_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Thông tin bàn");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tablesTable.getScene().getWindow());
            
            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            Table_dialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setTable(table);

            dialogStage.showAndWait();
            loadTables();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Lỗi khi mở dialog: " + e.getMessage()).showAndWait();
        }
    }

    // Inner class cho Table
    public static class Table {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty tableNumber;
        private final SimpleIntegerProperty capacity;
        private final SimpleStringProperty status;

        public Table(int id, String tableNumber, int capacity, String status) {
            this.id = new SimpleIntegerProperty(id);
            this.tableNumber = new SimpleStringProperty(tableNumber);
            this.capacity = new SimpleIntegerProperty(capacity);
            this.status = new SimpleStringProperty(status);
        }

        public int getIdValue() { return id.get(); }
        public String getTableNumber() { return tableNumber.get(); }
        public int getCapacity() { return capacity.get(); }
        public String getStatus() { return status.get(); }
    }
}
