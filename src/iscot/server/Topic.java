package iscot.server;

import java.util.ArrayList;
import java.util.List;

import iscot.event.Event;

/**
 * Um tópico do broker (uma classe de evento, ex.: "LightSensorEvent"): tem a sua fila, a lista
 * de subscritores e uma thread que entrega os eventos, um de cada vez, aos subscritores da área
 * do evento.
 */
public class Topic extends Thread {
    private final String nome;
    private final TopicQueue fila = new TopicQueue();
    private final List<ClientHandler> subscritores = new ArrayList<>();

    public Topic(String nome) {
        super("topico-" + nome);
        this.nome = nome;
    }

    public void publicar(Event evento) {
        fila.put(evento);
    }

    public synchronized void subscrever(ClientHandler cliente) {
        subscritores.add(cliente);
        System.out.println("[tópico " + nome + "] subscrito por " + cliente.descricao());
    }

    public synchronized void cancelarSubscricao(ClientHandler cliente) {
        subscritores.remove(cliente);
    }

    /**
     * Subscritores da área do evento. Devolve uma cópia para a thread do tópico poder enviar
     * sem ficar com o lock (senão bloqueava quem quer subscrever enquanto envia).
     */
    private synchronized List<ClientHandler> interessados(Event evento) {
        List<ClientHandler> destinos = new ArrayList<>();
        for (ClientHandler cliente : subscritores) {
            if (cliente.getArea() == evento.getArea()) {
                destinos.add(cliente);
            }
        }
        return destinos;
    }

    /** Entrega os eventos pela ordem em que chegaram. Só avança quando o da cabeça foi entregue. */
    @Override
    public void run() {
        try {
            while (true) {
                Event evento = fila.peekBlocking();
                List<ClientHandler> destinos = interessados(evento);

                if (destinos.isEmpty()) {
                    System.out.println("[tópico " + nome + "] ninguém subscreve na área " + evento.getArea()
                            + ": descartado " + evento);
                }
                for (ClientHandler cliente : destinos) {
                    if (cliente.enviar(evento)) {
                        System.out.println("[tópico " + nome + "] entregue a " + cliente.descricao() + ": " + evento);
                    }
                }
                // Fase 7: esperar aqui que todos os destinos confirmem o consumo (ModifiedCountdownLatch)

                fila.removeHead();
            }
        } catch (InterruptedException e) {
            System.out.println("[tópico " + nome + "] terminado.");
        }
    }
}