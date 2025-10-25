package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Product_dialogController {

    @FXML private Label titleLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField priceField;
    @FXML private TableView<RecipeItem> recipeTable;
    @FXML private TableColumn<RecipeItem, String> recipeIngNameCol;
    @FXML private TableColumn<RecipeItem, Integer> recipeQuantityCol;
    @FXML private TableColumn<RecipeItem, Void> recipeActionCol;
    @FXML private ComboBox<Ingredient> addIngredientComboBox;
    @FXML private TextField addIngredientQuantityField;
    @FXML private Button addIngredientToRecipeBtn;
    @FXML private Label errorLabel;
    

    @FXML private ImageView productImageView;
    @FXML private Button chooseImageBtn;
    @FXML private Label imagePathLabel;

    private Stage dialogStage;
    private Products_tabController.Product product;
    private boolean isNewProduct = true;
    private final ObservableList<RecipeItem> recipeItems = FXCollections.observableArrayList();
    private final ObservableList<Ingredient> allIngredients = FXCollections.observableArrayList();
    private final ObservableList<String> allCategories = FXCollections.observableArrayList();
    
    private File selectedImageFile;
    private String currentImagePath;
    

    private final String IMAGE_DIRECTORY = System.getProperty("user.home") + File.separator + "MyCoffeeShopImages";

    @FXML
    private void initialize() {
        recipeIngNameCol.setCellValueFactory(new PropertyValueFactory<>("ingredientName"));
        recipeQuantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        setupDeleteButtonColumn();
        recipeTable.setItems(recipeItems);

        loadInitialData();

        addIngredientToRecipeBtn.setOnAction(e -> addIngredientToRecipe());
        

        chooseImageBtn.setOnAction(e -> handleChooseImage());

 
        new File(IMAGE_DIRECTORY).mkdirs();
    }

    public void setDialogStage(Stage dialogStage) { 
        this.dialogStage = dialogStage; 
    }

    public void setProduct(Products_tabController.Product product) {
        this.product = product;
        isNewProduct = (product == null);

        if (!isNewProduct) {
            titleLabel.setText("Cập nhật sản phẩm");
            nameField.setText(product.getName());
            priceField.setText(product.getPrice().replaceAll("[^\\d]", ""));
            categoryComboBox.setValue(product.getCategory());
            loadRecipeForProduct(product.getIdValue());
            
            // Hiển thị hình ảnh hiện tại (nếu có)
            currentImagePath = product.getImagePath();
            if (currentImagePath != null && !currentImagePath.isEmpty()) {
                File imgFile = new File(currentImagePath);
                if (imgFile.exists()) {
                    productImageView.setImage(new Image(imgFile.toURI().toString()));
                    imagePathLabel.setText(imgFile.getName());
                } else {
                    imagePathLabel.setText("Không tìm thấy ảnh.");
                }
            }
        } else {
            titleLabel.setText("Thêm sản phẩm mới");
        }
    }
    
    private void loadInitialData() {
        String catSql = "SELECT name FROM categories";
        String ingSql = "SELECT id, name, unit FROM ingredients";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement catStmt = conn.createStatement();
             ResultSet catRs = catStmt.executeQuery(catSql);
             Statement ingStmt = conn.createStatement();
             ResultSet ingRs = ingStmt.executeQuery(ingSql)) {

            while (catRs.next()) {
                allCategories.add(catRs.getString("name"));
            }
            categoryComboBox.setItems(allCategories);

            while (ingRs.next()) {
                allIngredients.add(new Ingredient(ingRs.getInt("id"), ingRs.getString("name"), ingRs.getString("unit")));
            }
            addIngredientComboBox.setItems(allIngredients);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadRecipeForProduct(int productId) {
        recipeItems.clear();
        String sql = "SELECT i.id, i.name, i.unit, pi.quantity_needed " +
                     "FROM product_ingredients pi JOIN ingredients i ON pi.ingredient_id = i.id " +
                     "WHERE pi.product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                recipeItems.add(new RecipeItem(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("quantity_needed"),
                    rs.getString("unit")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void handleChooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn hình ảnh sản phẩm");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(dialogStage);
        if (file != null) {
            selectedImageFile = file;
            productImageView.setImage(new Image(file.toURI().toString()));
            imagePathLabel.setText(file.getName());
        }
    }

    private void addIngredientToRecipe() {
        Ingredient selectedIngredient = addIngredientComboBox.getValue();
        if (selectedIngredient == null) {
            errorLabel.setText("Vui lòng chọn nguyên liệu.");
            return;
        }
        
        for (RecipeItem item : recipeItems) {
            if (item.getIngredientId() == selectedIngredient.getId()) {
                errorLabel.setText("Nguyên liệu đã có trong công thức.");
                return;
            }
        }
        
        try {
            int quantity = Integer.parseInt(addIngredientQuantityField.getText());
            if (quantity <= 0) throw new NumberFormatException();
            
            recipeItems.add(new RecipeItem(selectedIngredient.getId(), selectedIngredient.getName(), quantity, selectedIngredient.getUnit()));
            addIngredientComboBox.setValue(null);
            addIngredientQuantityField.clear();
            errorLabel.setText("");

        } catch (NumberFormatException e) {
            errorLabel.setText("Số lượng không hợp lệ.");
        }
    }
    
    @FXML
    private void handleSave() {
        if(nameField.getText().isEmpty() || priceField.getText().isEmpty() || categoryComboBox.getValue() == null || recipeItems.isEmpty()){
            errorLabel.setText("Vui lòng nhập đủ thông tin và công thức.");
            return;
        }
        
        if (selectedImageFile != null) {
            try {
                Path sourcePath = selectedImageFile.toPath();
                String newFileName = System.currentTimeMillis() + "_" + selectedImageFile.getName();
                Path destinationPath = Paths.get(IMAGE_DIRECTORY, newFileName);
                
                Files.copy(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);
                
                currentImagePath = destinationPath.toString();
                
            } catch (IOException e) {
                e.printStackTrace();
                errorLabel.setText("Lỗi: Không thể lưu file ảnh.");
                return;
            }
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            int productId;
            if (isNewProduct) {
                String sql = "INSERT INTO products (name, price, category_id, image_path) VALUES (?, ?, (SELECT id FROM categories WHERE name = ?), ?)";
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                stmt.setString(1, nameField.getText());
                stmt.setDouble(2, Double.parseDouble(priceField.getText()));
                stmt.setString(3, categoryComboBox.getValue());
                stmt.setString(4, currentImagePath);
                stmt.executeUpdate();
                
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if(generatedKeys.next()){
                    productId = generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Tạo sản phẩm thất bại, không nhận được ID.");
                }
            } else {
                productId = product.getIdValue();
                String sql = "UPDATE products SET name = ?, price = ?, category_id = (SELECT id FROM categories WHERE name = ?), image_path = ? WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, nameField.getText());
                stmt.setDouble(2, Double.parseDouble(priceField.getText()));
                stmt.setString(3, categoryComboBox.getValue());
                stmt.setString(4, currentImagePath);
                stmt.setInt(5, productId);
                stmt.executeUpdate();
                
                PreparedStatement deleteRecipeStmt = conn.prepareStatement("DELETE FROM product_ingredients WHERE product_id = ?");
                deleteRecipeStmt.setInt(1, productId);
                deleteRecipeStmt.executeUpdate();
            }

            String recipeSql = "INSERT INTO product_ingredients (product_id, ingredient_id, quantity_needed) VALUES (?, ?, ?)";
            PreparedStatement recipeStmt = conn.prepareStatement(recipeSql);
            for(RecipeItem item : recipeItems){
                recipeStmt.setInt(1, productId);
                recipeStmt.setInt(2, item.getIngredientId());
                recipeStmt.setInt(3, item.getQuantity());
                recipeStmt.addBatch();
            }
            recipeStmt.executeBatch();
            
            conn.commit();
            dialogStage.close();

        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            errorLabel.setText("Lỗi: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
    
    private void setupDeleteButtonColumn() {
        recipeActionCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Xóa");

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                    deleteButton.setOnAction(event -> recipeItems.remove(getTableRow().getItem()));
                }
            }
        });
    }


    public static class RecipeItem {
        private final SimpleIntegerProperty ingredientId;
        private final SimpleStringProperty ingredientName;
        private final SimpleIntegerProperty quantity;
        private final SimpleStringProperty unit;

        public RecipeItem(int ingredientId, String ingredientName, int quantity, String unit) {
            this.ingredientId = new SimpleIntegerProperty(ingredientId);
            this.ingredientName = new SimpleStringProperty(ingredientName);
            this.quantity = new SimpleIntegerProperty(quantity);
            this.unit = new SimpleStringProperty(unit);
        }

        public int getIngredientId() { return ingredientId.get(); }
        public String getIngredientName() { return ingredientName.get(); }
        public int getQuantity() { return quantity.get(); }
        public String getUnit() { return unit.get(); }
    }

    public static class Ingredient {
        private final int id;
        private final String name;
        private final String unit;

        public Ingredient(int id, String name, String unit) {
            this.id = id;
            this.name = name;
            this.unit = unit;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getUnit() { return unit; }

        @Override
        public String toString() {
            return name;
        }
    }
}