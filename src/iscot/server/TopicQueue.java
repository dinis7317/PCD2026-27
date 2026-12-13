package iscot.server;

import java.util.*;

import iscot.coordination.ModifiedCountdownLatch;
import iscot.event.Event;

public class TopicQueue {

    private final IscotServer server;
    private final Queue<QueueEntry> buffer = new LinkedList<>();

    private static final int TIMEOUT = 5000;

    public TopicQueue(IscotServer server) {
        this.server = server;
    }

    public synchronized void put(Event event, List<Integer> consumers) {
        buffer.add(new QueueEntry(event, consumers));
        notifyAll();
    }

    public synchronized Event getNextEvent(int deviceId)
            throws InterruptedException {

        while (buffer.isEmpty() ||
                !buffer.peek().canConsume(deviceId)) {
            wait();
        }

        return buffer.peek().getEvent();
    }

    public void removeEvent() throws InterruptedException {
        QueueEntry entry;

        synchronized (this) {
            while (buffer.isEmpty()) {
                wait();
            }

            entry = buffer.peek();
        }

        entry.getLatch().await(TIMEOUT);

        synchronized (this) {
            if (buffer.peek() == entry) {
                buffer.poll();
                notifyAll();
            }
        }
    }

    public synchronized void registerConsumption(int deviceId, Event event) {
        QueueEntry entry = buffer.peek();

        if (entry != null && entry.getEvent() == event) {
            entry.registerConsumption(deviceId);
        }
    }

    private static class QueueEntry {

        private final Event event;
        private final ModifiedCountdownLatch latch;
        private final List<Integer> pendingConsumers;

        public QueueEntry(Event event, List<Integer> consumers) {
            this.event = event;
            this.pendingConsumers = new ArrayList<>(consumers);
            this.latch = new ModifiedCountdownLatch(pendingConsumers.size());
        }

        public Event getEvent() {
            return event;
        }

        public ModifiedCountdownLatch getLatch() {
            return latch;
        }

        public boolean canConsume(int deviceId) {
            return pendingConsumers.contains(deviceId);
        }

        public void registerConsumption(int deviceId) {
            if (pendingConsumers.remove(Integer.valueOf(deviceId))) {
                latch.countdown();
            }
        }
    }
}