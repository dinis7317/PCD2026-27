package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.HumiditySensorEvent;
import iscot.event.sensor.SensorEvent;

public class VentilationDecider extends AbstractDecider {

	private static final float LIMIAR_HUMIDADE = 70f;

	public VentilationDecider(String[] args) {
		super(args, Areas.WC);
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent evento) {
		if (evento instanceof HumiditySensorEvent humidade) {
			return new AreaVentilationOrderEvent(humidade.getArea(), humidade.getValor() > LIMIAR_HUMIDADE);
		}
		return null;
	}

	public static void main(String[] args) {
		VentilationDecider decider = new VentilationDecider(args);
		if (decider.connect()) {
			decider.startListening();
		}
	}
}
