package org.atividadepratica.corretora.gateway;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GatewayServer {
    public static void main(String[] args) {
        // ExecutorService gerencia um pool de threads dinâmico.
        // Cumpre o requisito de multithreading para conexões simultâneas.
        ExecutorService executor = Executors.newCachedThreadPool();

        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("Módulo 1: Gateway TCP Online (Porta 5000)");

            while (true) {
                // Bloqueia até que uma corretora se conecte na porta 5000
                Socket client = server.accept();

                // Delega o processamento da conexão para uma nova thread (BrokerHandler)
                // permitindo que o servidor volte imediatamente a aceitar novas conexões.
                executor.execute(new BrokerHandler(client));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}