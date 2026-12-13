package iscot.client.sensors;

import iscot.enums.Areas;
import iscot.event.sensor.HumiditySensorEvent;
import iscot.event.sensor.SensorEvent;

public class HumiditySensor extends AbstractSensors {

	public HumiditySensor(String[] args) {
		super(args, Areas.WC);
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new HumiditySensorEvent(area, valor);
	}

	public void iniciarGUI() {
		iniciarGUI("Sensor de humidade do ar", "💧", "Humidade do ar", "%", 0, 100, 5, 60);
	}

	public static void main(String[] args) {
		HumiditySensor sensor = new HumiditySensor(args);
		if (sensor.connect()) {
			sensor.iniciarGUI();
		}
	}
}
