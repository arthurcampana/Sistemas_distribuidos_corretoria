package org.atividadepratica.corretora.gateway;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class OrderBook {
    // Mapas para armazenar filas de prioridade, separadas por código do ativo (ex: BTC, VALE3)
    private final Map<String, PriorityQueue<Order>> buyBooks = new HashMap<>();
    private final Map<String, PriorityQueue<Order>> sellBooks = new HashMap<>();

    // ReentrantLock garante que apenas uma thread manipule o livro por vez, evitando Race Conditions
    private final ReentrantLock lock = new ReentrantLock();
    private final CustodyClient custody;

    private long sequence = 0; // Usado para registrar quem chegou primeiro
    private double lastPrice = 0;

    // Recebe o CustodyClient para poder realizar a liquidação do saldo pós-trade
    public OrderBook(CustodyClient custody) {
        this.custody = custody;
    }

    public void processNewOrder(Order order) {
        lock.lock(); // Bloqueia o acesso de outras threads a esta seção do código
        try {
            String asset = order.getAsset();
            order.setTimestamp(sequence++); // Atribui número sequencial para desempate

            // Configura a fila de compras: ordena por MAIOR preço. Desempate por timestamp (menor chega primeiro)
            buyBooks.putIfAbsent(asset, new PriorityQueue<>((a, b) -> {
                int p = Double.compare(b.getPrice(), a.getPrice());
                return p != 0 ? p : Long.compare(a.getTimestamp(), b.getTimestamp());
            }));

            // Configura a fila de vendas: ordena por MENOR preço. Desempate por timestamp
            sellBooks.putIfAbsent(asset, new PriorityQueue<>((a, b) -> {
                int p = Double.compare(a.getPrice(), b.getPrice());
                return p != 0 ? p : Long.compare(a.getTimestamp(), b.getTimestamp());
            }));

            // Direciona a ordem para o processo de matching correspondente ao tipo
            if (order.getType().equalsIgnoreCase("BUY")) {
                match(order, sellBooks.get(asset), buyBooks.get(asset));
            } else {
                match(order, buyBooks.get(asset), sellBooks.get(asset));
            }
        } finally {
            lock.unlock(); // Libera a trava para a próxima thread, mesmo se ocorrer exceção
        }
    }

    // Compara a nova ordem com as ordens do lado oposto do livro
    private void match(Order newOrder, PriorityQueue<Order> opposites, PriorityQueue<Order> sameSide) {
        while (!opposites.isEmpty() && newOrder.getQuantity() > 0) {
            Order best = opposites.peek(); // Olha a melhor ordem disponível sem remover da fila

            // Regra: Uma corretora não pode cruzar ordens consigo mesma (evita manipulação de volume)
            if (best.getCorretora().equals(newOrder.getCorretora())) {
                opposites.poll(); // Remove a ordem problemática
                continue;
            }

            // Verifica se os preços são compatíveis
            boolean canMatch = newOrder.getType().equals("BUY") ?
                    newOrder.getPrice() >= best.getPrice() : newOrder.getPrice() <= best.getPrice();

            if (!canMatch) break; // Sai do loop se o preço não atende

            // Calcula a quantidade executada baseada no menor volume disponível entre as duas ordens
            int qty = Math.min(newOrder.getQuantity(), best.getQuantity());

            // Subtrai a quantidade executada do saldo da ordem
            newOrder.setQuantity(newOrder.getQuantity() - qty);
            best.setQuantity(best.getQuantity() - qty);
            lastPrice = best.getPrice();

            // Efetiva a transferência de valores no Módulo 3
            double totalTradedValue = qty * lastPrice;
            String buyer = newOrder.getType().equals("BUY") ? newOrder.getCorretora() : best.getCorretora();
            String seller = newOrder.getType().equals("SELL") ? newOrder.getCorretora() : best.getCorretora();

            System.out.printf("TRADE | ATIVO=%s | QTD=%d | PREÇO=%.2f | COMPRADOR=%s | VENDEDOR=%s\n",
                    newOrder.getAsset(), qty, lastPrice, buyer, seller);

            // Chama o gRPC para realizar o débito e crédito
            custody.efetivarTrade(buyer, seller, totalTradedValue);

            // Se a ordem do livro foi totalmente consumida, remove-a da fila
            if (best.getQuantity() == 0) opposites.poll();
        }

        // Se a nova ordem ainda tem quantidade (não foi totalmente executada), entra na fila de espera
        if (newOrder.getQuantity() > 0) sameSide.add(newOrder);
    }

    public String getStatus() { return "LastPrice=" + lastPrice; }
    public double getLastPrice() { return lastPrice; }
}