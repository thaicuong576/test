package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.CartItem;
import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class Pos_tabController implements Initializable {

    @FXML private FlowPane productsGrid;
    @FXML private ListView<CartItem> cartListView;
    @FXML private Label subtotalLabel;
    @FXML private Label discountLabel;
    @FXML private Label totalLabel;
    @FXML private Button placeOrderButton;
    @FXML private HBox categoryBox;

    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupCartListView();
        loadCategories();
        loadProducts("All"); 
        
        placeOrderButton.setOnAction(e -> handlePlaceOrder());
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
        productsGrid.getChildren().clear();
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
            while(rs.next()) {
                VBox productCard = createProductCard(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getString("image_path")
                );
                productsGrid.getChildren().add(productCard);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private VBox createProductCard(int id, String name, double price, String imagePath) {
        VBox card = new VBox(10);
        card.setPrefWidth(150);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-padding: 10;");
        card.setCursor(Cursor.HAND);

        ImageView imageView = new ImageView();
        imageView.setFitHeight(100);
        imageView.setFitWidth(100);
        imageView.setPreserveRatio(true);
        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);
            if(imgFile.exists()){
                imageView.setImage(new Image(imgFile.toURI().toString()));
            }
        }

        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        Label priceLabel = new Label(String.format("%,.0f đ", price));
        
        Button addButton = new Button("Thêm");
        addButton.setOnAction(e -> addToCart(id, name, price));
        
        card.getChildren().addAll(imageView, nameLabel, priceLabel, addButton);
        return card;
    }

    private void addToCart(int id, String name, double price) {
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProductId() == id)
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + 1);
        } else {
            cartItems.add(new CartItem(id, name, price, 1));
        }
        updateTotals();
        cartListView.refresh();
    }

    private void setupCartListView() {
        cartListView.setItems(cartItems);
        cartListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(10);
                    hbox.setAlignment(Pos.CENTER_LEFT);
                    VBox namePriceBox = new VBox(2);
                    Label nameLabel = new Label(item.getProductName());
                    nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                    Label priceLabel = new Label(String.format("%,.0f đ", item.getPrice()));
                    namePriceBox.getChildren().addAll(nameLabel, priceLabel);
                    
                    HBox quantityBox = createQuantityBox(item);
                    HBox growBox = new HBox();
                    HBox.setHgrow(growBox, Priority.ALWAYS);
                    
                    hbox.getChildren().addAll(namePriceBox, growBox, quantityBox);
                    setGraphic(hbox);
                }
            }
        });
    }

    private HBox createQuantityBox(CartItem item) {
        HBox quantityBox = new HBox(5);
        quantityBox.setAlignment(Pos.CENTER);
        Button minusBtn = new Button("-");
        Label quantityLabel = new Label(String.valueOf(item.getQuantity()));
        Button plusBtn = new Button("+");

        minusBtn.setOnAction(e -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
            } else {
                cartItems.remove(item);
            }
            updateTotals();
            cartListView.refresh();
        });
        
        plusBtn.setOnAction(e -> {
            item.setQuantity(item.getQuantity() + 1);
            updateTotals();
            cartListView.refresh();
        });

        item.quantityProperty().addListener((obs, oldVal, newVal) -> {
            quantityLabel.setText(newVal.toString());
        });

        quantityBox.getChildren().addAll(minusBtn, quantityLabel, plusBtn);
        return quantityBox;
    }

    private void updateTotals() {
        double subtotal = cartItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
        double discount = 0;
        double total = subtotal - discount;

        subtotalLabel.setText(String.format("%,.0f đ", subtotal));
        discountLabel.setText(String.format("%,.0f đ", discount));
        totalLabel.setText(String.format("%,.0f đ", total));
    }

    private void handlePlaceOrder() {
        if (cartItems.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Giỏ hàng đang trống!").show();
            return;
        }

        double total = cartItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
        String displayId = String.format("%06d", new Random().nextInt(999999));

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); 

            String orderSql = "INSERT INTO orders (display_id, order_date, total_price) VALUES (?, ?, ?)";
            PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setString(1, displayId);
            Timestamp orderDate = new Timestamp(new Date().getTime());
            orderStmt.setTimestamp(2, orderDate);
            orderStmt.setDouble(3, total);
            orderStmt.executeUpdate();

            ResultSet generatedKeys = orderStmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int orderId = generatedKeys.getInt(1);

                String detailSql = "INSERT INTO order_details (order_id, product_id, quantity, price_per_unit) VALUES (?, ?, ?, ?)";
                PreparedStatement detailStmt = conn.prepareStatement(detailSql);
                
                for (CartItem item : cartItems) {
                    detailStmt.setInt(1, orderId);
                    detailStmt.setInt(2, item.getProductId());
                    detailStmt.setInt(3, item.getQuantity());
                    detailStmt.setDouble(4, item.getPrice());
                    detailStmt.addBatch();
                }
                detailStmt.executeBatch();
            }

            conn.commit(); 
            
            // in hóa đơn 
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Thanh toán thành công!");
            confirmation.setHeaderText("Mã đơn hàng: " + displayId);
            confirmation.setContentText("Bạn có muốn in hóa đơn không?");
            
            ButtonType printButton = new ButtonType("In hóa đơn");
            ButtonType finishButton = new ButtonType("Hoàn tất", ButtonBar.ButtonData.CANCEL_CLOSE);
            
            confirmation.getButtonTypes().setAll(printButton, finishButton);

            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == printButton) {
                printReceipt(displayId, orderDate, FXCollections.observableArrayList(cartItems));
            }

            // Dọn dẹp giỏ hàng
            cartItems.clear();
            updateTotals();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Lỗi khi lưu đơn hàng: " + e.getMessage()).show();
        }
    }

    private void printReceipt(String displayId, Timestamp orderDate, List<CartItem> items) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(placeOrderButton.getScene().getWindow())) {
            Node receiptNode = createReceiptNode(displayId, orderDate, items);
            boolean success = job.printPage(receiptNode);
            if (success) {
                job.endJob();
            }
        }
    }

    private Node createReceiptNode(String displayId, Timestamp orderDate, List<CartItem> items) {
        VBox receiptLayout = new VBox(5);
        receiptLayout.setPadding(new Insets(20));
        receiptLayout.setPrefWidth(280); // Chiều rộng của hóa đơn in nhiệt (khoảng 80mm)

        Text title = new Text("CASH RECEIPT");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 16));
        
        Text shopName = new Text("My Coffee Shop");
        shopName.setFont(Font.font("Monospaced", 10));

        Text dateTime = new Text("Date: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(orderDate));
        dateTime.setFont(Font.font("Monospaced", 10));

        Separator separator1 = new Separator();

        GridPane itemsGrid = new GridPane();
        itemsGrid.setHgap(10);
        itemsGrid.setVgap(5);

        itemsGrid.add(new Text("Description"), 0, 0);
        itemsGrid.add(new Text("Price"), 1, 0);

        double subtotal = 0;
        int rowIndex = 1;
        for (CartItem item : items) {
            double lineTotal = item.getPrice() * item.getQuantity();
            subtotal += lineTotal;
            
            Text itemName = new Text(String.format("%s (x%d)", item.getProductName(), item.getQuantity()));
            itemName.setFont(Font.font("Monospaced", 10));
            
            Text itemPrice = new Text(String.format("%,.0f", lineTotal));
            itemPrice.setFont(Font.font("Monospaced", 10));
            
            itemsGrid.add(itemName, 0, rowIndex);
            itemsGrid.add(itemPrice, 1, rowIndex);
            rowIndex++;
        }

        Separator separator2 = new Separator();
        
        HBox totalBox = new HBox(10);
        totalBox.setAlignment(Pos.CENTER_RIGHT);
        Text totalLabelText = new Text("Total");
        totalLabelText.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));
        Text totalValueText = new Text(String.format("%,.0f đ", subtotal));
        totalValueText.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));
        totalBox.getChildren().addAll(totalLabelText, totalValueText);
        
        Text thankYou = new Text("Thank you for shopping!");
        thankYou.setFont(Font.font("Monospaced", 10));

        receiptLayout.getChildren().addAll(
            title, shopName, dateTime, separator1, 
            itemsGrid, separator2, totalBox, thankYou
        );
        
        return receiptLayout;
    }
}