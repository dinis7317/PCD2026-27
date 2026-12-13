package iscot.server;

import java.util.LinkedList;

import iscot.event.Event;

public class TopicQueue {
    private final LinkedList<Event> fila = new LinkedList<>();

    public synchronized void put(Event evento) {
        fila.addLast(evento);
        notifyAll();
    }

    public synchronized Event peekBlocking() throws InterruptedException {
        while (fila.isEmpty()) {
            wait();
        }
        return fila.getFirst();
    }

    public synchronized void removeHead() {
        if (!fila.isEmpty()) {
            fila.removeFirst();
        }
    }

    public synchronized int size() {
        return fila.size();
    }
}