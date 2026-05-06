package org.atividadepratica.corretora.gateway;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import org.atividadepratica.corretora.custody.*;

public class CustodyClient {

    private final ManagedChannel channel;
    private final CustodyServiceGrpc.CustodyServiceBlockingStub blockingStub;
    private final CustodyServiceGrpc.CustodyServiceStub asyncStub;

    public CustodyClient() {
        this.channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        this.blockingStub = CustodyServiceGrpc.newBlockingStub(channel);
        this.asyncStub = CustodyServiceGrpc.newStub(channel);
    }

    public boolean validar(Order o) {
        double valor = o.getPrice() * o.getQuantity();

        BalanceRequest req = BalanceRequest.newBuilder()
                .setAccountId(o.getCorretora())
                .setAmountRequired(valor)
                .setAsset(o.getAsset())
                .build();

        BalanceResponse res = blockingStub.validateBalance(req);

        return res.getIsValid();
    }

    // Opcional: ligar streaming (não bloqueante)
    public void iniciarStream(Order o) {
        BalanceRequest req = BalanceRequest.newBuilder()
                .setAccountId(o.getCorretora())
                .setAmountRequired(0)
                .setAsset(o.getAsset())
                .build();

        asyncStub.streamBalanceUpdates(req, new StreamObserver<BalanceResponse>() {
            @Override
            public void onNext(BalanceResponse value) {
                System.out.println("[STREAM] " + o.getCorretora()
                        + " saldo=" + value.getCurrentBalance());
            }

            @Override public void onError(Throwable t) {}
            @Override public void onCompleted() {}
        });
    }
}