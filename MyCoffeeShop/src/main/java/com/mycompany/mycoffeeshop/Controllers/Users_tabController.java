package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.App;
import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import com.mycompany.mycoffeeshop.Utils.User;
import com.mycompany.mycoffeeshop.Utils.UserSession;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class Users_tabController implements Initializable {

    @FXML private Button addUserBtn; 
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idCol;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> roleCol;

    private final ObservableList<User> userList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        loadUsers();
        
        addUserBtn.setText("Edit User");
        addUserBtn.setOnAction(e -> showEditChoiceDialog());
    }    
    
    private void loadUsers() {
        userList.clear();
        String sql = "SELECT id, username, role FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while(rs.next()) {
                userList.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role")
                ));
            }
            usersTable.setItems(userList);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showEditChoiceDialog() {
      
        Dialog<String> passwordDialog = new Dialog<>();
        passwordDialog.setTitle("Xác thực Admin");
        passwordDialog.setHeaderText("Vui lòng nhập mật khẩu của bạn để tiếp tục.");
        passwordDialog.initOwner(addUserBtn.getScene().getWindow());

        ButtonType confirmButtonType = new ButtonType("Xác nhận", ButtonBar.ButtonData.OK_DONE);
        passwordDialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mật khẩu");

        grid.add(new Label("Mật khẩu:"), 0, 0);
        grid.add(passwordField, 1, 0);

        passwordDialog.getDialogPane().setContent(grid);

        passwordDialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                return passwordField.getText();
            }
            return null;
        });

        Optional<String> passwordResult = passwordDialog.showAndWait();

      
        passwordResult.ifPresent(password -> {
            if (checkAdminPassword(password)) {
               
                List<String> choices = new ArrayList<>();
                choices.add("Thêm tài khoản mới");
                choices.add("Sửa tài khoản");
                choices.add("Xóa tài khoản");

                ChoiceDialog<String> choiceDialog = new ChoiceDialog<>("Thêm tài khoản mới", choices);
                choiceDialog.setTitle("Tùy chọn");
                choiceDialog.setHeaderText("Bạn muốn thực hiện hành động nào?");
                choiceDialog.setContentText("Chọn một hành động:");

                Optional<String> choiceResult = choiceDialog.showAndWait();
                choiceResult.ifPresent(choice -> {
                    switch (choice) {
                        case "Thêm tài khoản mới":
                            handleAddNewUser();
                            break;
                        case "Sửa tài khoản":
                            handleUpdateUser();
                            break;
                        case "Xóa tài khoản":
                            handleDeleteUser();
                            break;
                    }
                });

            } else {
               
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Xác thực thất bại");
                alert.setHeaderText("Mật khẩu không chính xác.");
                alert.setContentText("Bạn không có quyền thực hiện hành động này.");
                alert.showAndWait();
            }
        });
    }
    
   
    private boolean checkAdminPassword(String password) {
        String adminUsername = UserSession.getInstance().getUserName();
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = 'admin'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, adminUsername);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            
            return rs.next();
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void handleAddNewUser() {
        showUserDialog(null);
    }

    private void handleUpdateUser() {
        TextInputDialog usernameDialog = new TextInputDialog();
        usernameDialog.setTitle("Sửa tài khoản");
        usernameDialog.setHeaderText("Nhập tên tài khoản bạn muốn sửa.");
        usernameDialog.setContentText("Tên tài khoản:");

        Optional<String> usernameResult = usernameDialog.showAndWait();
        if (usernameResult.isEmpty() || usernameResult.get().isBlank()) {
            return;
        }
        String username = usernameResult.get();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User userToEdit = new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
                showUserDialog(userToEdit);
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Lỗi");
                alert.setHeaderText("Không tìm thấy tài khoản '" + username + "'.");
                alert.showAndWait();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

private void handleDeleteUser() {
        TextInputDialog usernameDialog = new TextInputDialog();
        usernameDialog.setTitle("Xóa tài khoản");
        usernameDialog.setHeaderText("Nhập tên tài khoản bạn muốn xóa.");
        usernameDialog.setContentText("Tên tài khoản:");

        Optional<String> usernameResult = usernameDialog.showAndWait();
        if (usernameResult.isEmpty() || usernameResult.get().isBlank()) {
            return;
        }
        String username = usernameResult.get();
        
        if (username.equals(UserSession.getInstance().getUserName())) {
             Alert alert = new Alert(Alert.AlertType.ERROR);
             alert.setTitle("Lỗi");
             alert.setHeaderText("Bạn không thể xóa chính tài khoản đang đăng nhập.");
             alert.showAndWait();
             return;
        }

   
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT role FROM users WHERE username = ?")) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String role = rs.getString("role");
                if (role.equals("admin") && DatabaseConnection.countAdmins() <= 1) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Lỗi");
                    alert.setHeaderText("Không thể xóa tài khoản admin cuối cùng!");
                    alert.showAndWait();
                    return; 
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
      

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Xác nhận xóa");
        confirmation.setHeaderText("Bạn có chắc chắn muốn xóa tài khoản '" + username + "' không?");
        confirmation.setContentText("Hành động này không thể hoàn tác.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "DELETE FROM users WHERE username = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Thành công");
                    info.setHeaderText("Đã xóa tài khoản '" + username + "' thành công.");
                    info.showAndWait();
                    loadUsers();
                } else {
                     Alert alert = new Alert(Alert.AlertType.ERROR);
                     alert.setTitle("Lỗi");
                     alert.setHeaderText("Không tìm thấy tài khoản '" + username + "' để xóa.");
                     alert.showAndWait();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void showUserDialog(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/mycompany/mycoffeeshop/fxml/user_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Thông tin Tài khoản");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(usersTable.getScene().getWindow());
            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            User_dialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setUser(user);

            dialogStage.showAndWait();
            
            loadUsers();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}