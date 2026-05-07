package org.atividadepratica.corretora.gateway;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Locale;
import java.util.Random;

public class SimuladorCorretora {

    // Quantidade de corretoras simultâneas
    private static final int TOTAL_CORRETORAS = 5;

    // Quantidade de ordens por corretora
    private static final int ORDENS_POR_CORRETORA = 100;

    public static void main(String[] args) {

        // Cria uma thread para cada corretora
        for (int i = 1; i <= TOTAL_CORRETORAS; i++) {

            final int corretoraId = i;

            Thread t = new Thread(() -> executarCorretora(corretoraId));

            t.start();
        }
    }

    private static void executarCorretora(int idCorretora) {

        try (
                // Cada corretora cria seu próprio socket TCP
                Socket socket = new Socket("localhost", 5000);

                // Canal de envio de mensagens
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {

            Random r = new Random();

            String[] ativos = {"BTC", "ETH", "VALE3", "PETR4"};

            String nomeCorretora = "CORR_" + idCorretora;

            // Envia várias ordens
            for (int i = 0; i < ORDENS_POR_CORRETORA; i++) {

                String ativo = ativos[r.nextInt(ativos.length)];

                String tipo = r.nextBoolean() ? "BUY" : "SELL";

                int qtd = r.nextInt(10) + 1;

                double preco = 10 + r.nextDouble() * 20;

                String msg = String.format(
                        Locale.US,
                        "%s;%s;%s;%d;%.2f",
                        nomeCorretora,
                        ativo,
                        tipo,
                        qtd,
                        preco
                );

                // Envia ordem para o Gateway
                out.println(msg);

                System.out.printf(
                        "[%s] Ordem enviada -> %s%n",
                        nomeCorretora,
                        msg
                );

                // Delay aleatório para simular tráfego real
                Thread.sleep(r.nextInt(500) + 100);
            }

            System.out.printf("[%s] Finalizou envio de ordens.%n", nomeCorretora);

        } catch (Exception e) {

            System.err.printf(
                    "[CORR_%d] Erro de conexão.%n",
                    idCorretora
            );
        }
    }
}