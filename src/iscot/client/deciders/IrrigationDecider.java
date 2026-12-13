package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.event.highlevelorder.AreaIrrigationOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.GroundMoistureSensorEvent;
import iscot.event.sensor.SensorEvent;

public class IrrigationDecider extends AbstractDecider {

	private static final float LIMIAR_SOLO_SECO = 30f;

	public IrrigationDecider(String[] args) {
		super(args, Areas.Garden);
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent evento) {
		if (evento instanceof GroundMoistureSensorEvent solo) {
			return new AreaIrrigationOrderEvent(solo.getArea(), solo.getValor() < LIMIAR_SOLO_SECO);
		}
		return null;
	}

	public static void main(String[] args) {
		IrrigationDecider decider = new IrrigationDecider(args);
		if (decider.connect()) {
			decider.startListening();
		}
	}
}
