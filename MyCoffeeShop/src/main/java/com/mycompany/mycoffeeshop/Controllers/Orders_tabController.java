// Dán toàn bộ code này vào file Orders_tabController.java
package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Orders_tabController {

    @FXML private TableView<Order> tableView;
    @FXML private TableColumn<Order, String> idCol;
    @FXML private TableColumn<Order, String> productsCol;
    @FXML private TableColumn<Order, String> dateTimeCol;
    @FXML private TableColumn<Order, Double> totalPriceCol;

    private final ObservableList<Order> orderList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("displayId"));
        productsCol.setCellValueFactory(new PropertyValueFactory<>("productsSummary"));
        dateTimeCol.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        totalPriceCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        loadOrders();
    }

    private void loadOrders() {
        orderList.clear();
       
        String sql = "SELECT o.id, o.display_id, o.order_date, o.total_price, " +
                     "GROUP_CONCAT(p.name, ' (x', od.quantity, ')' SEPARATOR '\n') as products_summary " +
                     "FROM orders o " +
                     "JOIN order_details od ON o.id = od.order_id " +
                     "JOIN products p ON od.product_id = p.id " +
                     "GROUP BY o.id, o.order_date, o.total_price " +
                     "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                orderList.add(new Order(
                    rs.getString("display_id"),
                    rs.getString("products_summary"),
                    rs.getTimestamp("order_date").toString(),
                    rs.getDouble("total_price")
                ));
            }
            tableView.setItems(orderList);
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Không tải được lịch sử đơn hàng: " + e.getMessage()).show();
        }
    }
    
  
    public static class Order {
        private final SimpleStringProperty displayId;
        private final SimpleStringProperty productsSummary;
        private final SimpleStringProperty orderDate;
        private final SimpleDoubleProperty totalPrice;

        public Order(String displayId, String productsSummary, String orderDate, double totalPrice) {
            this.displayId = new SimpleStringProperty(displayId);
            this.productsSummary = new SimpleStringProperty(productsSummary);
            this.orderDate = new SimpleStringProperty(orderDate);
            this.totalPrice = new SimpleDoubleProperty(totalPrice);
        }

        public String getDisplayId() { return displayId.get(); }
        public String getProductsSummary() { return productsSummary.get(); }
        public String getOrderDate() { return orderDate.get(); }
        public double getTotalPrice() { return totalPrice.get(); }
    }
}