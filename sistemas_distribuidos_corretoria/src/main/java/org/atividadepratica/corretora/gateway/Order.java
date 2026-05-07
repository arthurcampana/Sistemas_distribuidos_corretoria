package org.atividadepratica.corretora.gateway;

import java.io.Serializable;

public class Order implements Serializable {
    private String corretora;
    private String asset;
    private String type; // "BUY" ou "SELL"
    private int quantity;
    private double price;

    // Variável para armazenar a ordem de chegada, garantindo o processamento FIFO
    private long timestamp;

    public Order(String corretora, String asset, String type, int quantity, double price) {
        this.corretora = corretora;
        this.asset = asset;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters e Setters utilizados pelo sistema para acessar os dados da ordem
    public String getCorretora() { return corretora; }
    public String getAsset() { return asset; }
    public String getType() { return type; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public long getTimestamp() { return timestamp; }

    // Permite que o OrderBook atualize a ordem de chegada
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // Permite que o OrderBook subtraia a quantidade após um trade parcial
    public void setQuantity(int q) { this.quantity = q; }

    @Override
    public String toString() {
        return String.format("%s | %s %d %s a R$%.2f", corretora, type, quantity, asset, price);
    }
}