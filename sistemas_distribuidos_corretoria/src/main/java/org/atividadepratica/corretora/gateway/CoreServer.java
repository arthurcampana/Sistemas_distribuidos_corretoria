package org.atividadepratica.corretora.gateway;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class CoreServer extends UnicastRemoteObject implements MarketMonitor {

    private final OrderBook book = new OrderBook();
    private final CustodyClient custody = new CustodyClient();

    protected CoreServer() throws Exception { super(); }

    @Override
    public void sendOrder(Order order) {

        System.out.println("[CORE] Recebida ordem: " + order);

        // (opcional) iniciar stream uma vez
        // custody.iniciarStream(order);

        if (!custody.validar(order)) {
            System.out.println("[CORE] Ordem rejeitada: Saldo insuficiente.");
            return;
        }

        book.processNewOrder(order);
    }

    @Override
    public String getMarketSummary() {
        return book.getStatus();
    }

    @Override
    public double getLastPrice(String asset) throws RemoteException {
        return 0;
    }

    public static void main(String[] args) throws Exception {
        CoreServer server = new CoreServer();
        Registry registry = LocateRegistry.createRegistry(1099);
        registry.rebind("MarketService", server);
        System.out.println("CORE ONLINE (RMI 1099)");
    }
}