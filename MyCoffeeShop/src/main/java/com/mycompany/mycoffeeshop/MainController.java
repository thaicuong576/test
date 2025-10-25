package com.mycompany.mycoffeeshop;
import com.mycompany.mycoffeeshop.Utils.DatabaseConnection;
import com.mycompany.mycoffeeshop.App; 
import com.mycompany.mycoffeeshop.Utils.UserSession; 

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;

public class MainController { 

    @FXML private AnchorPane contentArea;
    @FXML private ToggleButton dashBoardBtn;
    @FXML private ToggleButton productsBtn;
    @FXML private ToggleButton ordersBtn;
    @FXML private ToggleButton tablesBtn;
    @FXML private ToggleButton ud4Btn;
    @FXML private ToggleButton statsBtn;
    @FXML private ToggleButton usersBtn; 
    
    private ToggleGroup toggleGroup;

    @FXML
    private void initialize() {
        toggleGroup = new ToggleGroup();
        dashBoardBtn.setToggleGroup(toggleGroup);
        productsBtn.setToggleGroup(toggleGroup);
        ordersBtn.setToggleGroup(toggleGroup);
        tablesBtn.setToggleGroup(toggleGroup);
        ud4Btn.setToggleGroup(toggleGroup);
        statsBtn.setToggleGroup(toggleGroup);
        usersBtn.setToggleGroup(toggleGroup); 
  
        switchToDashboard();
        
        applyRoles();
    }

    // PHƯƠNG THỨC ĐỂ PHÂN QUYỀN
    private void applyRoles() {
      
        boolean isAdmin = "admin".equals(UserSession.getInstance().getRole());
        
      
        statsBtn.setVisible(isAdmin);
        statsBtn.setManaged(isAdmin);
        
        usersBtn.setVisible(isAdmin);
        usersBtn.setManaged(isAdmin);
    }

    @FXML private void switchToDashboard() {
        loadTab("dashboard_tab");
        dashBoardBtn.setSelected(true);
    }

    @FXML private void switchToProducts() {
        loadTab("products_tab");
        productsBtn.setSelected(true);
    }

    @FXML private void switchToOrders() {
        loadTab("orders_tab");
        ordersBtn.setSelected(true);
    }
    
    // PHƯƠNG THỨC MỚI CHO TAB QUẢN LÝ BÀN (UD2)
    @FXML private void switchToTables() {
        loadTab("tables_tab"); 
        tablesBtn.setSelected(true);
    }
    
    // PHƯƠNG THỨC MỚI CHO TAB UD4 - POS & THANH TOÁN
    @FXML private void switchToUD4() {
        loadTab("ud4_tab"); 
        ud4Btn.setSelected(true);
    }

    @FXML private void switchToStats() {
        loadTab("stats_tab");
        statsBtn.setSelected(true);
    }
    
    // PHƯƠNG THỨC MỚI CHO TAB TÀI KHOẢN
    @FXML private void switchToUsers() {
        loadTab("users_tab"); 
        usersBtn.setSelected(true);
    }

    @FXML
    private void logout() throws IOException {
        UserSession.cleanUserSession(); 
        App.setRoot("Login_Win");
    }

    private void loadTab(String fxmlFile) {
        try {
           
            String fxmlPath = "/com/mycompany/mycoffeeshop/fxml/" + fxmlFile + ".fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent tabContent = loader.load();
            contentArea.getChildren().setAll(tabContent);
            AnchorPane.setTopAnchor(tabContent, 0.0);
            AnchorPane.setBottomAnchor(tabContent, 0.0);
            AnchorPane.setLeftAnchor(tabContent, 0.0);
            AnchorPane.setRightAnchor(tabContent, 0.0);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }}