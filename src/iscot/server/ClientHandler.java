package iscot.server;

import java.io.*;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.Event;
import iscot.event.RegistrationEvent;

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
                case SENSOR ->handleSensor();
                case ACTUATOR ->handleActuator();
                case DECIDER ->handleDecider();
                default -> System.err.println("Tipo de cliente desconhecido: " + tipoCliente);
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cliente " + deviceId + " desligou: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Erro ao fechar socket do cliente " + deviceId + ": " + e.getMessage());
            }
        }
    }

    private void handleSensor() {

    }

    private void handleActuator() {

    }

    private void handleDecider() {

    }

    private void doConnections(Socket socket) throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    private boolean registar() throws IOException, ClassNotFoundException {
        Object primeiro = in.readObject(); // bloqueia só esta thread até o cliente enviar

        if (!(primeiro instanceof RegistrationEvent reg) || reg.getType() == null || reg.getArea() == null) {
            send(-1); // -1 = recusado
            System.out.println("Ligação recusada: registo inválido -> " + primeiro);
            return false;
        }

        tipoCliente = reg.getType();
        area = reg.getArea();
        send(deviceId); // o cliente fica a saber o seu id único
        System.out.println("Registado: id=" + deviceId + " tipo=" + tipoCliente + " área=" + area);
        return true;
    }

    private void publishEvent(Event event) {
        int numberOfConsumers = server.getNumberOfConsumers(event);

        server.getTopicManager().publishEvent(event, numberOfConsumers);
    }

    // synchronized: no futuro, outras threads também vão escrever para este cliente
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
