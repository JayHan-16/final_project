package model;

import java.io.Serializable;

public class SoftDrink implements Serializable {

    private String barcode; 
    private String name;
    private String currentPrice;
    private String originalPrice;
    private String status; 
    private static final long serialVersionUID = 2L;
     
    
    public SoftDrink() {
        this.status = "on stock"; 
        this.currentPrice = "";
        
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(String currentPrice) {
        this.currentPrice = currentPrice;
    }

    public String getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(String originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "SoftDrink{" + "barcode=" + barcode + ", name=" + name + ", currentPrice=" + currentPrice + ", originalPrice=" + originalPrice + ", status=" + status + '}';
    }

  
}