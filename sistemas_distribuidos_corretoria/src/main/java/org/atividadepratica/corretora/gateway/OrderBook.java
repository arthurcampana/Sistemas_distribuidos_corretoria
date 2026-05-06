package org.atividadepratica.corretora.gateway;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class OrderBook {

    private final Map<String, PriorityQueue<Order>> buyBooks = new HashMap<>();
    private final Map<String, PriorityQueue<Order>> sellBooks = new HashMap<>();

    private final ReentrantLock lock = new ReentrantLock();

    private long sequence = 0; // controle FIFO global
    private double lastPrice = 0;

    public void processNewOrder(Order order) {
        lock.lock();
        try {
            String asset = order.getAsset();

            // garante que toda ordem tenha prioridade temporal
            order.setTimestamp(sequence++);

            buyBooks.putIfAbsent(asset,
                    new PriorityQueue<>((a, b) -> {
                        int priceCmp = Double.compare(b.getPrice(), a.getPrice());
                        return priceCmp != 0 ? priceCmp : Long.compare(a.getTimestamp(), b.getTimestamp());
                    }));

            sellBooks.putIfAbsent(asset,
                    new PriorityQueue<>((a, b) -> {
                        int priceCmp = Double.compare(a.getPrice(), b.getPrice());
                        return priceCmp != 0 ? priceCmp : Long.compare(a.getTimestamp(), b.getTimestamp());
                    }));

            PriorityQueue<Order> buys = buyBooks.get(asset);
            PriorityQueue<Order> sells = sellBooks.get(asset);

            if (order.getType().equalsIgnoreCase("BUY")) {
                match(order, sells, buys);
            } else {
                match(order, buys, sells);
            }

        } finally {
            lock.unlock();
        }
    }

    private void match(Order newOrder,
                       PriorityQueue<Order> opposites,
                       PriorityQueue<Order> sameSide) {

        while (!opposites.isEmpty() && newOrder.getQuantity() > 0) {

            Order best = opposites.peek();

            // 🔴 REGRA CRÍTICA: evitar self-trade
            if (best.getCorretora().equals(newOrder.getCorretora())) {
                // estratégia simples: ignora essa ordem
                opposites.poll();
                continue;
            }

            boolean canMatch =
                    newOrder.getType().equals("BUY") ?
                            newOrder.getPrice() >= best.getPrice() :
                            newOrder.getPrice() <= best.getPrice();

            if (!canMatch) break;

            int tradedQty = Math.min(newOrder.getQuantity(), best.getQuantity());

            newOrder.setQuantity(newOrder.getQuantity() - tradedQty);
            best.setQuantity(best.getQuantity() - tradedQty);

            lastPrice = best.getPrice();

            String buyer = newOrder.getType().equals("BUY") ?
                    newOrder.getCorretora() : best.getCorretora();

            String seller = newOrder.getType().equals("SELL") ?
                    newOrder.getCorretora() : best.getCorretora();

            String aggressor = newOrder.getType();

            System.out.println(
                    "TRADE | ATIVO=" + newOrder.getAsset() +
                            " | QTD=" + tradedQty +
                            " | PRECO=" + lastPrice +
                            " | BUYER=" + buyer +
                            " | SELLER=" + seller +
                            " | AGRESSOR=" + aggressor
            );

            if (best.getQuantity() == 0) {
                opposites.poll();
            }
        }

        if (newOrder.getQuantity() > 0) {
            sameSide.add(newOrder);
        }
    }

    public String getStatus() {
        return "LastPrice=" + lastPrice +
                " | Books=" + buildBookSummary();
    }

    private String buildBookSummary() {
        StringBuilder sb = new StringBuilder();

        for (String asset : buyBooks.keySet()) {
            sb.append("\n[").append(asset).append("] ");

            sb.append("BUY=").append(buyBooks.get(asset).size());
            sb.append(" SELL=").append(sellBooks.get(asset).size());
        }

        return sb.toString();
    }

    public double getLastPrice() {
        return lastPrice;
    }
}