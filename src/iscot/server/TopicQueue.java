package iscot.server;

import java.util.*;

import iscot.coordination.ModifiedCountdownLatch;
import iscot.event.Event;

public class TopicQueue {
    private final IscotServer server;
    private final Queue<QueueEntry> buffer = new LinkedList<>();

    public TopicQueue(IscotServer server) {
        this.server = server;
    }

    public synchronized void put(Event event, int numberOfConsumers) {
        buffer.add(new QueueEntry(event, numberOfConsumers));
        notifyAll();
    }

    public synchronized Event getNextEvent(int deviceId) throws InterruptedException{
        while (buffer.isEmpty() || buffer.peek().hasConsumed(deviceId)) {
            wait();
        }

        return buffer.peek().getEvent();
    }

    public Event removeEvent() throws InterruptedException {
        QueueEntry entry;
        synchronized (this) {
            while (buffer.isEmpty()) {
                wait();
            }

            entry = buffer.peek();
        }

        entry.getLatch().await(5000);

        synchronized (this) {
            Event event = buffer.poll().getEvent();
            notifyAll();
            return event;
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
        private final List<Integer> consumedBy = new ArrayList<>();

        public QueueEntry(Event event, int numberOfConsumers) {
            this.event = event;
            this.latch = new ModifiedCountdownLatch(numberOfConsumers);
        }

        public Event getEvent() {
            return event;
        }

        public ModifiedCountdownLatch getLatch() {
            return latch;
        }

        public boolean hasConsumed(int deviceId) {
            return consumedBy.contains(deviceId);
        }

        public void registerConsumption(int deviceId) {
            if (!hasConsumed(deviceId)) {
                consumedBy.add(deviceId);
                latch.countdown();
            }
        }
    }
}