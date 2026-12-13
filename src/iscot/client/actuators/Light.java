package iscot.client.actuators;

import java.awt.Component;

import iscot.client.ArgumentosCliente;
import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaLightingOrderEvent;

public class Light extends AbstractActuadores {

	private final LightIcon luz = new LightIcon();

	public Light(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.Light.name());
	}

	@Override
	protected String nomeJanela() {
		return "Luz";
	}

	@Override
	protected Component icone() {
		return luz;
	}

	@Override
	public boolean aplicarEvento(Event message) {
		if (message instanceof AreaLightingOrderEvent order && order.getArea() == this.area) {
			luz.setLigada(order.isLigado());
			historico.registarAcao(order.isLigado() ? "Lâmpada ligada" : "Lâmpada desligada");
			return true;
		}
		return false; // não é uma ordem para esta lâmpada
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.LivingRoom, DeviceType.Light.name());
		if (a != null) {
			new Light(a.ip, a.porto, a.area).iniciar();
		}
	}
}
