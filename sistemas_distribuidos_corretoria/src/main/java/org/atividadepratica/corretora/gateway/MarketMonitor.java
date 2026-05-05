package org.atividadepratica.corretora.gateway;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MarketMonitor extends Remote {
    /**
     * Método usado pelo Gateway para enviar ordens ao Core.
     * Deve estar na interface para ser visível via RMI.
     */
    void sendOrder(Order order) throws RemoteException;

    /** Consulta o resumo do mercado (Preço e Volume) */
    String getMarketSummary() throws RemoteException;

    /** Consulta a última cotação de um ativo específico */
    double getLastPrice(String asset) throws RemoteException;
}