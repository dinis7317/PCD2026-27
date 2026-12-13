package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;

public class IrrigationDecider extends AbstractDecider {

	public IrrigationDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.IrrigationDecider.name());
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.Garden, DeviceType.IrrigationDecider.name());
		if (a != null) {
			new IrrigationDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}
