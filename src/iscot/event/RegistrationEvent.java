package iscot.event;

import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.enums.Type;

/**
 * Primeira mensagem de qualquer cliente: diz ao servidor a área da casa e o tipo de dispositivo.
 * O tipo vai como texto (tal como chegou nos argumentos) para ser o servidor a validá-lo.
 */
public class RegistrationEvent extends Event {

	private final String tipoDispositivo;

	public RegistrationEvent(Areas area, String tipoDispositivo) {
		super(area);
		this.tipoDispositivo = tipoDispositivo;
	}

	/** Nome do tipo de dispositivo, ex.: "Light" ou "LightSensor". Pode não existir. */
	public String getTipoDispositivo() {
		return tipoDispositivo;
	}

	/** SENSOR, DECIDER ou ACTUATOR; null se o tipo de dispositivo não existir. */
	@Override
	public Type getType() {
		DeviceType d = DeviceType.fromNome(tipoDispositivo);
		return d == null ? null : d.getType();
	}

	@Override
	public String toString() {
		return "RegistrationEvent {area=" + getArea() + ", tipoDispositivo=" + tipoDispositivo + "}";
	}
}
