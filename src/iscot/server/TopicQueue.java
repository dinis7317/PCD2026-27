package iscot.server;

import java.util.LinkedList;

import iscot.event.Event;

/**
 * Fila FIFO de um tópico, feita só com synchronized/wait/notifyAll.
 * O evento da cabeça só sai da fila depois de ser entregue (e, na fase 7, consumido)
 * por todos os subscritores; por isso há peek e remoção em separado.
 */
public class TopicQueue {
    private final LinkedList<Event> fila = new LinkedList<>();

    /** Põe um evento no fim da fila e acorda quem estiver à espera de eventos. */
    public synchronized void put(Event evento) {
        fila.addLast(evento);
        notifyAll();
    }

    /** Espera até haver um evento e devolve o da cabeça, sem o tirar da fila. */
    public synchronized Event peekBlocking() throws InterruptedException {
        while (fila.isEmpty()) {
            wait();
        }
        return fila.getFirst();
    }

    /** Tira o evento da cabeça (depois de ter sido consumido). */
    public synchronized void removeHead() {
        if (!fila.isEmpty()) {
            fila.removeFirst();
        }
    }

    public synchronized int size() {
        return fila.size();
    }
}