package org.atividadepratica.corretora.gateway;

import java.io.Serializable;

public class Order implements Serializable {

    private String corretora;
    private String asset;
    private String type;
    private int quantity;
    private double price;
    private long timestamp;

    public Order(String corretora, String asset, String type, int quantity, double price) {
        this.corretora = corretora;
        this.asset = asset;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = System.nanoTime(); // garante ordem temporal
    }

    public String getCorretora() { return corretora; }
    public String getAsset() { return asset; }
    public String getType() { return type; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public long getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setQuantity(int q) { this.quantity = q; }

    @Override
    public String toString() {
        return "Ordem{" +
                "corretora='" + corretora + '\'' +
                ", ativo='" + asset + '\'' +
                ", tipo='" + type + '\'' +
                ", qtd=" + quantity +
                ", preco=" + price +
                '}';
    }
}