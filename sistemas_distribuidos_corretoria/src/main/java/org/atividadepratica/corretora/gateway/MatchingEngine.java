package org.atividadepratica.corretora.gateway;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/*
 * Responsável por separar os livros por ativo.
 */
public class MatchingEngine {

    private Map<String, OrderBook> books = new ConcurrentHashMap<>();

    public void processOrder(Order order) {

        // pega ou cria o livro daquele ativo
        OrderBook book = books.computeIfAbsent(
                order.getAsset(),
                k -> new OrderBook()
        );

        // delega processamento
        book.processNewOrder(order);
    }
}