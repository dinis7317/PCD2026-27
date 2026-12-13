package iscot.server;

import java.util.ArrayList;
import java.util.List;

import iscot.coordination.ModifiedCountdownLatch;
import iscot.event.Event;
import iscot.event.ReceptionConfirmationMessage;

public class Topic extends Thread {
    public static final int TEMPO_ESPERA_MS = 5000;

    private final String nome;
    private final TopicQueue fila = new TopicQueue();
    private final List<ClientHandler> subscritores = new ArrayList<>();

    private Event eventoAtual;
    private List<ClientHandler> porConfirmar;
    private List<ClientHandler> naoCumpriram;
    private ModifiedCountdownLatch latch;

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
        if (porConfirmar != null && porConfirmar.remove(cliente)) {
            latch.countdown();
            System.out.println("[tópico " + nome + "] #" + eventoAtual.getId() + ": " + cliente.descricao()
                    + " desligou-se, deixa de se esperar pela sua confirmação");
        }
    }

    public synchronized void confirmar(ClientHandler cliente, ReceptionConfirmationMessage confirmacao) {
        if (eventoAtual == null || confirmacao.getEventId() != eventoAtual.getId()) {
            System.out.println("[tópico " + nome + "] confirmação fora de tempo ignorada: " + confirmacao);
            return;
        }
        if (!porConfirmar.remove(cliente)) {
            return;
        }
        if (!confirmacao.isOk()) {
            naoCumpriram.add(cliente);
        }
        latch.countdown();
        System.out.println("[tópico " + nome + "] #" + eventoAtual.getId() + " confirmado por "
                + cliente.descricao() + ": " + confirmacao.getStatus() + " (faltam " + porConfirmar.size() + ")");
    }

    private synchronized List<ClientHandler> interessados(Event evento) {
        List<ClientHandler> destinos = new ArrayList<>();
        for (ClientHandler cliente : subscritores) {
            if (cliente.getArea() == evento.getArea()) {
                destinos.add(cliente);
            }
        }
        return destinos;
    }

    private synchronized ModifiedCountdownLatch prepararConfirmacoes(Event evento, List<ClientHandler> destinos) {
        eventoAtual = evento;
        porConfirmar = new ArrayList<>(destinos);
        naoCumpriram = new ArrayList<>();
        latch = new ModifiedCountdownLatch(destinos.size());
        return latch;
    }

    private synchronized void terminarConfirmacoes(int numDestinos) {
        String prefixo = "[tópico " + nome + "] #" + eventoAtual.getId();
        if (porConfirmar.isEmpty() && naoCumpriram.isEmpty()) {
            System.out.println(prefixo + " consumido por todos (" + numDestinos + "): pleno sucesso");
        } else if (porConfirmar.isEmpty()) {
            System.out.println(prefixo + " consumido por todos (" + numDestinos + "), mas não cumprido por "
                    + nomes(naoCumpriram));
        } else {
            System.out.println(prefixo + ": tempo esgotado, sem confirmação de " + nomes(porConfirmar)
                    + (naoCumpriram.isEmpty() ? "" : "; não cumprido por " + nomes(naoCumpriram)));
        }
        eventoAtual = null;
        porConfirmar = null;
        naoCumpriram = null;
        latch = null;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Event evento = fila.peekBlocking();
                List<ClientHandler> destinos = interessados(evento);

                if (destinos.isEmpty()) {
                    System.out.println("[tópico " + nome + "] ninguém subscreve na área " + evento.getArea()
                            + ": descartado " + evento);
                    fila.removeHead();
                    continue;
                }

                ModifiedCountdownLatch espera = prepararConfirmacoes(evento, destinos);
                for (ClientHandler cliente : destinos) {
                    if (cliente.enviar(evento)) {
                        System.out.println("[tópico " + nome + "] #" + evento.getId() + " entregue a "
                                + cliente.descricao() + ": " + evento);
                    }
                }
                espera.await(TEMPO_ESPERA_MS);
                terminarConfirmacoes(destinos.size());
                fila.removeHead();
            }
        } catch (InterruptedException e) {
            System.out.println("[tópico " + nome + "] terminado.");
        }
    }

    private static String nomes(List<ClientHandler> clientes) {
        List<String> nomes = new ArrayList<>();
        for (ClientHandler cliente : clientes) {
            nomes.add(cliente.descricao());
        }
        return String.join(", ", nomes);
    }
}