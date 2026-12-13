package iscot.client.deciders;

import java.io.IOException;

import iscot.client.AbstractClient;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;

/**
 * Base dos decisores: recebem as leituras dos sensores da sua área, decidem e publicam
 * ordens de alto nível para os atuadores.
 */
public abstract class AbstractDecider extends AbstractClient {

	protected AbstractDecider(String ip, int port, Areas area, String tipoDispositivo) {
		super(ip, port, area, tipoDispositivo);
	}

	@Override
	protected void aposRegisto() {
		iniciarEscuta();
	}

	/**
	 * Decide que ordem dar para esta leitura. Devolve null se não houver nada a mudar.
	 * Só é chamado pela thread de escuta, por isso o estado de cada decisor não precisa de synchronized.
	 */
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

	/** Envia uma ordem de alto nível ao servidor, que a publica para os atuadores. */
	protected void publicar(HighLevelOrderEvent ordem) {
		try {
			send(ordem);
			System.out.println(descricao() + " publicou: " + ordem);
		} catch (IOException e) {
			System.err.println(descricao() + ": não foi possível publicar " + ordem + " (" + e.getMessage() + ")");
		}
	}
}