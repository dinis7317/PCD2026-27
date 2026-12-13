package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.event.highlevelorder.AreaLightingOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.LightSensorEvent;
import iscot.event.sensor.SensorEvent;

public class LightingDecider extends AbstractDecider {

	private static final float LIMIAR_LUX = 200f;

	public LightingDecider(String[] args) {
		super(args, Areas.LivingRoom);
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent evento) {
		if (evento instanceof LightSensorEvent luz) {
			return new AreaLightingOrderEvent(luz.getArea(), luz.getValor() < LIMIAR_LUX);
		}
		return null;
	}

	public static void main(String[] args) {
		LightingDecider decider = new LightingDecider(args);
		if (decider.connect()) {
			decider.startListening();
		}
	}
}
