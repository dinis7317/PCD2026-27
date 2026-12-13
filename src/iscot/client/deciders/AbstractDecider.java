package iscot.client.deciders;

import java.io.IOException;

import iscot.client.AbstractClient;
import iscot.enums.Areas;
import iscot.event.highlevelorder.HighLevelOrderEvent;

/**
 * Base dos decisores: ligação ao servidor (herdada), thread de escuta para receber as
 * leituras dos sensores e envio de ordens de alto nível. A lógica de decisão entra na fase 6.
 */
public abstract class AbstractDecider extends AbstractClient {

	protected AbstractDecider(String ip, int port, Areas area, String tipoDispositivo) {
		super(ip, port, area, tipoDispositivo);
	}

	@Override
	protected void aposRegisto() {
		iniciarEscuta();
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