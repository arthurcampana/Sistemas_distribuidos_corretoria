package org.atividadepratica.corretora.gateway;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import java.util.Random;

public class CustodyServer {
    public static void main(String[] args) throws Exception {
        Server server = ServerBuilder.forPort(9090)
                .addService(new CustodyServiceImpl())
                .build();

        System.out.println("Módulo 3: Custódia gRPC Online (Porta 9090)...");
        server.start();
        server.awaitTermination();
    }

    static class CustodyServiceImpl extends CustodyServiceGrpc.CustodyServiceImplBase {

        /** Validação síncrona (Unary RPC) */
        @Override
        public void validateBalance(BalanceRequest req, StreamObserver<BalanceResponse> responseObserver) {
            // Cria um gerador de números aleatórios
            Random random = new Random();

            // Gera um saldo aleatório entre 0 e 150.000
            double saldoAleatorio = random.nextDouble() * 300.0;

            // A regra de negócio: verifica se o saldo gerado cobre o valor da ordem
            boolean valid = saldoAleatorio >= req.getAmountRequired();

            BalanceResponse res = BalanceResponse.newBuilder()
                    .setIsValid(valid)
                    .setCurrentBalance(saldoAleatorio)
                    .setMessage(valid ? "Autorizado (Saldo: " + String.format("%.2f", saldoAleatorio) + ")"
                            : "Saldo Insuficiente (Necessário: " + String.format("%.2f", req.getAmountRequired()) + ")")
                    .build();

            // Envia a resposta para o Core (Módulo 2)
            responseObserver.onNext(res);
            responseObserver.onCompleted();
        }

        /** FUNÇÃO: Notificação de saldo via Streaming */
        @Override
        public void streamBalanceUpdates(BalanceRequest req, StreamObserver<BalanceResponse> responseObserver) {
            // Simula o envio de atualizações contínuas para o Broker
            BalanceResponse update = BalanceResponse.newBuilder()
                    .setMessage("Atualização de saldo liquidada")
                    .setIsValid(true)
                    .build();

            responseObserver.onNext(update); // Envia mensagem pelo stream
            // Em um sistema real, o onCompleted() não seria chamado imediatamente
            responseObserver.onCompleted();
        }
    }
}