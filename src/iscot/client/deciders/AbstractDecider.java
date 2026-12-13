package iscot.client.deciders;

import iscot.client.AbstractClient;
import iscot.enums.Areas;

/**
 * Base dos decisores: ligação ao servidor (herdada) e thread de escuta para receber as
 * leituras dos sensores. A lógica de decisão de cada um entra na fase 6.
 */
public abstract class AbstractDecider extends AbstractClient {

	protected AbstractDecider(String ip, int port, Areas area, String tipoDispositivo) {
		super(ip, port, area, tipoDispositivo);
	}

	@Override
	protected void aposRegisto() {
		iniciarEscuta();
	}
}
