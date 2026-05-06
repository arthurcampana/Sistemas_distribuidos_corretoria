package org.atividadepratica.corretora.gateway;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.atividadepratica.corretora.custody.BalanceRequest;
import org.atividadepratica.corretora.custody.BalanceResponse;
import org.atividadepratica.corretora.custody.CustodyServiceGrpc;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CustodyServer {

    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(9090)
                .addService(new CustodyServiceImpl())
                .build();

        System.out.println("CUSTÓDIA gRPC ONLINE (9090)");
        server.start();
        server.awaitTermination();
    }

    static class CustodyServiceImpl extends CustodyServiceGrpc.CustodyServiceImplBase {

        private final Map<String, Double> saldos = new ConcurrentHashMap<>();

        public CustodyServiceImpl() {
            saldos.put("CORR_1", 10000.0);
            saldos.put("CORR_2", 10000.0);
            saldos.put("CORR_3", 10000.0);
            saldos.put("CORR_4", 10000.0);
            saldos.put("CORR_5", 10000.0);
        }

        // =============================
        // CONSULTA DE SALDO
        // =============================
        @Override
        public void getBalance(BalanceRequest request,
                               StreamObserver<BalanceResponse> responseObserver) {

            String account = request.getAccountId();
            double saldo = saldos.getOrDefault(account, 0.0);

            BalanceResponse response = BalanceResponse.newBuilder()
                    .setIsValid(true)
                    .setCurrentBalance(saldo)
                    .setMessage("Saldo atual")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }

        // =============================
        // VALIDAÇÃO (SEM ALTERAR SALDO)
        // =============================
        @Override
        public void validateBalance(BalanceRequest req,
                                    StreamObserver<BalanceResponse> resp) {

            String user = req.getAccountId();
            double precisa = req.getAmountRequired();
            double saldo = saldos.getOrDefault(user, 0.0);

            boolean ok = saldo >= precisa;

            BalanceResponse r = BalanceResponse.newBuilder()
                    .setIsValid(ok)
                    .setCurrentBalance(saldo)
                    .setMessage(ok ? "OK" : "SALDO_INSUFICIENTE")
                    .build();

            resp.onNext(r);
            resp.onCompleted();
        }

        // =============================
        // APLICA TRADE (ÚNICO LUGAR QUE ALTERA SALDO)
        // =============================
        public void applyTrade(String buyer, String seller, double total) {

            saldos.put(buyer, saldos.getOrDefault(buyer, 0.0) - total);
            saldos.put(seller, saldos.getOrDefault(seller, 0.0) + total);

            System.out.println("[CUSTODY] " + buyer + " pagou " + total + " para " + seller);

            printAllBalances();
        }

        // =============================
        // STREAM
        // =============================
        @Override
        public void streamBalanceUpdates(BalanceRequest req,
                                         StreamObserver<BalanceResponse> resp) {

            new Thread(() -> {
                try {
                    String user = req.getAccountId();

                    while (true) {
                        double saldo = saldos.getOrDefault(user, 0.0);

                        BalanceResponse r = BalanceResponse.newBuilder()
                                .setIsValid(true)
                                .setCurrentBalance(saldo)
                                .setMessage("UPDATE saldo=" + saldo)
                                .build();

                        resp.onNext(r);
                        Thread.sleep(2000);
                    }

                } catch (Exception e) {
                    resp.onError(e);
                }
            }).start();
        }

        // =============================
        // DEBUG
        // =============================
        private void printAllBalances() {
            System.out.println("==== SALDOS ====");
            saldos.forEach((k, v) -> System.out.println(k + " → " + v));
            System.out.println("================\n");
        }
    }
}