package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;

public class LightingDecider extends AbstractDecider {

	public LightingDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.LightingDecider.name());
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.LivingRoom, DeviceType.LightingDecider.name());
		if (a != null) {
			new LightingDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}
