package com.store.rmi;

 

import com.store.rmi.ChatServerImpl;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {
    public static void main(String[] args) {
        try {
            int port = 1099;
            // start registry programmatically (if not already started)
            try {
                LocateRegistry.createRegistry(port);
                System.out.println("RMI registry started on port " + port);
            } catch (RemoteException e) {
                System.out.println("RMI registry probably already running on port " + port);
            }

            ChatServerImpl server = new ChatServerImpl();
            Registry reg = LocateRegistry.getRegistry(port);
            reg.rebind("ChatService", server);
            System.out.println("ChatService bound and ready.");
        } catch (RemoteException e) {
            System.err.println("Server failed to start: " + e.getMessage());
            System.exit(1);
        }
    }
}
