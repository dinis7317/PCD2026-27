package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.highlevelorder.AreaLightingOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.LightSensorEvent;
import iscot.event.sensor.SensorEvent;

/** Pouca luz (menos de 200 lux) liga as luzes da área; luz suficiente desliga-as. */
public class LightingDecider extends AbstractDecider {

	private static final float LIMIAR_LUX = 200;

	private Boolean luzesLigadas; // última ordem dada (null = ainda nenhuma)

	public LightingDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.LightingDecider.name());
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent leitura) {
		if (!(leitura instanceof LightSensorEvent)) {
			return null;
		}
		boolean ligar = leitura.getValor() < LIMIAR_LUX;
		if (luzesLigadas != null && luzesLigadas == ligar) {
			return null; // já estão assim: não repete a ordem
		}
		luzesLigadas = ligar;
		return new AreaLightingOrderEvent(area, ligar);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.LivingRoom, DeviceType.LightingDecider.name());
		if (a != null) {
			new LightingDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}