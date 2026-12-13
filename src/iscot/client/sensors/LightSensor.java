package iscot.client.sensors;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.sensor.LightSensorEvent;
import iscot.event.sensor.SensorEvent;

public class LightSensor extends AbstractSensors {

	public LightSensor(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.LightSensor.name());
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new LightSensorEvent(area, valor);
	}

	@Override
	protected void iniciarGUI() {
		criarJanela("Sensor de Luz", "💡", "Luz ambiente", "lux", 0, 1000, 5, 300);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.LivingRoom, DeviceType.LightSensor.name());
		if (a != null) {
			new LightSensor(a.ip, a.porto, a.area).iniciar();
		}
	}
}
