package org.atividadepratica.corretora.gateway;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class OrderBook {
    private final PriorityQueue<Order> buyOrders;
    private final PriorityQueue<Order> sellOrders;
    // REQUISITO: Garantir que o acesso ao livro seja thread-safe (Lock)
    private final ReentrantLock lock = new ReentrantLock();
    private double lastPrice = 0.0;

    public OrderBook() {
        // Ordena compras (maior preço primeiro) e vendas (menor preço primeiro)
        this.buyOrders = new PriorityQueue<>((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        this.sellOrders = new PriorityQueue<>(Comparator.comparingDouble(Order::getPrice));
    }

    public void processNewOrder(Order order) {
        lock.lock(); // Início da seção crítica: impede que duas threads alterem o livro juntas
        try {
            if (order.getType().equalsIgnoreCase("BUY")) matchOrder(order, sellOrders, buyOrders);
            else matchOrder(order, buyOrders, sellOrders);
        } finally {
            lock.unlock(); // Fim da seção crítica
        }
    }

    private void matchOrder(Order newOrder, PriorityQueue<Order> opposites, PriorityQueue<Order> side) {
        while (!opposites.isEmpty() && newOrder.getQuantity() > 0) {
            Order bestOpposite = opposites.peek();
            // Verifica se o preço é compatível (ex: preço de compra >= preço de venda)
            boolean canMatch = newOrder.getType().equals("BUY") ?
                    newOrder.getPrice() >= bestOpposite.getPrice() :
                    newOrder.getPrice() <= bestOpposite.getPrice();

            if (canMatch) {
                int qty = Math.min(newOrder.getQuantity(), bestOpposite.getQuantity());
                newOrder.setQuantity(newOrder.getQuantity() - qty);
                bestOpposite.setQuantity(bestOpposite.getQuantity() - qty);
                this.lastPrice = bestOpposite.getPrice();
                if (bestOpposite.getQuantity() == 0) opposites.poll();
            } else break;
        }
        if (newOrder.getQuantity() > 0) side.add(newOrder);
    }

    public String getStatus() { return "Preço: " + lastPrice + " | Compras: " + buyOrders.size() + " | Vendas: " + sellOrders.size(); }
    public double getLastPrice() { return lastPrice; }
}