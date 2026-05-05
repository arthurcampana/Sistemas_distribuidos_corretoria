package org.atividadepratica.corretora.gateway;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class BrokerHandler implements Runnable {
    private final Socket socket;
    private MarketMonitor marketService;

    public BrokerHandler(Socket socket) {
        this.socket = socket;
        try {
            // Localiza o Módulo 2 via RMI
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            this.marketService = (MarketMonitor) registry.lookup("MarketService");
        } catch (Exception e) {
            System.err.println("[Gateway] Erro ao conectar com o Core RMI: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String rawData;
            while ((rawData = in.readLine()) != null) {
                parseAndSend(rawData);
            }
        } catch (Exception e) {
            System.err.println("Corretora desconectada.");
        }
    }

    private void parseAndSend(String data) {
        try {
            String[] p = data.split(";");
            if (p.length == 4 && marketService != null) {
                Order order = new Order(p[0], p[1], Integer.parseInt(p[2]), Double.parseDouble(p[3]));

                // Envia para o Core processar no Livro de Ofertas
                marketService.sendOrder(order);
                System.out.println("[Gateway] Ordem despachada para o Core.");
            }
        } catch (Exception e) {
            System.err.println("Erro ao processar/enviar ordem: " + e.getMessage());
        }
    }
}