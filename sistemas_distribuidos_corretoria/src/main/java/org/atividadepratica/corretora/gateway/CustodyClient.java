package org.atividadepratica.corretora.gateway;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import org.atividadepratica.corretora.custody.*;

public class CustodyClient {
    private final ManagedChannel channel;
    private final CustodyServiceGrpc.CustodyServiceBlockingStub blockingStub;

    public CustodyClient() {
        // Estabelece canal de comunicação sem criptografia (plaintext) na porta 9090
        this.channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();
        // Inicializa o stub bloqueante (síncrono) para enviar requisições
        this.blockingStub = CustodyServiceGrpc.newBlockingStub(channel);
    }

    // Consulta se a conta tem saldo. Lança exceção se a rede falhar.
    public BalanceResponse validarComDetalhes(Order o) throws Exception {
        try {
            BalanceRequest req = BalanceRequest.newBuilder()
                    .setAccountId(o.getCorretora())
                    .setAmountRequired(o.getPrice() * o.getQuantity())
                    .setAsset(o.getAsset())
                    .build();
            return blockingStub.validateBalance(req);
        } catch (StatusRuntimeException e) {
            throw new Exception("Falha de conexão gRPC");
        }
    }

    // Chamado pelo OrderBook quando as ordens casam, para efetivar a transferência
    public void efetivarTrade(String buyer, String seller, double totalValue) {
        TradeRequest req = TradeRequest.newBuilder()
                .setBuyerId(buyer)
                .setSellerId(seller)
                .setTotalValue(totalValue)
                .build();
        blockingStub.settleTrade(req);
    }
}