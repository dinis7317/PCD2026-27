package iscot.server;

import java.io.*;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.Event;
import iscot.event.RegistrationEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;

public class ClientHandler extends Thread {

    private final Socket socket;
    private final int deviceId;
    private final IscotServer server;

    private ObjectInputStream in;
    private ObjectOutputStream out;

    private Type tipoCliente;
    private Areas area;

    public ClientHandler(Socket socket, int deviceId, IscotServer server) {
        this.socket = socket;
        this.deviceId = deviceId;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            doConnections(socket);

            if (!registar()) {
                return;
            }

            switch (tipoCliente) {
                case SENSOR -> handleSensor();
                case DECIDER -> handleDecider();
                case ACTUATOR -> handleActuator();
                default -> System.err.println(
                        "Tipo de cliente desconhecido: " + tipoCliente
                );
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println(
                    "Cliente " + deviceId + " desligou: " + e.getMessage()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            server.unregisterClient(this);

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleSensor()
            throws IOException, ClassNotFoundException {

        while (true) {
            Object object = in.readObject();

            if (object instanceof SensorEvent event &&
                    event.getArea() == area) {

                publishEvent(event);
            }
        }
    }

    private void handleDecider()
            throws IOException, ClassNotFoundException,
            InterruptedException {

        TopicQueue queue = server.getTopicManager().getSensorQueue();

        while (true) {
            Event event = queue.getNextEvent(deviceId);

            send(event);

            Object response = in.readObject();

            if (response instanceof HighLevelOrderEvent order &&
                    order.getArea() == area) {

                queue.registerConsumption(deviceId, event);
                publishEvent(order);

            } else if (Boolean.TRUE.equals(response)) {

                queue.registerConsumption(deviceId, event);

            } else {
                throw new IOException("Resposta inválida do decisor");
            }
        }
    }

    private void handleActuator()
            throws IOException, ClassNotFoundException,
            InterruptedException {

        TopicQueue queue = server.getTopicManager().getHighLevelQueue();

        while (true) {
            Event event = queue.getNextEvent(deviceId);

            send(event);

            Object response = in.readObject();

            if (Boolean.TRUE.equals(response)) {
                queue.registerConsumption(deviceId, event);
            } else {
                throw new IOException("Resposta inválida do atuador");
            }
        }
    }

    private void publishEvent(Event event) {
        server.getTopicManager().publishEvent(event);
    }

    private void doConnections(Socket socket) throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        in = new ObjectInputStream(socket.getInputStream());
    }

    private boolean registar()
            throws IOException, ClassNotFoundException {

        Object primeiro = in.readObject();

        if (!(primeiro instanceof RegistrationEvent reg)
                || reg.getType() == null
                || reg.getArea() == null
                || reg.getType() == Type.DWC) {

            send(-1);
            return false;
        }

        tipoCliente = reg.getType();
        area = reg.getArea();

        server.registerClient(this);

        send(deviceId);

        System.out.println(
                "Registado: id=" + deviceId +
                        " tipo=" + tipoCliente +
                        " área=" + area
        );

        return true;
    }

    public synchronized void send(Object o) throws IOException {
        out.writeObject(o);
        out.flush();
    }

    public int getDeviceId() {
        return deviceId;
    }

    public Type getTipoCliente() {
        return tipoCliente;
    }

    public Areas getArea() {
        return area;
    }
}