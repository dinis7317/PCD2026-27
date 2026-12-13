package iscot.client.deciders;

import iscot.client.AbstractClient;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;

import java.io.IOException;

public abstract class AbstractDecider extends AbstractClient {

    protected AbstractDecider(String[] args, Areas defaultArea) {
        super(args, defaultArea, Type.DECIDER);
    }

    // O servidor envia todos os SensorEvent da área e espera UMA resposta por evento:
    // a ordem de alto nível (mesma área) ou Boolean.TRUE se este decisor não tem nada a ordenar.
    public void startListening() {
        new Thread(() -> {
            try {
                while (true) {
                    Object recebido = receber();
                    HighLevelOrderEvent ordem = (recebido instanceof SensorEvent evento) ? decidir(evento) : null;
                    send(ordem != null ? ordem : Boolean.TRUE);
                    if (ordem != null) {
                        System.out.println("[" + nome() + "] " + recebido + " -> " + ordem);
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println(nome() + " desligado: " + e.getMessage());
            } finally {
                fecharConexao();
            }
        }, getClass().getSimpleName() + "-" + area).start();
    }

    // Devolve a ordem para este evento, ou null se o evento não é do tópico deste decisor.
    protected abstract HighLevelOrderEvent decidir(SensorEvent evento);
}
