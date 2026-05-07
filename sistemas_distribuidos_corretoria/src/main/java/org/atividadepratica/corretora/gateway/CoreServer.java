package org.atividadepratica.corretora.gateway;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import org.atividadepratica.corretora.custody.BalanceResponse;

public class CoreServer extends UnicastRemoteObject implements MarketMonitor {
    private final CustodyClient custody = new CustodyClient();
    private final OrderBook book = new OrderBook(custody);

    // Variável para controlar se o sistema deve processar ordens ou parar
    private boolean sistemaOperacional = true;

    protected CoreServer() throws Exception { super(); }

    @Override
    public synchronized void sendOrder(Order order) throws RemoteException {
        if (!sistemaOperacional) return;

        try {
            // CORREÇÃO AQUI: Se for Venda, aceita direto (já que não temos controle de carteira de ativos)
            if (order.getType().equalsIgnoreCase("SELL")) {
                System.out.printf("[CORE] Ordem de VENDA recebida de %s .\n", order.getCorretora());
                book.processNewOrder(order);
                return;
            }

            // Se for Compra, continua fazendo a validação financeira normalmente
            BalanceResponse res = custody.validarComDetalhes(order);

            if (res.getIsValid()) {
                System.out.printf("[CORE] Saldo VALIDADO para %s. Saldo: R$ %.2f\n", order.getCorretora(), res.getCurrentBalance());
                book.processNewOrder(order);
            } else {
                System.out.printf("[CORE] Ordem REJEITADA: Saldo insuficiente para %s\n", order.getCorretora());
            }
        } catch (Exception e) {
            this.sistemaOperacional = false;
            System.err.println("[CRÍTICO] Conexão com Custódia perdida.");
        }
    }

    @Override public String getMarketSummary() { return book.getStatus(); }
    @Override public double getLastPrice(String asset) { return book.getLastPrice(); }

    public static void main(String[] args) {
        try {
            CoreServer server = new CoreServer();
            // Cria e registra o servidor RMI na porta 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("MarketService", server);
            System.out.println("CORE ONLINE (RMI 1099)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}