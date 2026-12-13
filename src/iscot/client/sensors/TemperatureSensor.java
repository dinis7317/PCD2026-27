package iscot.client.sensors;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.sensor.SensorEvent;
import iscot.event.sensor.TemperatureSensorEvent;

public class TemperatureSensor extends AbstractSensors {

	public TemperatureSensor(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.TemperatureSensor.name());
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new TemperatureSensorEvent(area, valor);
	}

	@Override
	protected void iniciarGUI() {
		criarJanela("Sensor de temperatura", "🌡", "Temperatura", "°C", 0, 40, 0.5, 20);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.BedRoom, DeviceType.TemperatureSensor.name());
		if (a != null) {
			new TemperatureSensor(a.ip, a.porto, a.area).iniciar();
		}
	}
}
