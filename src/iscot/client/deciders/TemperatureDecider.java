package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.highlevelorder.AreaTemperatureOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;
import iscot.event.sensor.TemperatureSensorEvent;

public class TemperatureDecider extends AbstractDecider {

	private static final float MINIMO = 18;
	private static final float MAXIMO = 25;
	private static final float TEMPERATURA_AQUECER = 22;
	private static final float TEMPERATURA_ARREFECER = 21;

	private AirConditioningMode ultimoModo;

	public TemperatureDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.TemperatureDecider.name());
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent leitura) {
		if (!(leitura instanceof TemperatureSensorEvent)) {
			return null;
		}
		AirConditioningMode modo;
		float temperatura;
		if (leitura.getValor() < MINIMO) {
			modo = AirConditioningMode.Aquecimento;
			temperatura = TEMPERATURA_AQUECER;
		} else if (leitura.getValor() > MAXIMO) {
			modo = AirConditioningMode.Frio;
			temperatura = TEMPERATURA_ARREFECER;
		} else {
			modo = AirConditioningMode.Desligado;
			temperatura = 0;
		}
		if (modo == ultimoModo) {
			return null;
		}
		ultimoModo = modo;
		return new AreaTemperatureOrderEvent(area, modo, temperatura);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.BedRoom, DeviceType.TemperatureDecider.name());
		if (a != null) {
			new TemperatureDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}