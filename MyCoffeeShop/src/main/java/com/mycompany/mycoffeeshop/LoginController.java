package com.mycompany.mycoffeeshop;

import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import com.mycompany.mycoffeeshop.App; // Thêm import
import com.mycompany.mycoffeeshop.Utils.UserSession; 
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameInput;

    @FXML
    private PasswordField passwordInput;

    @FXML
    private Label errorText;

    /**
     * Initializes the controller class. This method is automatically called
     * after the FXML file has been loaded.
     */
    @FXML
    private void initialize() {
        errorText.setVisible(false);
    }   
    @FXML
    private void switchToSecondary() throws IOException {
        String username = usernameInput.getText();
        String password = passwordInput.getText();
        errorText.setVisible(false);

        if (validateLogin(username, password)) {
            System.out.println("Switching to Main_Win");
            App.setRoot("Main_Win");
        } else {
            errorText.setVisible(true);
        }
    }

    private boolean validateLogin(String username, String password) {
    String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, username);
        stmt.setString(2, password);

        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            // Lấy vai trò từ CSDL
            String role = rs.getString("role");
            // Bắt đầu phiên làm việc với thông tin người dùng
            UserSession.startSession(username, role);
            return true;
        }
        return false;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}