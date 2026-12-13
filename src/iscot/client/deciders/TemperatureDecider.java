package iscot.client.deciders;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.event.highlevelorder.AreaTemperatureOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;
import iscot.event.sensor.TemperatureSensorEvent;

public class TemperatureDecider extends AbstractDecider {

	private static final float MINIMO = 18f;
	private static final float MAXIMO = 25f;

	public TemperatureDecider(String[] args) {
		super(args, Areas.BedRoom);
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent evento) {
		if (!(evento instanceof TemperatureSensorEvent temp)) {
			return null;
		}
		if (temp.getValor() < MINIMO) {
			return new AreaTemperatureOrderEvent(temp.getArea(), AirConditioningMode.Heating, 22f);
		}
		if (temp.getValor() > MAXIMO) {
			return new AreaTemperatureOrderEvent(temp.getArea(), AirConditioningMode.Cold, 21f);
		}
		return new AreaTemperatureOrderEvent(temp.getArea(), AirConditioningMode.Off, 21f);
	}

	public static void main(String[] args) {
		TemperatureDecider decider = new TemperatureDecider(args);
		if (decider.connect()) {
			decider.startListening();
		}
	}
}
