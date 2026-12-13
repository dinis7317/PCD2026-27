package iscot.client.sensors;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.sensor.HumiditySensorEvent;
import iscot.event.sensor.SensorEvent;

public class HumiditySensor extends AbstractSensors {

	public HumiditySensor(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.HumiditySensor.name());
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new HumiditySensorEvent(area, valor);
	}

	@Override
	protected void iniciarGUI() {
		criarJanela("Sensor de humidade do ar", "💧", "Humidade do ar", "%", 0, 100, 5, 60);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.WC, DeviceType.HumiditySensor.name());
		if (a != null) {
			new HumiditySensor(a.ip, a.porto, a.area).iniciar();
		}
	}
}
