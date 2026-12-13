package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;

public class VentilationDecider extends AbstractDecider {

	public VentilationDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.VentilationDecider.name());
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.WC, DeviceType.VentilationDecider.name());
		if (a != null) {
			new VentilationDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}
