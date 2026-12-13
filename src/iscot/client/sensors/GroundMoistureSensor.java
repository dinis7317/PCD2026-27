package iscot.client.sensors;


import iscot.enums.Areas;
import iscot.event.sensor.GroundMoistureSensorEvent;
import iscot.event.sensor.SensorEvent;

public class GroundMoistureSensor extends AbstractSensors {

	public GroundMoistureSensor(String[] args) {
		super(args, Areas.Garden);
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new GroundMoistureSensorEvent(area, valor);
	}

	public void iniciarGUI() {
		iniciarGUI("Sensor de Humidade do Solo","🌱","Humidade do solo","%",0, 100, 5, 40);
	}

	public static void main(String[] args) {
		GroundMoistureSensor gsm = new GroundMoistureSensor(args);

		if (gsm.connect()) {
			gsm.iniciarGUI();
		}
	}
}