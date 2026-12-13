package iscot.server;

import java.util.HashMap;
import java.util.Map;

import iscot.event.Event;

/**
 * Gere os tópicos do broker: um tópico por classe de evento, criado (com a sua thread) da
 * primeira vez que é preciso.
 */
public class TopicManager {
    private final Map<String, Topic> topicos = new HashMap<>();

    /** Devolve o tópico com este nome, criando-o e arrancando a sua thread se ainda não existir. */
    private synchronized Topic topico(Class<?> classe) {
        String nome = classe.getSimpleName();
        Topic topico = topicos.get(nome);
        if (topico == null) {
            topico = new Topic(nome);
            topicos.put(nome, topico);
            topico.start();
        }
        return topico;
    }

    /** Põe o evento na fila do tópico da sua classe. */
    public void publicar(Event evento) {
        topico(evento.getClass()).publicar(evento);
    }

    /** Inscreve o cliente em todos os tópicos que o seu tipo de dispositivo consome. */
    public void subscrever(ClientHandler cliente) {
        for (Class<?> classe : cliente.getTipoDispositivo().getTopicosConsumidos()) {
            topico(classe).subscrever(cliente);
        }
    }

    /** Retira o cliente de todos os tópicos (quando se desliga). */
    public void cancelarSubscricoes(ClientHandler cliente) {
        for (Class<?> classe : cliente.getTipoDispositivo().getTopicosConsumidos()) {
            topico(classe).cancelarSubscricao(cliente);
        }
    }
}