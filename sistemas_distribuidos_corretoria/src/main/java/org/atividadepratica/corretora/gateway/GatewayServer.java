package org.atividadepratica.corretora.gateway;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GatewayServer {
    public static void main(String[] args) {
        // REQUISITO: Multithreading para tratar conexões em paralelo
        // O CachedThreadPool cria threads conforme a demanda de novas corretoras
        ExecutorService executor = Executors.newCachedThreadPool();

        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("Módulo 1: Gateway TCP (Porta 5000) Online...");

            while (true) {
                // Aguarda nova conexão de corretora (Módulo de simulação)
                Socket client = server.accept();
                System.out.println("Conexão recebida de: " + client.getInetAddress());

                // REQUISITO: Recebimento assíncrono (cada corretora em uma thread)
                executor.execute(new BrokerHandler(client));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}