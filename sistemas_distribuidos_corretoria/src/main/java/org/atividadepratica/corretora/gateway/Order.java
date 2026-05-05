package org.atividadepratica.corretora.gateway;

import java.io.Serializable;

public class Order implements Serializable {
    private String asset;
    private String type;
    private int quantity;
    private double price;

    public Order(String asset, String type, int quantity, double price) {
        this.asset = asset;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
    }

    @Override
    public String toString() {
        return "Ordem{" +
                "ativo='" + asset + '\'' +
                ", tipo='" + type + '\'' +
                ", qtd=" + quantity +
                ", preco=" + price +
                '}';
    }

    public String getAsset() {
        return asset;
    }

    public void setAsset(String asset) {
        this.asset = asset;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}