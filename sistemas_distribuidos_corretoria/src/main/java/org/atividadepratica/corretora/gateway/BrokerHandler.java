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
            // Localiza o registro RMI na máquina local, porta padrão 1099
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            // Obtém a referência do objeto remoto do CoreServer
            this.marketService = (MarketMonitor) registry.lookup("MarketService");
        } catch (Exception e) {
            System.err.println("[Gateway] Erro ao conectar com o Core RMI");
        }
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String rawData;
            // Lê o fluxo de texto recebido via Socket TCP linha por linha
            while ((rawData = in.readLine()) != null) {
                String[] p = rawData.split(";");

                // Verifica se a string contém todos os 5 campos esperados
                if (p.length == 5 && marketService != null) {
                    Order order = new Order(p[0], p[1], p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4]));

                    System.out.printf("[Gateway] Ordem recebida -> Corretora: %s | Ativo: %s | Tipo: %s | Qtd: %d | Preço: R$%.2f\n",
                            order.getCorretora(), order.getAsset(), order.getType(), order.getQuantity(), order.getPrice());

                    // Invoca o método no Módulo 2 (Core) remotamente via RMI
                    marketService.sendOrder(order);
                }
            }
        } catch (Exception e) {
            System.err.println("Corretora desconectada.");
        }
    }
}