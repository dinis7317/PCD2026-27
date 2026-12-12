package iscot.server;

import iscot.enums.Type;
import iscot.event.Event;
import iscot.event.sensor.SensorEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class IscotServer {
    private static final String DEFAULT_IP = "127.0.0.1";
    private static final int DEFAULT_PORT = 8080;

    private int port;
    private String ip;
    private int nextDeviceId = 1;

    private final TopicManager topicManager;
    private final List<ClientHandler> clients = new ArrayList<>();


    public IscotServer(String ip, int port) {
        if (ip == null || ip.isEmpty()) {
            this.ip = DEFAULT_IP;
            this.port = DEFAULT_PORT;
        } else {
            this.ip = ip;
            this.port = port;
        }

        this.topicManager = new TopicManager(this);
    }

    public void startService() throws IOException {

        ServerSocket socket = new ServerSocket(
                port, 50, InetAddress.getByName(ip)
        );

        System.out.println("Servidor no:" + ip + ":" + port);

        try {
            topicManager.start();

            while (true) {
                Socket clientSocket = socket.accept();
                int deviceId = nextDeviceId++;
                ClientHandler clientHandler = new ClientHandler(clientSocket, deviceId, this);
                clientHandler.start();
                System.out.println("Novo cliente: " + clientSocket.getInetAddress().getHostAddress());
            }
        } finally {
            socket.close();
        }
    }

    public synchronized void registerClient(ClientHandler client) {
        clients.add(client);
    }

    public synchronized void unregisterClient(ClientHandler client) {
        clients.remove(client);
    }

    public synchronized int getNumberOfConsumers(Event event) {
        int count = 0;
        Type consumerType = (event instanceof SensorEvent) ? Type.ACTUATOR : Type.SENSOR;


        for (ClientHandler client : clients) {
            if (client.getTipoCliente() == event.getType() && client.getArea() == event.getArea()) {
                count++;
            }
        }
        return count;
    }

    public TopicManager getTopicManager() {
        return topicManager;
    }

    public static void main(String[] args) throws IOException {
        String ip = DEFAULT_IP;
        int port = DEFAULT_PORT;

        if (args.length >= 2) {
            ip = args[0];
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Porto inválido. A usar " + DEFAULT_PORT);
            }
        }

        try {
            new IscotServer(ip, port).startService();
        } catch (IOException e) {
            System.err.println("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }

    public <T extends Event> void notifyDeletedMessage(T removedEvent) {

    }
}
