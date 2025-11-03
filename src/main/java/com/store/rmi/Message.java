package com.store.rmi;

import java.io.Serializable;
import java.time.Instant;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { BROADCAST, PRIVATE, SYSTEM }

    private final String from;
    private final String to; // null pour broadcast
    private final String text;
    private final Instant timestamp;
    private final Type type;

    public Message(String from, String to, String text, Type type) {
        this.from = from;
        this.to = to;
        this.text = text;
        this.timestamp = Instant.now();
        this.type = type;
    }

    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getText() { return text; }
    public Instant getTimestamp() { return timestamp; }
    public Type getType() { return type; }

    @Override
    public String toString() {
        String target = (to == null) ? "TO:all" : "TO:" + to;
        return String.format("[%s] %s -> %s : %s", timestamp, from, target, text);
    }
}
