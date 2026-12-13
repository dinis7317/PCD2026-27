package iscot.client.deciders;

import iscot.client.ArgumentosCliente;
import iscot.enums.Areas;
import iscot.enums.DeviceType;

public class TemperatureDecider extends AbstractDecider {

	public TemperatureDecider(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.TemperatureDecider.name());
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.BedRoom, DeviceType.TemperatureDecider.name());
		if (a != null) {
			new TemperatureDecider(a.ip, a.porto, a.area).iniciar();
		}
	}
}
