package iscot.enums;

import iscot.event.highlevelorder.AreaIrrigationOrderEvent;
import iscot.event.highlevelorder.AreaLightingOrderEvent;
import iscot.event.highlevelorder.AreaTemperatureOrderEvent;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;
import iscot.event.sensor.GroundMoistureSensorEvent;
import iscot.event.sensor.HumiditySensorEvent;
import iscot.event.sensor.LightSensorEvent;
import iscot.event.sensor.TemperatureSensorEvent;

public enum DeviceType {
	LightSensor(Type.SENSOR),
	TemperatureSensor(Type.SENSOR),
	HumiditySensor(Type.SENSOR),
	GroundMoistureSensor(Type.SENSOR),

	LightingDecider(Type.DECIDER, LightSensorEvent.class),
	TemperatureDecider(Type.DECIDER, TemperatureSensorEvent.class),
	VentilationDecider(Type.DECIDER, HumiditySensorEvent.class),
	IrrigationDecider(Type.DECIDER, GroundMoistureSensorEvent.class),

	Light(Type.ACTUATOR, AreaLightingOrderEvent.class),
	ArCondicionado(Type.ACTUATOR, AreaTemperatureOrderEvent.class, AreaVentilationOrderEvent.class),
	Ventilator(Type.ACTUATOR, AreaVentilationOrderEvent.class),
	Irrigator(Type.ACTUATOR, AreaIrrigationOrderEvent.class);

	private final Type type;
	private final Class<?>[] topicosConsumidos;

	DeviceType(Type type, Class<?>... topicosConsumidos) {
		this.type = type;
		this.topicosConsumidos = topicosConsumidos;
	}

	public Type getType() {
		return type;
	}

	public Class<?>[] getTopicosConsumidos() {
		return topicosConsumidos.clone();
	}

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