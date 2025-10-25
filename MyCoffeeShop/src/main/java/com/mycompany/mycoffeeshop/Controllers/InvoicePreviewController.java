package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class InvoicePreviewController {

    @FXML private VBox invoiceContainer;
    @FXML private Button printBtn;
    @FXML private Button closeBtn;

    private int orderId;
    private final NumberFormat currencyFormat = new DecimalFormat("#,##0");

    @FXML
    private void initialize() {
        printBtn.setOnAction(e -> printInvoice());
        closeBtn.setOnAction(e -> closeWindow());
    }

    public void loadInvoiceData(int orderId) {
        this.orderId = orderId;
        invoiceContainer.getChildren().clear();
        
        String sql = "SELECT o.display_id, o.order_date, o.paid_at, o.total_price, " +
                     "o.discount_type, o.discount_value, o.vat_percent, o.cash_given, o.change_amount, " +
                     "t.table_number " +
                     "FROM orders o " +
                     "LEFT JOIN tables t ON o.table_id = t.id " +
                     "WHERE o.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String displayId = rs.getString("display_id");
                Timestamp orderDate = rs.getTimestamp("order_date");
                Timestamp paidAt = rs.getTimestamp("paid_at");
                double totalPrice = rs.getDouble("total_price");
                String discountType = rs.getString("discount_type");
                double discountValue = rs.getDouble("discount_value");
                double vatPercent = rs.getDouble("vat_percent");
                double cashGiven = rs.getDouble("cash_given");
                double changeAmount = rs.getDouble("change_amount");
                String tableNumber = rs.getString("table_number");
                
                // Tạo nội dung hóa đơn
                Node invoice = createInvoiceContent(displayId, orderDate, paidAt, tableNumber, 
                                                   discountType, discountValue, vatPercent, 
                                                   totalPrice, cashGiven, changeAmount);
                invoiceContainer.getChildren().add(invoice);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tải dữ liệu hóa đơn: " + e.getMessage());
        }
    }

    private Node createInvoiceContent(String displayId, Timestamp orderDate, Timestamp paidAt,
                                     String tableNumber, String discountType, double discountValue,
                                     double vatPercent, double totalPrice, double cashGiven, 
                                     double changeAmount) {
        VBox content = new VBox(8);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");
        content.setPrefWidth(400);
        
        // Header
        Text shopName = new Text("MY COFFEE SHOP");
        shopName.setFont(Font.font("System", FontWeight.BOLD, 20));
        
        Text invoiceTitle = new Text("HÓA ĐƠN THANH TOÁN");
        invoiceTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        Separator sep1 = new Separator();
        
        // Thông tin chung
        VBox infoBox = new VBox(5);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        infoBox.getChildren().addAll(
            new Text("Mã hóa đơn: " + displayId),
            new Text("Bàn: " + (tableNumber != null ? tableNumber : "N/A")),
            new Text("Ngày giờ: " + sdf.format(orderDate)),
            new Text("Thanh toán lúc: " + (paidAt != null ? sdf.format(paidAt) : "N/A"))
        );
        
        Separator sep2 = new Separator();
        
        // Chi tiết món
        Text detailTitle = new Text("CHI TIẾT MÓN");
        detailTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        GridPane itemsGrid = new GridPane();
        itemsGrid.setHgap(10);
        itemsGrid.setVgap(5);
        itemsGrid.setPadding(new Insets(5, 0, 5, 0));
        
        // Header
        Text headerItem = new Text("Món");
        headerItem.setFont(Font.font("System", FontWeight.BOLD, 12));
        Text headerQty = new Text("SL");
        headerQty.setFont(Font.font("System", FontWeight.BOLD, 12));
        Text headerPrice = new Text("Đơn giá");
        headerPrice.setFont(Font.font("System", FontWeight.BOLD, 12));
        Text headerTotal = new Text("Thành tiền");
        headerTotal.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        itemsGrid.add(headerItem, 0, 0);
        itemsGrid.add(headerQty, 1, 0);
        itemsGrid.add(headerPrice, 2, 0);
        itemsGrid.add(headerTotal, 3, 0);
        
        // Load items
        double subtotal = 0;
        int row = 1;
        String detailSql = "SELECT p.name, od.quantity, od.price_per_unit " +
                          "FROM order_details od JOIN products p ON od.product_id = p.id " +
                          "WHERE od.order_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(detailSql)) {
            
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                String name = rs.getString("name");
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price_per_unit");
                double lineTotal = price * quantity;
                subtotal += lineTotal;
                
                itemsGrid.add(new Text(name), 0, row);
                itemsGrid.add(new Text(String.valueOf(quantity)), 1, row);
                itemsGrid.add(new Text(currencyFormat.format(price)), 2, row);
                itemsGrid.add(new Text(currencyFormat.format(lineTotal)), 3, row);
                row++;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        Separator sep3 = new Separator();
        
        // Tính toán
        VBox calcBox = new VBox(5);
        calcBox.setPadding(new Insets(5, 0, 5, 0));
        
        // Tạm tính
        HBox subtotalBox = createCalcRow("Tạm tính:", currencyFormat.format(subtotal) + " đ");
        
        // Chiết khấu
        double discountAmount = 0;
        if (discountType != null && discountValue > 0) {
            if ("PERCENT".equals(discountType)) {
                discountAmount = Math.round(subtotal * discountValue / 100.0 * 100) / 100.0;
            } else {
                discountAmount = discountValue;
            }
        }
        HBox discountBox = createCalcRow("Chiết khấu:", "- " + currencyFormat.format(discountAmount) + " đ");
        
        // VAT
        double vatAmount = 0;
        if (vatPercent > 0) {
            vatAmount = Math.round((subtotal - discountAmount) * vatPercent / 100.0 * 100) / 100.0;
        }
        HBox vatBox = createCalcRow("VAT (" + vatPercent + "%):", currencyFormat.format(vatAmount) + " đ");
        
        // Tổng cộng
        HBox totalBox = createCalcRow("TỔNG CỘNG:", currencyFormat.format(totalPrice) + " đ", true);
        
        // Tiền khách đưa
        HBox cashBox = createCalcRow("Tiền khách đưa:", currencyFormat.format(cashGiven) + " đ");
        
        // Tiền thừa
        HBox changeBox = createCalcRow("Tiền thừa:", currencyFormat.format(changeAmount) + " đ");
        
        calcBox.getChildren().addAll(subtotalBox, discountBox, vatBox, totalBox, cashBox, changeBox);
        
        Separator sep4 = new Separator();
        
        // Footer
        Text thankYou = new Text("Cảm ơn quý khách! Hẹn gặp lại!");
        thankYou.setFont(Font.font("System", 12));
        
        // Thêm tất cả vào content
        content.getChildren().addAll(
            shopName, invoiceTitle, sep1, infoBox, sep2, 
            detailTitle, itemsGrid, sep3, calcBox, sep4, thankYou
        );
        
        // Căn giữa các text chính
        content.setAlignment(Pos.TOP_CENTER);
        shopName.setStyle("-fx-text-alignment: center;");
        invoiceTitle.setStyle("-fx-text-alignment: center;");
        thankYou.setStyle("-fx-text-alignment: center;");
        
        return content;
    }

    private HBox createCalcRow(String label, String value) {
        return createCalcRow(label, value, false);
    }

    private HBox createCalcRow(String label, String value, boolean bold) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        
        Text labelText = new Text(label);
        Text valueText = new Text(value);
        
        if (bold) {
            labelText.setFont(Font.font("System", FontWeight.BOLD, 14));
            valueText.setFont(Font.font("System", FontWeight.BOLD, 14));
        } else {
            labelText.setFont(Font.font("System", 12));
            valueText.setFont(Font.font("System", 12));
        }
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        box.getChildren().addAll(labelText, spacer, valueText);
        return box;
    }

    private void printInvoice() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(printBtn.getScene().getWindow())) {
            boolean success = job.printPage(invoiceContainer);
            if (success) {
                job.endJob();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "In hóa đơn thành công!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể in hóa đơn!");
            }
        }
    }

    private void closeWindow() {
        closeBtn.getScene().getWindow().hide();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
