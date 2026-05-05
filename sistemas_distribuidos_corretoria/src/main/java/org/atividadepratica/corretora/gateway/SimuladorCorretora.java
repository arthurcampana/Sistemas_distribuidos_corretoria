package org.atividadepratica.corretora.gateway;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class SimuladorCorretora {
    public static void main(String[] args) {
        String host = "localhost";
        int porta = 5000;

        try (Socket socket = new Socket(host, porta);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Corretora conectada ao Gateway na porta " + porta);

            String[] ativos = {"BTC", "ETH", "VALE3", "PETR4"};
            Random random = new Random();

            // Simula o envio de 20 ordens aleatórias
            for (int i = 0; i < 20; i++) {
                String ativo = ativos[random.nextInt(ativos.length)];
                String tipo = random.nextBoolean() ? "BUY" : "SELL";
                int quantidade = random.nextInt(10) + 1;
                double preco = 50.0 + (random.nextDouble() * 100.0);

                // Formato esperado pelo seu Gateway: Ativo;Tipo;Quantidade;Preço
                String mensagem = String.format("%s;%s;%d;%.2f", ativo, tipo, quantidade, preco);

                out.println(mensagem.replace(",", ".")); // Garante ponto decimal
                System.out.println("Enviado para Gateway: " + mensagem);

                // Pausa curta para simular fluxo contínuo
                Thread.sleep(800);
            }

        } catch (Exception e) {
            System.err.println("Erro ao simular envio de ordens: " + e.getMessage());
        }
    }
}