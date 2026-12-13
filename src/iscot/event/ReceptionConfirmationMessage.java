package iscot.event;

import java.io.Serializable;

/**
 * Resposta de um cliente a um evento que recebeu (secção 2.3 do enunciado):
 * { event: "evento-recebido", deviceId: "id-do-cliente", status: "OK"/"NOK" }.
 * Leva também o id e o tópico do evento, para o servidor saber a que evento se refere.
 */
public class ReceptionConfirmationMessage implements Serializable {

    private final int eventId;
    private final String topico;
    private final String event;
    private final int deviceId;
    private final String status;

    public ReceptionConfirmationMessage(Event evento, int deviceId, boolean ok) {
        this.eventId = evento.getId();
        this.topico = evento.getClass().getSimpleName();
        this.event = evento.toString();
        this.deviceId = deviceId;
        this.status = ok ? "OK" : "NOK";
    }

    public int getEventId() {
        return eventId;
    }

    public String getTopico() {
        return topico;
    }

    public String getEvent() {
        return event;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public String getStatus() {
        return status;
    }

    public boolean isOk() {
        return "OK".equals(status);
    }

    @Override
    public String toString() {
        return "{ event: \"" + event + "\", deviceId: \"" + deviceId + "\", status: \"" + status + "\" }";
    }
}