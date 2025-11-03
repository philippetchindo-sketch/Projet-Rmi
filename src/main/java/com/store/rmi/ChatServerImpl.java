package com.store.rmi;

import com.store.rmi.ChatServer;
import com.store.rmi.ChatClient;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class ChatServerImpl extends UnicastRemoteObject implements ChatServer {
    private static final long serialVersionUID = 1L;

    // username -> ChatClient stub
    private final ConcurrentHashMap<String, ChatClient> clients = new ConcurrentHashMap<>();
    // optional: last messages
    private final CopyOnWriteArrayList<Message> history = new CopyOnWriteArrayList<>();
    private final int HISTORY_LIMIT = 200;

    protected ChatServerImpl() throws RemoteException {
        super();
    }

    @Override
    public void register(String username, ChatClient callback) throws RemoteException {
        if (username == null || username.trim().isEmpty()) {
            throw new RemoteException("Username cannot be empty");
        }
        if (clients.putIfAbsent(username, callback) != null) {
            throw new RemoteException("Username already taken");
        }
        Message sys = new Message("SYSTEM", null, username + " joined", Message.Type.SYSTEM);
        pushHistory(sys);
        broadcastSystem(sys);
        System.out.println(username + " registered.");
    }

    @Override
    public void unregister(String username) throws RemoteException {
        clients.remove(username);
        Message sys = new Message("SYSTEM", null, username + " left", Message.Type.SYSTEM);
        pushHistory(sys);
        broadcastSystem(sys);
        System.out.println(username + " unregistered.");
    }

    @Override
    public void sendBroadcast(String from, String text) throws RemoteException {
        Message msg = new Message(from, null, text, Message.Type.BROADCAST);
        pushHistory(msg);
        clients.forEach((user, stub) -> {
            try {
                stub.receiveMessage(msg);
            } catch (RemoteException e) {
                System.err.println("Failed to deliver to " + user + ", removing");
                clients.remove(user);
            }
        });
        System.out.println("Broadcast from " + from + ": " + text);
    }

    @Override
    public void sendPrivate(String from, String to, String text) throws RemoteException {
        ChatClient dest = clients.get(to);
        Message msg = new Message(from, to, text, Message.Type.PRIVATE);
        pushHistory(msg);
        if (dest != null) {
            try {
                dest.receiveMessage(msg);
            } catch (RemoteException e) {
                clients.remove(to);
                throw new RemoteException("User unreachable, removed from list");
            }
            // also send back to sender a copy (confirmation)
            ChatClient sender = clients.get(from);
            if (sender != null) {
                try { sender.receiveMessage(msg); } catch (RemoteException ignore) {}
            }
        } else {
            ChatClient sender = clients.get(from);
            if (sender != null) {
                Message err = new Message("SYSTEM", from, "User " + to + " not found", Message.Type.SYSTEM);
                try { sender.receiveMessage(err); } catch (RemoteException ignore) {}
            }
        }
        System.out.println("Private from " + from + " to " + to + ": " + text);
    }

    @Override
    public List<String> listUsers() throws RemoteException {
        return clients.keySet().stream().sorted().collect(Collectors.toList());
    }

    private void pushHistory(Message msg) {
        history.add(msg);
        if (history.size() > HISTORY_LIMIT) {
            // remove oldest(s)
            while (history.size() > HISTORY_LIMIT) {
                history.remove(0);
            }
        }
    }

    // send system message to all (used on join/leave)
    private void broadcastSystem(Message sys) {
        clients.forEach((user, stub) -> {
            try { stub.receiveMessage(sys); } catch (RemoteException e) { clients.remove(user); }
        });
    }
}
