package iscot.client.actuators;

import iscot.client.AbstractClient;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.Event;

import java.io.IOException;

public abstract class AbstractActuadores extends AbstractClient {

    protected AbstractActuadores(String[] args, Areas defaultArea) {
        super(args, defaultArea, Type.ACTUATOR);
    }

    // O servidor envia todas as ordens de alto nível da área; cada atuador aplica as suas
    // e só depois confirma (Boolean.TRUE), para o servidor saber que a ação foi feita.
    public void startListening() {
        new Thread(() -> {
            try {
                while (true) {
                    Object recebido = receber();
                    if (recebido instanceof Event evento) {
                        aplicarEvento(evento);
                    }
                    send(Boolean.TRUE);
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println(nome() + " desligado: " + e.getMessage());
            } finally {
                fecharConexao();
            }
        }, getClass().getSimpleName() + "-" + area).start();
    }

    public abstract void iniciarGUI();

    // Chamado só pela thread de escuta (os ícones e o histórico atualizam a GUI com invokeLater);
    // ignora ordens que não são deste tipo de atuador.
    public abstract void aplicarEvento(Event evento);
}
