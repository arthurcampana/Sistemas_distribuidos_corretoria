package org.atividadepratica.corretora.gateway;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Locale;
import java.util.Random;

public class SimuladorCorretora {
    public static void main(String[] args) throws Exception {
        // Conecta ao Módulo 1 (Gateway) via porta TCP
        Socket socket = new Socket("localhost", 5000);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        Random r = new Random();
        String[] ativos = {"BTC", "ETH", "VALE3", "PETR4"};

        // Dispara 20 ordens seguidas para simular fluxo massivo
        for (int i = 0; i < 20; i++) {
            String corretora = "CORR_" + (r.nextInt(5) + 1); // Escolhe de CORR_1 a CORR_5
            String ativo = ativos[r.nextInt(ativos.length)]; // Sorteia o ativo
            String tipo = r.nextBoolean() ? "BUY" : "SELL";  // Sorteia Compra ou Venda
            int qtd = r.nextInt(10) + 1;
            double preco = 10 + r.nextDouble() * 20;

            // Formata a string com separador decimal em ponto (.) para compatibilidade
            String msg = String.format(Locale.US, "%s;%s;%s;%d;%.2f", corretora, ativo, tipo, qtd, preco);

            out.println(msg); // Envia pelo Socket
            Thread.sleep(300); // Pausa de 300ms entre as ordens
        }
    }
}