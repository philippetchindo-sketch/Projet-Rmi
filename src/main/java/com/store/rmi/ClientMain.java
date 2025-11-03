package com.store.rmi;

import com.store.rmi.ChatServer;
import com.store.rmi.ChatClientImpl;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        try {
            if (args.length < 2) {
                System.out.println("Usage: java ClientMain <server-host> <username>");
                System.exit(1);
            }
            String host = args[0];
            String username = args[1];

            Registry reg = LocateRegistry.getRegistry(host, 1099);
            ChatServer server = (ChatServer) reg.lookup("ChatService");

            ChatClientImpl clientImpl = new ChatClientImpl(username);
            // register
            try {
                server.register(username, clientImpl);
            } catch (RemoteException e) {
                System.err.println("Register failed: " + e.getMessage());
                System.exit(1);
            }

            System.out.println("Connected as " + username + ". Commands:");
            System.out.println("/users -> list users");
            System.out.println("/pm <user> <message> -> private message");
            System.out.println("/quit -> disconnect and quit");
            System.out.println("Type message and press Enter to broadcast.");

            Scanner sc = new Scanner(System.in);
            while (true) {
                String line = sc.nextLine();
                if (line == null) continue;
                if (line.trim().isEmpty()) continue;

                if (line.equalsIgnoreCase("/quit")) {
                    server.unregister(username);
                    System.out.println("Disconnected.");
                    System.exit(0);
                } else if (line.equalsIgnoreCase("/users")) {
                    List<String> users = server.listUsers();
                    System.out.println("Users: " + String.join(", ", users));
                } else if (line.startsWith("/pm ")) {
                    // format: /pm user message...
                    String[] parts = line.split("\\s+", 3);
                    if (parts.length < 3) {
                        System.out.println("Usage: /pm <user> <message>");
                        continue;
                    }
                    String dest = parts[1];
                    String msg = parts[2];
                    try {
                        server.sendPrivate(username, dest, msg);
                    } catch (Exception e) {
                        System.out.println("Failed to send private: " + e.getMessage());
                    }
                } else {
                    // broadcast
                    try {
                        server.sendBroadcast(username, line);
                    } catch (RemoteException e) {
                        System.out.println("Failed to broadcast: " + e.getMessage());
                    }
                }
            }
        } catch (NotBoundException | RemoteException ex) {
            System.err.println("Client error: " + ex.getMessage());
            System.exit(2);
        }
    }
}
