package iscot.enums;

/**
 * Tipos concretos de dispositivo que o servidor aceita no registo (o "TipoDispositivo"
 * passado como argumento ao cliente). Um tipo que não esteja aqui faz o servidor recusar a ligação.
 */
public enum DeviceType {
	LightSensor(Type.SENSOR),
	TemperatureSensor(Type.SENSOR),
	HumiditySensor(Type.SENSOR),
	GroundMoistureSensor(Type.SENSOR),

	LightingDecider(Type.DECIDER),
	TemperatureDecider(Type.DECIDER),
	VentilationDecider(Type.DECIDER),
	IrrigationDecider(Type.DECIDER),

	Light(Type.ACTUATOR),
	ArCondicionado(Type.ACTUATOR),
	Ventilator(Type.ACTUATOR),
	Irrigator(Type.ACTUATOR);

	private final Type type;

	DeviceType(Type type) {
		this.type = type;
	}

	/** SENSOR, DECIDER ou ACTUATOR. */
	public Type getType() {
		return type;
	}

	/** Devolve o tipo com este nome (sem distinguir maiúsculas), ou null se não existir. */
	public static DeviceType fromNome(String nome) {
		if (nome == null) {
			return null;
		}
		for (DeviceType d : values()) {
			if (d.name().equalsIgnoreCase(nome.trim())) {
				return d;
			}
		}
		return null;
	}
}
