package org.atividadepratica.corretora.gateway;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class CoreServer extends UnicastRemoteObject implements MarketMonitor {
    private final OrderBook book;
    private CustodyServiceGrpc.CustodyServiceBlockingStub custodyStub;
    private boolean sistemaSuspenso = false; // Controle de resiliência

    protected CoreServer() throws RemoteException {
        super();
        this.book = new OrderBook();
        conectarCustodia();
    }

    private void conectarCustodia() {
        try {
            // Conecta ao Módulo 3 via gRPC na porta 9090
            ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                    .usePlaintext()
                    .build();
            this.custodyStub = CustodyServiceGrpc.newBlockingStub(channel);
            this.sistemaSuspenso = false;
        } catch (Exception e) {
            this.sistemaSuspenso = true;
            System.err.println("ERRO: Custódia não encontrada. Sistema suspenso.");
        }
    }

    @Override
    public void sendOrder(Order order) throws RemoteException {
        // Se a custódia caiu, não processa nada (Requisito de resiliência)
        if (sistemaSuspenso) {
            System.err.println("Negociações suspensas: Falha no Módulo de Custódia.");
            return;
        }

        try {
            System.out.println("[CORE] Recebida ordem: " + order);

            // Validação de saldo via gRPC antes de entrar no livro
            BalanceRequest request = BalanceRequest.newBuilder()
                    .setAccountId("USER_FIXO")
                    .setAmountRequired(order.getPrice() * order.getQuantity())
                    .setAsset(order.getAsset())
                    .build();

            BalanceResponse response = custodyStub.validateBalance(request);

            if (response.getIsValid()) {
                // Se validado, entra no motor thread-safe
                book.processNewOrder(order);
            } else {
                System.out.println("[CORE] Ordem rejeitada: Saldo insuficiente.");
            }
        } catch (Exception e) {
            // Se o gRPC falhar durante a chamada, o sistema para
            this.sistemaSuspenso = true;
            System.err.println("[CRÍTICO] Conexão gRPC perdida. Suspendendo operações.");
        }
    }

    @Override public String getMarketSummary() throws RemoteException { return book.getStatus(); }
    @Override public double getLastPrice(String asset) throws RemoteException { return book.getLastPrice(); }

    public static void main(String[] args) {
        try {
            CoreServer server = new CoreServer();
            // Inicia o registro RMI na porta padrão 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("MarketService", server);
            System.out.println("=== Módulo 2: Core Online (RMI) ===");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}