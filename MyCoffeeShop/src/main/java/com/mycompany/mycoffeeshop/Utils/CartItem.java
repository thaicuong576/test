package com.mycompany.mycoffeeshop.Utils;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class CartItem {
    private final SimpleIntegerProperty productId;
    private final SimpleStringProperty productName;
    private final SimpleDoubleProperty price;
    private final SimpleIntegerProperty quantity;
    private final SimpleDoubleProperty lineTotal; 

    public CartItem(int productId, String productName, double price, int quantity) {
        this.productId = new SimpleIntegerProperty(productId);
        this.productName = new SimpleStringProperty(productName);
        this.price = new SimpleDoubleProperty(price);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.lineTotal = new SimpleDoubleProperty(price * quantity);
        
       
        this.quantity.addListener((obs, oldVal, newVal) -> 
            this.lineTotal.set(this.price.get() * newVal.intValue())
        );
    }

 
    public SimpleIntegerProperty productIdProperty() { return productId; }
    public SimpleStringProperty productNameProperty() { return productName; }
    public SimpleDoubleProperty priceProperty() { return price; }
    public SimpleIntegerProperty quantityProperty() { return quantity; }
    public SimpleDoubleProperty lineTotalProperty() { return lineTotal; }


    public int getQuantity() { return quantity.get(); }
    public void setQuantity(int value) { this.quantity.set(value); }
    public String getProductName() { return productName.get(); }
    public double getPrice() { return price.get(); }
    public int getProductId() { return productId.get(); }
}