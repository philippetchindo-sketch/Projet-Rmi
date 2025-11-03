package com.store.rmi;

import com.store.rmi.ChatClient;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ChatClientImpl extends UnicastRemoteObject implements ChatClient {
    private static final long serialVersionUID = 1L;

    protected ChatClientImpl(String username) throws RemoteException {
        super();
    }

    @Override
    public void receiveMessage(Message msg) throws RemoteException {
        // simple console output; client main will read it
        String prefix;
        prefix = switch (msg.getType()) {
            case BROADCAST -> "[BROADCAST]";
            case PRIVATE -> "[PRIVATE]";
            default -> "[SYSTEM]";
        };
        System.out.println(prefix + " " + msg);
    }

    @Override
    public void ping() throws RemoteException {
        // simple ping
    }
}
