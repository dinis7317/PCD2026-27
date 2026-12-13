package iscot.client.deciders;

import java.io.IOException;

import iscot.client.AbstractClient;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;

public abstract class AbstractDecider extends AbstractClient {

	protected AbstractDecider(String ip, int port, Areas area, String tipoDispositivo) {
		super(ip, port, area, tipoDispositivo);
	}

	@Override
	protected void aposRegisto() {
		iniciarEscuta();
	}

	protected abstract HighLevelOrderEvent decidir(SensorEvent leitura);

	@Override
	protected boolean processarEvento(Event evento) {
		if (!(evento instanceof SensorEvent leitura)) {
			return super.processarEvento(evento);
		}
		HighLevelOrderEvent ordem = decidir(leitura);
		if (ordem == null) {
			System.out.println(descricao() + ": " + leitura + " -> nada a mudar");
		} else {
			publicar(ordem);
		}
		return true;
	}

	protected void publicar(HighLevelOrderEvent ordem) {
		try {
			send(ordem);
			System.out.println(descricao() + " publicou: " + ordem);
		} catch (IOException e) {
			System.err.println(descricao() + ": não foi possível publicar " + ordem + " (" + e.getMessage() + ")");
		}
	}
}