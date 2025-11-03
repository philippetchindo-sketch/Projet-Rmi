package com.store.rmi;

import com.store.rmi.ChatClient;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatServer extends Remote {
    void register(String username, ChatClient callback) throws RemoteException;
    void unregister(String username) throws RemoteException;
    void sendBroadcast(String from, String text) throws RemoteException;
    void sendPrivate(String from, String to, String text) throws RemoteException;
    List<String> listUsers() throws RemoteException;
}
