package iscot.server;

import iscot.enums.Type;
import iscot.event.Event;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;

import java.util.ArrayList;
import java.util.List;

public class TopicManager {

    private final IscotServer server;
    private final TopicQueue sensorQueue;
    private final TopicQueue highLevelQueue;

    public TopicManager(IscotServer server) {
        this.server = server;
        this.sensorQueue = new TopicQueue(server);
        this.highLevelQueue = new TopicQueue(server);
    }

    private List<Integer> getConsumers(Event event) {
        List<Integer> consumers = new ArrayList<>();

        Type consumerType;

        if (event instanceof SensorEvent) {
            consumerType = Type.DECIDER;
        } else if (event instanceof HighLevelOrderEvent) {
            consumerType = Type.ACTUATOR;
        } else {
            return consumers;
        }

        for (ClientHandler client : server.getClients()) {
            if (client.getTipoCliente() == consumerType &&
                    client.getArea() == event.getArea()) {

                consumers.add(client.getDeviceId());
            }
        }

        return consumers;
    }

    public void publishEvent(Event event) {
        List<Integer> consumers = getConsumers(event);

        if (event instanceof SensorEvent) {
            sensorQueue.put(event, consumers);

        } else if (event instanceof HighLevelOrderEvent) {
            highLevelQueue.put(event, consumers);
        }
    }

    private Thread createRemovalThread(TopicQueue queue) {
        return new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    queue.removeEvent();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public TopicQueue getSensorQueue() {
        return sensorQueue;
    }

    public TopicQueue getHighLevelQueue() {
        return highLevelQueue;
    }

    public void start() {
        Thread sensorThread = createRemovalThread(sensorQueue);
        Thread highLevelThread = createRemovalThread(highLevelQueue);

        sensorThread.start();
        highLevelThread.start();
    }
}