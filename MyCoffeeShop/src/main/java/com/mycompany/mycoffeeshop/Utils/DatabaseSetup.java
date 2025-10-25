package com.mycompany.mycoffeeshop.Utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("Bat dau thiet lap CSDL cho phan quyen...");

            // --- XOA BANG USERS CU DE TAO LAI --- 
            stmt.execute("DROP TABLE IF EXISTS `users`;");
            System.out.println("-> Da xoa bang 'users' cu (neu co).");

            // --- TAO LAI BANG USERS VOI COT 'ROLE' ---
            String createUsersSQL = "CREATE TABLE `users` (" +
                                    "  `id` INT AUTO_INCREMENT PRIMARY KEY," +
                                    "  `username` VARCHAR(45) NOT NULL UNIQUE," +
                                    "  `password` VARCHAR(45) NOT NULL," +
                                    "  `role` VARCHAR(20) NOT NULL DEFAULT 'user'" +
                                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.execute(createUsersSQL);
            System.out.println("-> Bang 'users' moi da duoc tao voi cot 'role'.");

            // --- THEM TAI KHOAN ADMIN VA USER ---
            stmt.executeUpdate("INSERT INTO `users` (`username`, `password`, `role`) VALUES ('admin', 'admin128', 'admin');");
            stmt.executeUpdate("INSERT INTO `users` (`username`, `password`, `role`) VALUES ('nhanvien', '123456', 'user');");
            System.out.println("-> Da them tai khoan 'admin' va 'nhanvien'.");
            
            System.out.println("\n✅ Thiet lap phan quyen thanh cong!");
System.out.println("\nBat dau thiet lap CSDL cho Quan ly Kho...");

            // --- XOA BANG CU DE TAO LAI (NEU CAN) ---
            stmt.execute("DROP TABLE IF EXISTS `product_ingredients`;");
            stmt.execute("DROP TABLE IF EXISTS `ingredients`;");
            System.out.println("-> Da xoa bang 'ingredients' va 'product_ingredients' cu (neu co).");

            // --- TAO BANG `ingredients` (KHO NGUYEN LIEU) ---
            String createIngredientsSQL = "CREATE TABLE `ingredients` (" +
                                          "  `id` INT AUTO_INCREMENT PRIMARY KEY," +
                                          "  `name` VARCHAR(100) NOT NULL UNIQUE," +
                                          "  `cost` DECIMAL(10, 2) NOT NULL," +
                                          "  `stock` INT NOT NULL," +
                                          "  `unit` VARCHAR(20) NOT NULL" + // Vi du: 'g', 'ml', 'cai'
                                          ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.execute(createIngredientsSQL);
            System.out.println("-> Bang 'ingredients' da duoc tao.");

            // --- TAO BANG `product_ingredients` (CONG THUC SAN PHAM) ---
            String createProductIngredientsSQL = "CREATE TABLE `product_ingredients` (" +
                                                 "  `product_id` INT NOT NULL," +
                                                 "  `ingredient_id` INT NOT NULL," +
                                                 "  `quantity_needed` INT NOT NULL," +
                                                 "  PRIMARY KEY (`product_id`, `ingredient_id`)," +
                                                 "  FOREIGN KEY (`product_id`) REFERENCES `products`(`id`) ON DELETE CASCADE," +
                                                 "  FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients`(`id`) ON DELETE CASCADE" +
                                                 ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.execute(createProductIngredientsSQL);
            System.out.println("-> Bang 'product_ingredients' da duoc tao.");

            // --- THEM DU LIEU MAU ---
            stmt.executeUpdate("INSERT INTO `ingredients` (name, cost, stock, unit) VALUES ('Hạt Cà Phê', 150.00, 1000, 'g');");
            stmt.executeUpdate("INSERT INTO `ingredients` (name, cost, stock, unit) VALUES ('Sữa Tươi', 5.00, 2000, 'ml');");
            stmt.executeUpdate("INSERT INTO `ingredients` (name, cost, stock, unit) VALUES ('Đường', 2.00, 5000, 'g');");
            stmt.executeUpdate("INSERT INTO `product_ingredients` (product_id, ingredient_id, quantity_needed) VALUES (1, 1, 25);"); // Espresso: 25g cafe
            stmt.executeUpdate("INSERT INTO `product_ingredients` (product_id, ingredient_id, quantity_needed) VALUES (2, 1, 25);"); // Latte: 25g cafe
            stmt.executeUpdate("INSERT INTO `product_ingredients` (product_id, ingredient_id, quantity_needed) VALUES (2, 2, 150);"); // Latte: 150ml sữa
            System.out.println("-> Da them du lieu mau cho kho.");

            System.out.println("\n✅ Thiet lap Quan ly Kho thanh cong!");
           System.out.println("\nBat dau thiet lap CSDL cho Quan ly Don hang...");
            
            stmt.execute("DROP TABLE IF EXISTS `order_details`;");
            stmt.execute("DROP TABLE IF EXISTS `orders`;");
            System.out.println("-> Da xoa bang 'orders' va 'order_details' cu (neu co).");

            // --- TAO BANG `orders` (LƯU THÔNG TIN CHÍNH CỦA ĐƠN) ---
            String createOrdersSQL = "CREATE TABLE `orders` (" +
                                     "  `id` INT AUTO_INCREMENT PRIMARY KEY," +
                                     "  `display_id` VARCHAR(10) NOT NULL UNIQUE," + // ID 6 chữ số để hiển thị
                                     "  `order_date` DATETIME NOT NULL," +
                                     "  `total_price` DECIMAL(10, 2) NOT NULL," +
                                     "  `status` VARCHAR(20) NOT NULL DEFAULT 'OPEN'," + // OPEN, PAID, CANCELLED
                                     "  `table_id` INT NULL," + // Liên kết với bàn (null nếu order thường)
                                     "  `paid_at` DATETIME NULL," + // Thời gian thanh toán
                                     "  `discount_type` VARCHAR(10) NULL," + // AMOUNT hoặc PERCENT
                                     "  `discount_value` DECIMAL(10, 2) NULL DEFAULT 0," + // Giá trị chiết khấu
                                     "  `vat_percent` DECIMAL(5, 2) NULL DEFAULT 0," + // % VAT
                                     "  `cash_given` DECIMAL(10, 2) NULL," + // Tiền khách đưa
                                     "  `change_amount` DECIMAL(10, 2) NULL," + // Tiền thừa
                                     "  FOREIGN KEY (`table_id`) REFERENCES `tables`(`id`) ON DELETE SET NULL" +
                                     ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.execute(createOrdersSQL);
            System.out.println("-> Bang 'orders' da duoc tao.");

            // --- TAO BANG `order_details` (LƯU CÁC MÓN TRONG ĐƠN) ---
            String createOrderDetailsSQL = "CREATE TABLE `order_details` (" +
                                           "  `id` INT AUTO_INCREMENT PRIMARY KEY," +
                                           "  `order_id` INT NOT NULL," +
                                           "  `product_id` INT NOT NULL," +
                                           "  `quantity` INT NOT NULL," +
                                           "  `price_per_unit` DECIMAL(10, 2) NOT NULL," +
                                           "  FOREIGN KEY (`order_id`) REFERENCES `orders`(`id`) ON DELETE CASCADE," +
                                           "  FOREIGN KEY (`product_id`) REFERENCES `products`(`id`)" +
                                           ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.execute(createOrderDetailsSQL);
            System.out.println("-> Bang 'order_details' da duoc tao.");

            System.out.println("\n✅ Thiet lap Quan ly Don hang thanh cong!");
            
            // --- THIET LAP QUAN LY BAN (UD2) ---
            System.out.println("\nBat dau thiet lap CSDL cho Quan ly Ban...");
            
            stmt.execute("DROP TABLE IF EXISTS `tables`;");
            System.out.println("-> Da xoa bang 'tables' cu (neu co).");
            
            // --- TAO BANG `tables` (QUAN LY BAN) ---
            String createTablesSQL = "CREATE TABLE `tables` (" +
                                     "  `id` INT AUTO_INCREMENT PRIMARY KEY," +
                                     "  `table_number` VARCHAR(50) NOT NULL UNIQUE," +
                                     "  `capacity` INT NOT NULL," +
                                     "  `status` VARCHAR(20) NOT NULL DEFAULT 'Trống'" +
                                     ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            stmt.execute(createTablesSQL);
            System.out.println("-> Bang 'tables' da duoc tao.");
            
            // --- THEM DU LIEU MAU ---
            stmt.executeUpdate("INSERT INTO `tables` (table_number, capacity, status) VALUES ('Bàn 01', 4, 'Trống');");
            stmt.executeUpdate("INSERT INTO `tables` (table_number, capacity, status) VALUES ('Bàn 02', 2, 'Trống');");
            stmt.executeUpdate("INSERT INTO `tables` (table_number, capacity, status) VALUES ('Bàn 03', 6, 'Đang dùng');");
            stmt.executeUpdate("INSERT INTO `tables` (table_number, capacity, status) VALUES ('Bàn 04', 4, 'Trống');");
            stmt.executeUpdate("INSERT INTO `tables` (table_number, capacity, status) VALUES ('Bàn 05', 8, 'Đã đặt');");
            System.out.println("-> Da them du lieu mau cho bang.");
            
            System.out.println("\n✅ Thiet lap Quan ly Ban thanh cong!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}