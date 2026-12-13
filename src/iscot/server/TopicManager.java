package iscot.server;

import java.util.HashMap;
import java.util.Map;

import iscot.event.Event;
import iscot.event.ReceptionConfirmationMessage;

public class TopicManager {
    private final Map<String, Topic> topicos = new HashMap<>();

    private int proximoIdEvento = 1;

    private synchronized int gerarIdEvento() {
        return proximoIdEvento++;
    }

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


    public void publicar(Event evento) {
        evento.atribuirId(gerarIdEvento());
        topico(evento.getClass()).publicar(evento);
    }

    public void confirmar(ClientHandler cliente, ReceptionConfirmationMessage confirmacao) {
        Topic topico;
        synchronized (this) {
            topico = topicos.get(confirmacao.getTopico());
        }
        if (topico == null) {
            System.out.println("Confirmação de um tópico que não existe ignorada: " + confirmacao);
            return;
        }
        topico.confirmar(cliente, confirmacao);
    }

    public void subscrever(ClientHandler cliente) {
        for (Class<?> classe : cliente.getTipoDispositivo().getTopicosConsumidos()) {
            topico(classe).subscrever(cliente);
        }
    }

    public void cancelarSubscricoes(ClientHandler cliente) {
        for (Class<?> classe : cliente.getTipoDispositivo().getTopicosConsumidos()) {
            topico(classe).cancelarSubscricao(cliente);
        }
    }
}