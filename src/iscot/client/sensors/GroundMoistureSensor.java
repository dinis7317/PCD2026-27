package iscot.client.sensors;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.sensor.GroundMoistureSensorEvent;
import iscot.event.sensor.SensorEvent;

public class GroundMoistureSensor extends AbstractSensors {

	public GroundMoistureSensor(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.GroundMoistureSensor.name());
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new GroundMoistureSensorEvent(area, valor);
	}

	@Override
	protected void iniciarGUI() {
		criarJanela("Sensor de Humidade do Solo", "🌱", "Humidade do solo", "%", 0, 100, 5, 40);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.Garden, DeviceType.GroundMoistureSensor.name());
		if (a != null) {
			new GroundMoistureSensor(a.ip, a.porto, a.area).iniciar();
		}
	}
}
