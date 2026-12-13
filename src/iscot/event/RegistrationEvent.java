package iscot.event;

import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.enums.Type;

public class RegistrationEvent extends Event {

	private final String tipoDispositivo;

	public RegistrationEvent(Areas area, String tipoDispositivo) {
		super(area);
		this.tipoDispositivo = tipoDispositivo;
	}

	public String getTipoDispositivo() {
		return tipoDispositivo;
	}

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
