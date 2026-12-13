package iscot.client.sensors;

import iscot.enums.Areas;
import iscot.event.sensor.LightSensorEvent;
import iscot.event.sensor.SensorEvent;

public class LightSensor extends AbstractSensors {

	public LightSensor(String[] args) {
		super(args, Areas.LivingRoom);
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new LightSensorEvent(area, valor);
	}

	public void iniciarGUI() {
		iniciarGUI("Sensor de Luz", "💡", "Luz ambiente", "lux", 0, 1000, 5, 300);
	}

	public static void main(String[] args) {
		LightSensor sensor = new LightSensor(args);
		if (sensor.connect()) {
			sensor.iniciarGUI();
		}
	}
}
