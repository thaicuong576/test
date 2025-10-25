module com.mycompany.mycoffeeshop {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.logging;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires java.sql;
    requires java.base;

    // Mở package gốc
    opens com.mycompany.mycoffeeshop to javafx.fxml;
    exports com.mycompany.mycoffeeshop;
    
    // === THÊM CÁC DÒNG NÀY ĐỂ SỬA LỖI ===
    // Mở package Controllers cho JavaFX FXML
    opens com.mycompany.mycoffeeshop.Controllers to javafx.fxml;
    exports com.mycompany.mycoffeeshop.Controllers;

    // Mở package Utils
    opens com.mycompany.mycoffeeshop.Utils to javafx.fxml;
    exports com.mycompany.mycoffeeshop.Utils;
}