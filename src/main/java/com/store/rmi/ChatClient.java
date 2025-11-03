package com.store.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ChatClient extends Remote {
    void receiveMessage(Message msg) throws RemoteException;
    void ping() throws RemoteException; // simple heartbeat (optionnel)
}
