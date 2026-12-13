package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.HumiditySensorEvent;
import iscot.event.sensor.SensorEvent;

/**
 * Ar húmido (mais de 70 %) liga a ventilação da área; abaixo disso desliga-a.
 * A ordem vai para ventiladores e ar condicionado; o AC só a cumpre se não estiver a aquecer/arrefecer.
 */
public class VentilationDecider extends AbstractDecider {

	private static final float LIMIAR_HUMIDADE = 70;

	private Boolean ventilacaoLigada; // última ordem dada (null = ainda nenhuma)

	public VentilationDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.VentilationDecider.name());
	}

	@Override
	protected HighLevelOrderEvent decidir(SensorEvent leitura) {
		if (!(leitura instanceof HumiditySensorEvent)) {
			return null;
		}
		boolean ligar = leitura.getValor() > LIMIAR_HUMIDADE;
		if (ventilacaoLigada != null && ventilacaoLigada == ligar) {
			return null; // já está assim: não repete a ordem
		}
		ventilacaoLigada = ligar;
		return new AreaVentilationOrderEvent(area, ligar);
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.WC, DeviceType.VentilationDecider.name());
		if (a != null) {
			new VentilationDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}