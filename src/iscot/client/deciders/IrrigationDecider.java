package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.highlevelorder.AreaIrrigationOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.GroundMoistureSensorEvent;
import iscot.event.sensor.SensorEvent;

/** Terra seca (menos de 30 % de humidade) liga a rega da área; acima disso desliga-a. */
public class IrrigationDecider extends AbstractDecider {

	private static final float LIMIAR_SOLO_SECO = 30;

	private Boolean regaLigada; // última ordem dada (null = ainda nenhuma)

	public IrrigationDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.IrrigationDecider.name());
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent leitura) {
		if (!(leitura instanceof GroundMoistureSensorEvent)) {
			return null;
		}
		boolean ligar = leitura.getValor() < LIMIAR_SOLO_SECO;
		if (regaLigada != null && regaLigada == ligar) {
			return null; // já está assim: não repete a ordem
		}
		regaLigada = ligar;
		return new AreaIrrigationOrderEvent(area, ligar);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.Garden, DeviceType.IrrigationDecider.name());
		if (a != null) {
			new IrrigationDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}