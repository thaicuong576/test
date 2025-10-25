package com.mycompany.mycoffeeshop.Utils;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class OrderItem {
    private final SimpleIntegerProperty productId;
    private final SimpleStringProperty productName;
    private final SimpleDoubleProperty price;
    private final SimpleIntegerProperty quantity;
    private final SimpleStringProperty note;
    private final SimpleDoubleProperty lineTotal;

    public OrderItem(int productId, String productName, double price, int quantity, String note) {
        this.productId = new SimpleIntegerProperty(productId);
        this.productName = new SimpleStringProperty(productName);
        this.price = new SimpleDoubleProperty(price);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.note = new SimpleStringProperty(note != null ? note : "");
        this.lineTotal = new SimpleDoubleProperty(price * quantity);
        
        // Cập nhật lineTotal khi quantity thay đổi
        this.quantity.addListener((obs, oldVal, newVal) -> 
            this.lineTotal.set(this.price.get() * newVal.intValue())
        );
    }

    // Property methods
    public SimpleIntegerProperty productIdProperty() { return productId; }
    public SimpleStringProperty productNameProperty() { return productName; }
    public SimpleDoubleProperty priceProperty() { return price; }
    public SimpleIntegerProperty quantityProperty() { return quantity; }
    public SimpleStringProperty noteProperty() { return note; }
    public SimpleDoubleProperty lineTotalProperty() { return lineTotal; }

    // Getters
    public int getProductId() { return productId.get(); }
    public String getProductName() { return productName.get(); }
    public double getPrice() { return price.get(); }
    public int getQuantity() { return quantity.get(); }
    public String getNote() { return note.get(); }
    public double getLineTotal() { return lineTotal.get(); }

    // Setters
    public void setQuantity(int value) { this.quantity.set(value); }
    public void setNote(String value) { this.note.set(value != null ? value : ""); }
}
