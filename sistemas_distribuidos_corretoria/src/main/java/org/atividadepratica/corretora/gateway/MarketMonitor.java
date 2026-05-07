package org.atividadepratica.corretora.gateway;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MarketMonitor extends Remote {
    // Método chamado pelo Gateway para enviar uma ordem recebida via Socket para o Core
    void sendOrder(Order order) throws RemoteException;

    // Métodos para monitoramento externo do livro de ofertas
    String getMarketSummary() throws RemoteException;
    double getLastPrice(String asset) throws RemoteException;
}