package org.atividadepratica.corretora.gateway;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.atividadepratica.corretora.custody.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CustodyServer {
    public static void main(String[] args) throws Exception {
        // Inicializa o servidor gRPC
        Server server = ServerBuilder.forPort(9090)
                .addService(new CustodyServiceImpl())
                .build();
        System.out.println("CUSTÓDIA gRPC ONLINE (9090)");
        server.start();
        server.awaitTermination();
    }

    static class CustodyServiceImpl extends CustodyServiceGrpc.CustodyServiceImplBase {
        // ConcurrentHashMap garante acesso seguro por múltiplas threads simultâneas
        private final Map<String, Double> saldos = new ConcurrentHashMap<>();

        public CustodyServiceImpl() {
            // Inicializa as corretoras do teste com saldo fixo
            for (int i = 1; i <= 5; i++) saldos.put("CORR_" + i, 15000.0);
            exibirSaldos("SALDO INICIAL");
        }

        // Valida se há saldo, mas não efetua débito da conta
        @Override
        public void validateBalance(BalanceRequest req, StreamObserver<BalanceResponse> resp) {
            double saldoAtual = saldos.getOrDefault(req.getAccountId(), 0.0);
            boolean ok = saldoAtual >= req.getAmountRequired();

            resp.onNext(BalanceResponse.newBuilder()
                    .setIsValid(ok)
                    .setCurrentBalance(saldoAtual)
                    .build());
            resp.onCompleted();
        }

        // Realiza o débito e crédito entre as contas após o cruzamento no Core
        @Override
        public void settleTrade(TradeRequest req, StreamObserver<TradeResponse> resp) {
            String buyer = req.getBuyerId();
            String seller = req.getSellerId();
            double value = req.getTotalValue();

            double saldoBuyer = saldos.getOrDefault(buyer, 0.0);
            double saldoSeller = saldos.getOrDefault(seller, 0.0);

            // Atualiza os saldos no mapa em memória
            saldos.put(buyer, saldoBuyer - value);
            saldos.put(seller, saldoSeller + value);

            resp.onNext(TradeResponse.newBuilder().setSuccess(true).build());
            resp.onCompleted();

            exibirSaldos("PÓS-TRADE: " + buyer + " transferiu R$" + String.format("%.2f", value) + " para " + seller);
        }

        // Exibe a tabela formatada no console do servidor de Custódia
        private void exibirSaldos(String label) {
            System.out.println("\n--- " + label + " ---");
            saldos.forEach((k, v) -> System.out.printf("%s: R$ %.2f\n", k, v));
            System.out.println("--------------------------------\n");
        }
    }
}