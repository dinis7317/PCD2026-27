package iscot;

import java.util.Arrays;

import iscot.client.AbstractClient;
import iscot.client.ArgumentosCliente;
import iscot.client.actuators.ArCondicionado;
import iscot.client.actuators.Irrigator;
import iscot.client.actuators.Light;
import iscot.client.actuators.Ventilator;
import iscot.client.deciders.IrrigationDecider;
import iscot.client.deciders.LightingDecider;
import iscot.client.deciders.TemperatureDecider;
import iscot.client.deciders.VentilationDecider;
import iscot.client.sensors.GroundMoistureSensor;
import iscot.client.sensors.HumiditySensor;
import iscot.client.sensors.LightSensor;
import iscot.client.sensors.TemperatureSensor;
import iscot.enums.DeviceType;

public class Iscot {

	public static void main(String[] args) {
		if (args.length != 4) {
			System.err.println("Uso: java iscot.Iscot IP PORT AreaDispositivo TipoDispositivo");
			System.err.println("Áreas: sala, quarto, cozinha, wc, jardim");
			System.err.println("Tipos: " + Arrays.toString(DeviceType.values()));
			return;
		}

		DeviceType tipo = DeviceType.fromNome(args[3]);
		if (tipo == null) {
			registarTipoDesconhecido(args);
			return;
		}

		switch (tipo) {
			case LightSensor -> LightSensor.main(args);
			case TemperatureSensor -> TemperatureSensor.main(args);
			case HumiditySensor -> HumiditySensor.main(args);
			case GroundMoistureSensor -> GroundMoistureSensor.main(args);
			case LightingDecider -> LightingDecider.main(args);
			case TemperatureDecider -> TemperatureDecider.main(args);
			case VentilationDecider -> VentilationDecider.main(args);
			case IrrigationDecider -> IrrigationDecider.main(args);
			case Light -> Light.main(args);
			case ArCondicionado -> ArCondicionado.main(args);
			case Ventilator -> Ventilator.main(args);
			case Irrigator -> Irrigator.main(args);
		}
	}

	private static void registarTipoDesconhecido(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, null, null);
		if (a == null) {
			return;
		}
		AbstractClient cliente = new AbstractClient(a.ip, a.porto, a.area, args[3]) {
			@Override
			protected void aposRegisto() {
			}
		};
		cliente.iniciar();
	}
}
