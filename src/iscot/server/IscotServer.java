package iscot.server;

import iscot.event.Event;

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

    private ServerSocket serverSocket;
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

    /** Abre o porto. A partir daqui os clientes já se podem ligar (ficam em espera até serem aceites). */
    public void abrir() throws IOException {
        serverSocket = new ServerSocket(port, 50, InetAddress.getByName(ip));
        topicManager.start();
        System.out.println("Servidor IscoT à escuta em " + ip + ":" + port);
    }

    /** Aceita ligações para sempre; cada cliente fica com uma thread ClientHandler dedicada. */
    public void atenderClientes() {
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nova ligação de " + clientSocket.getRemoteSocketAddress());
                new ClientHandler(clientSocket, this).start();
            }
        } catch (IOException e) {
            System.out.println("O servidor deixou de aceitar ligações: " + e.getMessage());
        } finally {
            fechar();
        }
    }

    public void startService() throws IOException {
        abrir();
        atenderClientes();
    }

    public void fechar() {
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Erro ao fechar o servidor: " + e.getMessage());
        }
    }

    /** Id único em todo o sistema, atribuído a cada dispositivo cujo registo é aceite. */
    public synchronized int gerarDeviceId() {
        return nextDeviceId++;
    }

    public synchronized void registerClient(ClientHandler client) {
        clients.add(client);
        System.out.println("Clientes registados: " + clients.size());
    }

    public synchronized void unregisterClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Clientes registados: " + clients.size());
    }

    public synchronized int getNumberOfClients() {
        return clients.size();
    }

    public synchronized int getNumberOfConsumers(Event event) {
        int count = 0;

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

    public static void main(String[] args) {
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
