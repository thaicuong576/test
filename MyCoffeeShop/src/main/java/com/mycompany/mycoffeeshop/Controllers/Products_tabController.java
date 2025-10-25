package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import java.io.File; 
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
import javafx.scene.image.Image; 
import javafx.scene.image.ImageView; 
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Products_tabController {

    // Bảng sản phẩm
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, String> prodImageCol;
    @FXML private TableColumn<Product, String> prodNameCol;
    @FXML private TableColumn<Product, String> prodCategoryCol;
    @FXML private TableColumn<Product, String> prodPriceCol;
    @FXML private TableColumn<Product, String> prodRecipeCol;
    @FXML private TableColumn<Product, Integer> prodProducibleCol;

    // Bảng kho
    @FXML private TableView<Ingredient> ingredientsTable;
    @FXML private TableColumn<Ingredient, String> ingNameCol;
    @FXML private TableColumn<Ingredient, String> ingStockCol;
    @FXML private TableColumn<Ingredient, String> ingCostCol;

    // Form nhập kho
    @FXML private TextField ingNameField;
    @FXML private TextField ingQuantityField;
    @FXML private TextField ingCostField;
    @FXML private ComboBox<String> ingUnitComboBox;
    @FXML private Button addIngredientBtn;
    
    // Nút quản lý sản phẩm
    @FXML private Button addProductBtn;
    @FXML private Button editProductBtn;
    @FXML private Button deleteProductBtn;

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final ObservableList<Ingredient> ingredientList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        setupProductTable();
        setupIngredientTable();
        setupUnitComboBox();
        
        loadIngredients();
        loadProducts();

        addIngredientBtn.setOnAction(e -> handleAddIngredient());
        addProductBtn.setOnAction(e -> handleAddProduct());
        editProductBtn.setOnAction(e -> handleEditProduct());
        deleteProductBtn.setOnAction(e -> handleDeleteProduct());
    }

    private void setupProductTable() {
        prodNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        prodCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        prodPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        prodRecipeCol.setCellValueFactory(new PropertyValueFactory<>("recipe"));
        prodProducibleCol.setCellValueFactory(new PropertyValueFactory<>("producibleQuantity"));
        
        prodImageCol.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
        prodImageCol.setCellFactory(param -> {
            ImageView imageView = new ImageView();
            imageView.setFitHeight(80);
            imageView.setFitWidth(80);
            imageView.setPreserveRatio(true);
            
            TableCell<Product, String> cell = new TableCell<>() {
                @Override
                protected void updateItem(String imagePath, boolean empty) {
                    super.updateItem(imagePath, empty);
                    if (empty || imagePath == null || imagePath.isEmpty()) {
                        setGraphic(null);
                    } else {
                        File imgFile = new File(imagePath);
                        if(imgFile.exists()) {
                            imageView.setImage(new Image(imgFile.toURI().toString()));
                            setGraphic(imageView);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            };
            return cell;
        });
    }

    private void setupIngredientTable() {
        ingNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        ingStockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        ingCostCol.setCellValueFactory(new PropertyValueFactory<>("cost"));
    }
    
    private void setupUnitComboBox() {
        ObservableList<String> units = FXCollections.observableArrayList("g", "ml", "lon", "chai", "quả");
        ingUnitComboBox.setItems(units);
    }

    private void loadIngredients() {
        ingredientList.clear();
        String sql = "SELECT id, name, cost, stock, unit FROM ingredients";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                ingredientList.add(new Ingredient(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("cost"),
                    rs.getInt("stock"),
                    rs.getString("unit")
                ));
            }
            ingredientsTable.setItems(ingredientList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadProducts() {
        productList.clear();
        Map<Integer, Integer> ingredientStockMap = new HashMap<>();
        for (Ingredient ing : ingredientList) {
            ingredientStockMap.put(ing.getId(), ing.getStockValue());
        }

        String sql = "SELECT p.id, p.name, c.name AS category_name, p.price, p.image_path " +
                     "FROM products p JOIN categories c ON p.category_id = c.id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int productId = rs.getInt("id");
                Product product = new Product(
                    productId,
                    rs.getString("name"),
                    rs.getString("category_name"),
                    rs.getDouble("price"),
                    rs.getString("image_path")
                );

                String recipeSql = "SELECT i.name, pi.quantity_needed, i.unit, i.id " +
                                   "FROM product_ingredients pi JOIN ingredients i ON pi.ingredient_id = i.id " +
                                   "WHERE pi.product_id = ?";
                try (PreparedStatement recipeStmt = conn.prepareStatement(recipeSql)) {
                    recipeStmt.setInt(1, productId);
                    ResultSet recipeRs = recipeStmt.executeQuery();

                    int minProducible = Integer.MAX_VALUE;
                    StringBuilder recipeBuilder = new StringBuilder();

                    while (recipeRs.next()) {
                        String ingName = recipeRs.getString("name");
                        int quantityNeeded = recipeRs.getInt("quantity_needed");
                        String unit = recipeRs.getString("unit");
                        int ingId = recipeRs.getInt("id");

                        recipeBuilder.append(ingName).append(" (").append(quantityNeeded).append(" ").append(unit).append(")\n");
                        
                        int stock = ingredientStockMap.getOrDefault(ingId, 0);
                        if (quantityNeeded > 0) {
                            minProducible = Math.min(minProducible, stock / quantityNeeded);
                        }
                    }
                    product.setRecipe(recipeBuilder.toString().trim());
                    product.setProducibleQuantity(minProducible == Integer.MAX_VALUE ? 0 : minProducible);
                }
                productList.add(product);
            }
            productsTable.setItems(productList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleAddIngredient() {
        String name = ingNameField.getText().trim();
        String unit = ingUnitComboBox.getValue();

        if (name.isEmpty() || ingQuantityField.getText().isEmpty() || ingCostField.getText().isEmpty() || unit == null || unit.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Vui lòng nhập đầy đủ thông tin.").showAndWait();
            return;
        }

        int quantity;
        double cost;
        try {
            quantity = Integer.parseInt(ingQuantityField.getText());
            cost = Double.parseDouble(ingCostField.getText());
            if (quantity <= 0 || cost < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Số lượng và Giá cost phải là số dương.").showAndWait();
            return;
        }

        String checkSql = "SELECT id, stock FROM ingredients WHERE name = ?";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, name);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                int existingId = rs.getInt("id");
                int currentStock = rs.getInt("stock");
                int newStock = currentStock + quantity;

                String updateSql = "UPDATE ingredients SET stock = ?, cost = ? WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, newStock);
                updateStmt.setDouble(2, cost);
                updateStmt.setInt(3, existingId);
                updateStmt.executeUpdate();

                new Alert(Alert.AlertType.INFORMATION, "Đã cập nhật số lượng cho '" + name + "'.").showAndWait();
            } else {
                String insertSql = "INSERT INTO ingredients (name, cost, stock, unit) VALUES (?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, name);
                insertStmt.setDouble(2, cost);
                insertStmt.setInt(3, quantity);
                insertStmt.setString(4, unit);
                insertStmt.executeUpdate();

                new Alert(Alert.AlertType.INFORMATION, "Đã thêm nguyên liệu mới '" + name + "' vào kho.").showAndWait();
            }

            ingNameField.clear();
            ingQuantityField.clear();
            ingCostField.clear();
            ingUnitComboBox.setValue(null);
            
            loadIngredients();
            loadProducts();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage()).showAndWait();
        }
    }

    private void handleAddProduct() {
        showProductDialog(null);
    }

    private void handleEditProduct() {
        Product selectedProduct = productsTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn một sản phẩm để sửa.").showAndWait();
            return;
        }
        showProductDialog(selectedProduct);
    }

    private void handleDeleteProduct() {
        Product selectedProduct = productsTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn một sản phẩm để xóa.").showAndWait();
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc muốn xóa sản phẩm '" + selectedProduct.getName() + "' không?", ButtonType.YES, ButtonType.NO);
        confirmation.setTitle("Xác nhận xóa");
        confirmation.setHeaderText(null);
        
        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "DELETE FROM products WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selectedProduct.getIdValue());
                stmt.executeUpdate();
                
                loadProducts();
            } catch (SQLException e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Lỗi khi xóa sản phẩm.").showAndWait();
            }
        }
    }

    private void showProductDialog(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/mycoffeeshop/fxml/product_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Thông tin sản phẩm");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(productsTable.getScene().getWindow());
            
            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            Product_dialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setProduct(product);

            dialogStage.showAndWait();
            
            loadIngredients();
            loadProducts();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class Product {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty category;
        private final SimpleStringProperty price;
        private final SimpleStringProperty recipe;
        private final SimpleIntegerProperty producibleQuantity;
        private final SimpleStringProperty imagePath;

        public Product(int id, String name, String category, double price, String imagePath) {
            this.id = new SimpleIntegerProperty(id);
            this.name = new SimpleStringProperty(name);
            this.category = new SimpleStringProperty(category);
            this.price = new SimpleStringProperty(String.format("%,.0f đ", price));
            this.recipe = new SimpleStringProperty("");
            this.producibleQuantity = new SimpleIntegerProperty(0);
            this.imagePath = new SimpleStringProperty(imagePath);
        }

        public int getIdValue() { return id.get(); }
        public String getName() { return name.get(); }
        public String getCategory() { return category.get(); }
        public String getPrice() { return price.get(); }
        public String getRecipe() { return recipe.get(); }
        public void setRecipe(String recipe) { this.recipe.set(recipe); }
        public int getProducibleQuantity() { return producibleQuantity.get(); }
        public void setProducibleQuantity(int quantity) { this.producibleQuantity.set(quantity); }
        public String getImagePath() { return imagePath.get(); }
    }
    
    public static class Ingredient {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty cost;
        private final SimpleStringProperty stock;
        private final int stockValue;

        public Ingredient(int id, String name, double cost, int stock, String unit) {
            this.id = new SimpleIntegerProperty(id);
            this.name = new SimpleStringProperty(name);
            this.cost = new SimpleStringProperty(String.format("%,.0f đ", cost));
            this.stock = new SimpleStringProperty(stock + " " + unit);
            this.stockValue = stock;
        }

        public int getId() { return id.get(); }
        public String getName() { return name.get(); }
        public String getCost() { return cost.get(); }
        public String getStock() { return stock.get(); }
        public int getStockValue() { return stockValue; }
    }
}