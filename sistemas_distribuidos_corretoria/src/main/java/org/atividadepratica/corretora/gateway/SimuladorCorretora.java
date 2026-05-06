package org.atividadepratica.corretora.gateway;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Locale;
import java.util.Random;

public class SimuladorCorretora {

    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        Random r = new Random();
        String[] ativos = {"BTC", "ETH", "VALE3", "PETR4"};

        for (int i = 0; i < 20; i++) {

            String corretora = "CORR_" + (r.nextInt(5) + 1);
            String ativo = ativos[r.nextInt(ativos.length)];
            String tipo = r.nextBoolean() ? "BUY" : "SELL";
            int qtd = r.nextInt(10) + 1;
            double preco = 10 + r.nextDouble() * 20;

            String msg = String.format(Locale.US,
                    "%s;%s;%s;%d;%.2f",
                    corretora, ativo, tipo, qtd, preco);

            out.println(msg);

            Thread.sleep(300);
        }
    }
}