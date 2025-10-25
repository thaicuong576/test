package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import com.mycompany.mycoffeeshop.Utils.OrderItem;
import com.mycompany.mycoffeeshop.Utils.UserSession;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class UD4_tabController implements Initializable {

    @FXML private FlowPane tablesPane;
    @FXML private FlowPane productsPane;
    @FXML private ListView<OrderItem> orderListView;
    @FXML private ComboBox<String> tableComboBox;
    @FXML private Label selectedTableLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label discountLabel;
    @FXML private Label vatLabel;
    @FXML private Label totalLabel;
    @FXML private ComboBox<String> discountTypeCombo;
    @FXML private TextField discountValueField;
    @FXML private TextField vatPercentField;
    @FXML private TextField cashGivenField;
    @FXML private Label changeLabel;
    @FXML private Button payButton;
    @FXML private Button printButton;
    @FXML private HBox categoryBox;

    private final ObservableList<OrderItem> orderItems = FXCollections.observableArrayList();
    private int selectedTableId = -1;
    private String selectedTableNumber = "";
    private int currentOrderId = -1;
    private final NumberFormat currencyFormat = new DecimalFormat("#,##0");
    private final Map<String, Integer> tableMap = new HashMap<>(); // Map table number to table ID

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupOrderListView();
        setupDiscountCombo();
        setupCalculationListeners();
        setupTableComboBox();
        loadTables();
        loadCategories();
        loadProducts("All");
        
        payButton.setOnAction(e -> handlePayment());
        printButton.setOnAction(e -> handlePrint());
        printButton.setDisable(true);
    }
    
    private void setupTableComboBox() {
        // Listener khi chọn bàn từ ComboBox
        tableComboBox.setOnAction(e -> {
            String selected = tableComboBox.getValue();
            if (selected != null && tableMap.containsKey(selected)) {
                selectTableFromComboBox(tableMap.get(selected), selected);
            }
        });
    }

    private void setupDiscountCombo() {
        discountTypeCombo.setItems(FXCollections.observableArrayList("AMOUNT", "PERCENT"));
        discountTypeCombo.setValue("AMOUNT");
    }

    private void setupCalculationListeners() {
        discountValueField.textProperty().addListener((obs, old, newVal) -> calculateTotal());
        vatPercentField.textProperty().addListener((obs, old, newVal) -> calculateTotal());
        cashGivenField.textProperty().addListener((obs, old, newVal) -> calculateChange());
        discountTypeCombo.valueProperty().addListener((obs, old, newVal) -> calculateTotal());
    }

    private void loadTables() {
        tablesPane.getChildren().clear();
        tableComboBox.getItems().clear();
        tableMap.clear();
        
        String sql = "SELECT id, table_number, capacity, status FROM tables WHERE status = 'Trống' OR status = 'AVAILABLE' ORDER BY table_number";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                int tableId = rs.getInt("id");
                String tableNumber = rs.getString("table_number");
                int capacity = rs.getInt("capacity");
                
                // Thêm vào ComboBox
                tableComboBox.getItems().add(tableNumber);
                tableMap.put(tableNumber, tableId);
                
                // Tạo card trong FlowPane (cho chọn nhanh)
                VBox tableCard = createTableCard(tableId, tableNumber, capacity);
                tablesPane.getChildren().add(tableCard);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tải danh sách bàn: " + e.getMessage());
        }
    }

    private VBox createTableCard(int tableId, String tableNumber, int capacity) {
        VBox card = new VBox(8);
        card.setPrefWidth(120);
        card.setPrefHeight(100);
        card.setAlignment(Pos.CENTER);
        
        // Style mặc định
        String defaultStyle = "-fx-border-color: #28a745; -fx-border-width: 2; -fx-border-radius: 8; " +
                      "-fx-background-color: #d4edda; -fx-background-radius: 8; -fx-padding: 10;";
        card.setStyle(defaultStyle);
        card.setCursor(Cursor.HAND);

        Label numberLabel = new Label(tableNumber);
        numberLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        Label capacityLabel = new Label("Sức chứa: " + capacity);
        capacityLabel.setFont(Font.font("System", 12));
        
        card.getChildren().addAll(numberLabel, capacityLabel);
        
        // Click để chọn nhanh
        card.setOnMouseClicked(e -> {
            selectTable(tableId, tableNumber);
            // Cập nhật ComboBox
            tableComboBox.setValue(tableNumber);
        });
        
        return card;
    }
    
    private void selectTableFromComboBox(int tableId, String tableNumber) {
        // Chọn bàn từ ComboBox (không tự động chuyển trạng thái)
        selectedTableId = tableId;
        selectedTableNumber = tableNumber;
        selectedTableLabel.setText("(" + tableNumber + " - Chưa xác nhận)");
        selectedTableLabel.setTextFill(javafx.scene.paint.Color.web("#ff9800"));
        
        // Highlight các card tương ứng
        highlightSelectedTable(tableNumber);
        
        // Tạo order mới nếu chưa có
        if (currentOrderId == -1) {
            createNewOrderWithoutTableStatus(tableId);
        }
    }

    private void selectTable(int tableId, String tableNumber) {
        // KHÔNG tự động cập nhật trạng thái bàn nữa
        selectedTableId = tableId;
        selectedTableNumber = tableNumber;
        selectedTableLabel.setText("(" + tableNumber + " - Chưa xác nhận)");
        selectedTableLabel.setTextFill(javafx.scene.paint.Color.web("#ff9800")); // Màu cam: chưa xác nhận
        
        // Highlight card đã chọn
        highlightSelectedTable(tableNumber);
        
        // Kiểm tra xem bàn có order OPEN không
        String checkSql = "SELECT id FROM orders WHERE table_id = ? AND status = 'OPEN' LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(checkSql)) {
            
            stmt.setInt(1, tableId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Có order OPEN rồi, load lên
                currentOrderId = rs.getInt("id");
                loadExistingOrder(currentOrderId);
            } else {
                // Tạo order mới NHƯNG KHÔNG CẬP NHẬT TRẠNG THÁI BÀN
                createNewOrderWithoutTableStatus(tableId);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể chọn bàn: " + e.getMessage());
        }
    }
    
    private void highlightSelectedTable(String tableNumber) {
        // Highlight bàn đang chọn trong FlowPane
        for (Node node : tablesPane.getChildren()) {
            if (node instanceof VBox) {
                VBox card = (VBox) node;
                if (card.getChildren().get(0) instanceof Label) {
                    Label label = (Label) card.getChildren().get(0);
                    if (label.getText().equals(tableNumber)) {
                        // Bàn được chọn: màu cam (chưa xác nhận)
                        card.setStyle("-fx-border-color: #ff9800; -fx-border-width: 3; -fx-border-radius: 8; " +
                                    "-fx-background-color: #fff3cd; -fx-background-radius: 8; -fx-padding: 10;");
                    } else {
                        // Bàn khác: màu xanh lá (available)
                        card.setStyle("-fx-border-color: #28a745; -fx-border-width: 2; -fx-border-radius: 8; " +
                                    "-fx-background-color: #d4edda; -fx-background-radius: 8; -fx-padding: 10;");
                    }
                }
            }
        }
    }
    
    private void createNewOrderWithoutTableStatus(int tableId) {
        // Tạo order mới NHƯNG KHÔNG cập nhật trạng thái bàn
        String sql = "INSERT INTO orders (display_id, order_date, total_price, status, table_id) VALUES (?, ?, 0, 'OPEN', ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            String displayId = String.format("%06d", new Random().nextInt(999999));
            stmt.setString(1, displayId);
            stmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(3, tableId);
            stmt.executeUpdate();
            
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                currentOrderId = keys.getInt(1);
                orderItems.clear();
                calculateTotal();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tạo order mới: " + e.getMessage());
        }
    }

    private void loadExistingOrder(int orderId) {
        orderItems.clear();
        String sql = "SELECT od.product_id, p.name, od.price_per_unit, od.quantity " +
                     "FROM order_details od JOIN products p ON od.product_id = p.id " +
                     "WHERE od.order_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                orderItems.add(new OrderItem(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getDouble("price_per_unit"),
                    rs.getInt("quantity"),
                    ""
                ));
            }
            calculateTotal();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateTableStatus(int tableId, String status) {
        String sql = "UPDATE tables SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, tableId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void updateTableStatus(Connection conn, int tableId, String status) throws SQLException {
        String sql = "UPDATE tables SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, tableId);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Trừ kho nguyên liệu dựa trên các món trong order
     * @param conn Database connection (sử dụng transaction)
     * @return true nếu thành công, false nếu nguyên liệu không đủ
     */
    private boolean deductIngredientStock(Connection conn) throws SQLException {
        // Lấy danh sách món trong order hiện tại
        String getOrderItemsSql = "SELECT product_id, quantity FROM order_details WHERE order_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(getOrderItemsSql)) {
            stmt.setInt(1, currentOrderId);
            ResultSet rs = stmt.executeQuery();
            
            // Duyệt qua từng món
            while (rs.next()) {
                int productId = rs.getInt("product_id");
                int quantity = rs.getInt("quantity");
                
                // Lấy công thức (recipe) của sản phẩm
                String getRecipeSql = "SELECT ingredient_id, quantity_needed FROM product_ingredients WHERE product_id = ?";
                
                try (PreparedStatement recipeStmt = conn.prepareStatement(getRecipeSql)) {
                    recipeStmt.setInt(1, productId);
                    ResultSet recipeRs = recipeStmt.executeQuery();
                    
                    // Duyệt qua từng nguyên liệu trong công thức
                    while (recipeRs.next()) {
                        int ingredientId = recipeRs.getInt("ingredient_id");
                        int quantityNeeded = recipeRs.getInt("quantity_needed");
                        int totalNeeded = quantityNeeded * quantity; // Tổng nguyên liệu cần
                        
                        // Kiểm tra tồn kho
                        String checkStockSql = "SELECT stock FROM ingredients WHERE id = ?";
                        try (PreparedStatement checkStmt = conn.prepareStatement(checkStockSql)) {
                            checkStmt.setInt(1, ingredientId);
                            ResultSet stockRs = checkStmt.executeQuery();
                            
                            if (stockRs.next()) {
                                int currentStock = stockRs.getInt("stock");
                                
                                // Kiểm tra đủ hàng không
                                if (currentStock < totalNeeded) {
                                    // Không đủ nguyên liệu
                                    return false;
                                }
                                
                                // Trừ kho
                                String updateStockSql = "UPDATE ingredients SET stock = stock - ? WHERE id = ?";
                                try (PreparedStatement updateStmt = conn.prepareStatement(updateStockSql)) {
                                    updateStmt.setInt(1, totalNeeded);
                                    updateStmt.setInt(2, ingredientId);
                                    updateStmt.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }
        }
        
        return true; // Thành công
    }

    private void loadCategories() {
        categoryBox.getChildren().clear();
        Button allBtn = new Button("Tất cả");
        allBtn.setOnAction(e -> loadProducts("All"));
        categoryBox.getChildren().add(allBtn);

        String sql = "SELECT name FROM categories";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String categoryName = rs.getString("name");
                Button categoryBtn = new Button(categoryName);
                categoryBtn.setOnAction(e -> loadProducts(categoryName));
                categoryBox.getChildren().add(categoryBtn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadProducts(String category) {
        productsPane.getChildren().clear();
        String sql = "SELECT p.id, p.name, p.price, p.image_path FROM products p ";
        if (!"All".equals(category)) {
            sql += "JOIN categories c ON p.category_id = c.id WHERE c.name = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (!"All".equals(category)) {
                stmt.setString(1, category);
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                VBox productCard = createProductCard(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getString("image_path")
                );
                productsPane.getChildren().add(productCard);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private VBox createProductCard(int id, String name, double price, String imagePath) {
        VBox card = new VBox(8);
        card.setPrefWidth(140);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 5; " +
                      "-fx-background-color: white; -fx-background-radius: 5; -fx-padding: 10;");
        card.setCursor(Cursor.HAND);

        ImageView imageView = new ImageView();
        imageView.setFitHeight(90);
        imageView.setFitWidth(90);
        imageView.setPreserveRatio(true);
        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                imageView.setImage(new Image(imgFile.toURI().toString()));
            }
        }

        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(120);
        nameLabel.setAlignment(Pos.CENTER);
        
        Label priceLabel = new Label(currencyFormat.format(price) + " đ");
        priceLabel.setFont(Font.font("System", 12));
        
        Button addButton = new Button("+ Thêm");
        addButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        addButton.setOnAction(e -> addProductToOrder(id, name, price));
        
        card.getChildren().addAll(imageView, nameLabel, priceLabel, addButton);
        return card;
    }

    private void addProductToOrder(int productId, String productName, double price) {
        if (selectedTableId == -1 || currentOrderId == -1) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bàn trước!");
            return;
        }

        // Kiểm tra xem sản phẩm đã có trong order chưa
        Optional<OrderItem> existing = orderItems.stream()
            .filter(item -> item.getProductId() == productId)
            .findFirst();
        
        if (existing.isPresent()) {
            // Tăng số lượng
            OrderItem item = existing.get();
            item.setQuantity(item.getQuantity() + 1);
            updateOrderDetail(productId, item.getQuantity());
        } else {
            // Thêm mới
            OrderItem newItem = new OrderItem(productId, productName, price, 1, "");
            orderItems.add(newItem);
            insertOrderDetail(productId, price, 1);
        }
        
        orderListView.refresh();
        calculateTotal();
    }

    private void insertOrderDetail(int productId, double price, int quantity) {
        String sql = "INSERT INTO order_details (order_id, product_id, quantity, price_per_unit) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, currentOrderId);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity);
            stmt.setDouble(4, price);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateOrderDetail(int productId, int quantity) {
        String sql = "UPDATE order_details SET quantity = ? WHERE order_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setInt(2, currentOrderId);
            stmt.setInt(3, productId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteOrderDetail(int productId) {
        String sql = "DELETE FROM order_details WHERE order_id = ? AND product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, currentOrderId);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupOrderListView() {
        orderListView.setItems(orderItems);
        orderListView.setCellFactory(param -> new ListCell<OrderItem>() {
            @Override
            protected void updateItem(OrderItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    VBox itemBox = new VBox(5);
                    
                    // Hàng 1: Tên sản phẩm và nút xóa
                    HBox row1 = new HBox(10);
                    row1.setAlignment(Pos.CENTER_LEFT);
                    
                    Label nameLabel = new Label(item.getProductName());
                    nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                    HBox.setHgrow(nameLabel, Priority.ALWAYS);
                    
                    Button deleteBtn = new Button("X");
                    deleteBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; " +
                                      "-fx-font-size: 10px; -fx-padding: 2 6 2 6;");
                    deleteBtn.setOnAction(e -> {
                        orderItems.remove(item);
                        deleteOrderDetail(item.getProductId());
                        orderListView.refresh();
                        calculateTotal();
                    });
                    
                    row1.getChildren().addAll(nameLabel, deleteBtn);
                    
                    // Hàng 2: Giá và số lượng
                    HBox row2 = new HBox(10);
                    row2.setAlignment(Pos.CENTER_LEFT);
                    
                    Label priceLabel = new Label(currencyFormat.format(item.getPrice()) + " đ");
                    HBox.setHgrow(priceLabel, Priority.ALWAYS);
                    
                    HBox quantityBox = createQuantityBox(item);
                    
                    row2.getChildren().addAll(priceLabel, quantityBox);
                    
                    // Hàng 3: Ghi chú
                    HBox row3 = new HBox(5);
                    Label noteLabel = new Label("Ghi chú:");
                    noteLabel.setFont(Font.font("System", 11));
                    TextField noteField = new TextField(item.getNote());
                    noteField.setPromptText("Thêm ghi chú...");
                    noteField.setPrefWidth(200);
                    noteField.textProperty().addListener((obs, old, newVal) -> item.setNote(newVal));
                    HBox.setHgrow(noteField, Priority.ALWAYS);
                    row3.getChildren().addAll(noteLabel, noteField);
                    
                    itemBox.getChildren().addAll(row1, row2, row3);
                    setGraphic(itemBox);
                }
            }
        });
    }

    private HBox createQuantityBox(OrderItem item) {
        HBox quantityBox = new HBox(5);
        quantityBox.setAlignment(Pos.CENTER);
        
        Button minusBtn = new Button("-");
        minusBtn.setStyle("-fx-font-size: 12px; -fx-padding: 2 8 2 8;");
        
        Label quantityLabel = new Label(String.valueOf(item.getQuantity()));
        quantityLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        quantityLabel.setMinWidth(30);
        quantityLabel.setAlignment(Pos.CENTER);
        
        Button plusBtn = new Button("+");
        plusBtn.setStyle("-fx-font-size: 12px; -fx-padding: 2 8 2 8;");

        minusBtn.setOnAction(e -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                updateOrderDetail(item.getProductId(), item.getQuantity());
            } else {
                orderItems.remove(item);
                deleteOrderDetail(item.getProductId());
            }
            orderListView.refresh();
            calculateTotal();
        });
        
        plusBtn.setOnAction(e -> {
            item.setQuantity(item.getQuantity() + 1);
            updateOrderDetail(item.getProductId(), item.getQuantity());
            orderListView.refresh();
            calculateTotal();
        });

        item.quantityProperty().addListener((obs, oldVal, newVal) -> {
            quantityLabel.setText(newVal.toString());
        });

        quantityBox.getChildren().addAll(minusBtn, quantityLabel, plusBtn);
        return quantityBox;
    }

    private void calculateTotal() {
        double subtotal = orderItems.stream()
            .mapToDouble(item -> item.getPrice() * item.getQuantity())
            .sum();
        
        // Tính chiết khấu
        double discountAmount = 0;
        try {
            double discountValue = Double.parseDouble(discountValueField.getText().isEmpty() ? "0" : discountValueField.getText());
            String discountType = discountTypeCombo.getValue();
            
            if ("PERCENT".equals(discountType)) {
                discountAmount = Math.round(subtotal * discountValue / 100.0 * 100) / 100.0;
            } else {
                discountAmount = discountValue;
            }
        } catch (NumberFormatException e) {
            discountAmount = 0;
        }
        
        // Tính VAT
        double vatAmount = 0;
        try {
            double vatPercent = Double.parseDouble(vatPercentField.getText().isEmpty() ? "0" : vatPercentField.getText());
            vatAmount = Math.round((subtotal - discountAmount) * vatPercent / 100.0 * 100) / 100.0;
        } catch (NumberFormatException e) {
            vatAmount = 0;
        }
        
        double total = subtotal - discountAmount + vatAmount;
        
        subtotalLabel.setText(currencyFormat.format(subtotal) + " đ");
        discountLabel.setText(currencyFormat.format(discountAmount) + " đ");
        vatLabel.setText(currencyFormat.format(vatAmount) + " đ");
        totalLabel.setText(currencyFormat.format(total) + " đ");
    }

    private void calculateChange() {
        try {
            double total = Double.parseDouble(totalLabel.getText().replaceAll("[^0-9]", ""));
            double cashGiven = Double.parseDouble(cashGivenField.getText().isEmpty() ? "0" : cashGivenField.getText());
            double change = Math.max(cashGiven - total, 0);
            changeLabel.setText(currencyFormat.format(change) + " đ");
        } catch (NumberFormatException e) {
            changeLabel.setText("0 đ");
        }
    }

    private void handlePayment() {
        if (selectedTableId == -1 || currentOrderId == -1) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn bàn trước!");
            return;
        }
        
        if (orderItems.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Order đang trống!");
            return;
        }

        // DIALOG XÁC NHẬN BÀN TRƯỚC KHI THANH TOÁN
        Alert confirmTable = new Alert(Alert.AlertType.CONFIRMATION);
        confirmTable.setTitle("Xác nhận bàn");
        confirmTable.setHeaderText("Xác nhận bàn trước khi thanh toán");
        confirmTable.setContentText("Bạn xác nhận order này cho " + selectedTableNumber + " ?\n\n" +
                                   "Lưu ý: Sau khi xác nhận, bàn sẽ chuyển sang trạng thái 'Đang dùng'.");
        
        ButtonType confirmBtn = new ButtonType("Xác nhận", ButtonBar.ButtonData.OK_DONE);
        ButtonType changeBtn = new ButtonType("Đổi bàn", ButtonBar.ButtonData.OTHER);
        ButtonType cancelBtn = new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        confirmTable.getButtonTypes().setAll(confirmBtn, changeBtn, cancelBtn);
        
        Optional<ButtonType> tableConfirmResult = confirmTable.showAndWait();
        
        if (tableConfirmResult.isPresent()) {
            if (tableConfirmResult.get() == changeBtn) {
                // User muốn đổi bàn, focus vào ComboBox
                tableComboBox.requestFocus();
                tableComboBox.show();
                return;
            } else if (tableConfirmResult.get() == cancelBtn) {
                // User hủy thanh toán
                return;
            }
            // Nếu là confirmBtn, tiếp tục thanh toán
        } else {
            return; // User đóng dialog
        }

        try {
            double subtotal = orderItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
            double discountValue = Double.parseDouble(discountValueField.getText().isEmpty() ? "0" : discountValueField.getText());
            String discountType = discountTypeCombo.getValue();
            double vatPercent = Double.parseDouble(vatPercentField.getText().isEmpty() ? "0" : vatPercentField.getText());
            double cashGiven = Double.parseDouble(cashGivenField.getText().isEmpty() ? "0" : cashGivenField.getText());
            
            double discountAmount = 0;
            if ("PERCENT".equals(discountType)) {
                discountAmount = Math.round(subtotal * discountValue / 100.0 * 100) / 100.0;
            } else {
                discountAmount = discountValue;
            }
            
            double vatAmount = Math.round((subtotal - discountAmount) * vatPercent / 100.0 * 100) / 100.0;
            double total = subtotal - discountAmount + vatAmount;
            double change = Math.max(cashGiven - total, 0);
            
            if (cashGiven < total) {
                showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Tiền khách đưa chưa đủ!");
                return;
            }
            
            // Cập nhật order
            String sql = "UPDATE orders SET status = 'PAID', paid_at = ?, total_price = ?, " +
                        "discount_type = ?, discount_value = ?, vat_percent = ?, cash_given = ?, change_amount = ? " +
                        "WHERE id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false); // Bắt đầu transaction
                
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
                    stmt.setDouble(2, total);
                    stmt.setString(3, discountType);
                    stmt.setDouble(4, discountValue);
                    stmt.setDouble(5, vatPercent);
                    stmt.setDouble(6, cashGiven);
                    stmt.setDouble(7, change);
                    stmt.setInt(8, currentOrderId);
                    stmt.executeUpdate();
                }
                
                // TRỪ KHO NGUYÊN LIỆU
                boolean stockSuccess = deductIngredientStock(conn);
                if (!stockSuccess) {
                    conn.rollback();
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Nguyên liệu không đủ trong kho!");
                    return;
                }
                
                // CẬP NHẬT TRẠNG THÁI BÀN VỀ TRỐNG (SAU KHI THANH TOÁN XONG)
                updateTableStatus(conn, selectedTableId, "Trống");
                
                conn.commit(); // Commit transaction
                
                // Cập nhật UI
                selectedTableLabel.setText("(Đã thanh toán)");
                selectedTableLabel.setTextFill(javafx.scene.paint.Color.web("#28a745")); // Màu xanh: thành công
                
                showAlert(Alert.AlertType.INFORMATION, "Thành công", 
                         "Thanh toán thành công cho " + selectedTableNumber + "\nTổng: " + currencyFormat.format(total) + " đ");
                
                printButton.setDisable(false);
                loadTables(); // Refresh danh sách bàn
                
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể thanh toán: " + e.getMessage());
            }
            
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Vui lòng nhập đúng định dạng số!");
        }
    }

    private void handlePrint() {
        if (currentOrderId == -1) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Không có order để in!");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/mycoffeeshop/fxml/invoice_preview.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Xem trước hóa đơn");
            stage.initModality(Modality.APPLICATION_MODAL);
            
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            
            InvoicePreviewController controller = loader.getController();
            controller.loadInvoiceData(currentOrderId);
            
            stage.showAndWait();
            
            // Reset sau khi in
            resetOrder();
            
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể mở giao diện in: " + e.getMessage());
        }
    }

    private void resetOrder() {
        selectedTableId = -1;
        selectedTableNumber = "";
        currentOrderId = -1;
        orderItems.clear();
        tableComboBox.setValue(null);
        selectedTableLabel.setText("(Chưa chọn)");
        selectedTableLabel.setTextFill(javafx.scene.paint.Color.web("#ff9800"));
        discountValueField.clear();
        vatPercentField.clear();
        cashGivenField.clear();
        calculateTotal();
        printButton.setDisable(true);
        
        // Reset highlight của tất cả các bàn
        for (Node node : tablesPane.getChildren()) {
            if (node instanceof VBox) {
                VBox card = (VBox) node;
                card.setStyle("-fx-border-color: #28a745; -fx-border-width: 2; -fx-border-radius: 8; " +
                            "-fx-background-color: #d4edda; -fx-background-radius: 8; -fx-padding: 10;");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
