package com.mycompany.mycoffeeshop.Controllers;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import com.mycompany.mycoffeeshop.Utils.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class User_dialogController {

    @FXML private Label titleLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label errorLabel;
    @FXML private Button saveButton;

    private Stage dialogStage;
    private User user;
    private boolean isNewUser = true;

    @FXML
    private void initialize() {
        roleComboBox.setItems(FXCollections.observableArrayList("admin", "user"));
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setUser(User user) {
        this.user = user;
        isNewUser = (user == null);

        if (!isNewUser) {
            titleLabel.setText("Cap nhat Tai khoan");
            usernameField.setText(user.getUsername());
            usernameField.setDisable(true); 
            passwordField.setPromptText("De trong neu khong doi");
            roleComboBox.setValue(user.getRole());
        } else {
            titleLabel.setText("Them Tai khoan moi");
            roleComboBox.setValue("user");
        }
    }

@FXML
    private void handleSave() {
        if (isInputValid()) {
            
            if (!isNewUser && user.getRole().equals("admin") && !roleComboBox.getValue().equals("admin")) {
                if (DatabaseConnection.countAdmins() <= 1) {
                    errorLabel.setText("Lỗi: Không thể thay đổi vai trò của admin cuối cùng!");
                    return; 
                }
            }
            
            try (Connection conn = DatabaseConnection.getConnection()) {
                if (isNewUser) {
                    String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, usernameField.getText());
                    stmt.setString(2, passwordField.getText());
                    stmt.setString(3, roleComboBox.getValue());
                    stmt.executeUpdate();
                } else {
                  
                    String sql = "UPDATE users SET role = ? WHERE id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, roleComboBox.getValue());
                    stmt.setInt(2, user.getId());
                    stmt.executeUpdate();
                    
                    
                    if (!passwordField.getText().isEmpty()) {
                        sql = "UPDATE users SET password = ? WHERE id = ?";
                        stmt = conn.prepareStatement(sql);
                        stmt.setString(1, passwordField.getText());
                        stmt.setInt(2, user.getId());
                        stmt.executeUpdate();
                    }
                }
                dialogStage.close();
            } catch (SQLException e) {
                errorLabel.setText("Loi CSDL: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";
        if (usernameField.getText() == null || usernameField.getText().isEmpty()) {
            errorMessage += "Ten dang nhap khong duoc de trong!\n";
        }
        if (isNewUser && (passwordField.getText() == null || passwordField.getText().isEmpty())) {
            errorMessage += "Mat khau khong duoc de trong!\n";
        }
        if (roleComboBox.getValue() == null) {
            errorMessage += "Vui long chon vai tro!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            errorLabel.setText(errorMessage);
            return false;
        }
    }
}