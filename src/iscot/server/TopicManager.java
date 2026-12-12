package iscot.server;

import iscot.event.Event;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;

public class TopicManager {
    private final TopicQueue sensorQueue;
    private final TopicQueue highLevelQueue;

    public TopicManager(IscotServer server) {
        this.sensorQueue = new TopicQueue(server);
        this.highLevelQueue = new TopicQueue(server);
    }

    public void publishEvent(Event event, int numberOfConsumers) {
        if (event instanceof SensorEvent) {
            sensorQueue.put(event, numberOfConsumers);
        }
        if (event instanceof HighLevelOrderEvent) {
            highLevelQueue.put(event, numberOfConsumers);
        }
    }

    private Thread createRemovalThread(TopicQueue queue) {

        return new Thread(() -> {
            try {
                while (true) {
                    queue.removeEvent();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public void start() {
        Thread sensorThread = createRemovalThread(sensorQueue);
        Thread highLevelThread = createRemovalThread(highLevelQueue);

        sensorThread.start();
        highLevelThread.start();
    }
}
