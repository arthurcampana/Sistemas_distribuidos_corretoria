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

            // 🔴 agora são 5 campos
            if (p.length == 5 && marketService != null) {

                Order order = new Order(
                        p[0], // corretora
                        p[1], // ativo
                        p[2], // tipo
                        Integer.parseInt(p[3]),
                        Double.parseDouble(p[4])
                );

                marketService.sendOrder(order);

                System.out.println("[Gateway] Ordem enviada: " + order);
            }

        } catch (Exception e) {
            System.err.println("Erro ao processar: " + e.getMessage());
        }
    }
}