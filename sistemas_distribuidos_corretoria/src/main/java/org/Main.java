package org;

import org.atividadepratica.corretora.gateway.CoreServer;
import org.atividadepratica.corretora.gateway.CustodyServer;
import org.atividadepratica.corretora.gateway.GatewayServer;

public class Main {

    public static void main(String[] args) throws Exception {

        // =========================
        // 1. SUBIR CUSTÓDIA (gRPC)
        // =========================
        new Thread(() -> {
            try {
                CustodyServer.main(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        Thread.sleep(2000); // tempo pra subir

        // =========================
        // 2. SUBIR CORE (RMI)
        // =========================
        new Thread(() -> {
            try {
                CoreServer.main(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        Thread.sleep(2000);




        Thread.sleep(2000);


        new Thread(() -> {
            try {
                while (true) {
                    System.out.println("\n[MONITOR] Consultando saldos...");
                    GatewayServer.main(null);
                    Thread.sleep(5000);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

    }
}