package iscot.client.actuators;

import java.awt.Component;

import iscot.client.ArgumentosCliente;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;

public class Ventilator extends AbstractActuadores {

	private final VentilatorIcon ventilator = new VentilatorIcon();

	public Ventilator(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.Ventilator.name());
	}

	@Override
	protected String nomeJanela() {
		return "Ventilador";
	}

	@Override
	protected Component icone() {
		return ventilator;
	}

	@Override
	public boolean aplicarEvento(Event message) {
		if (message instanceof AreaVentilationOrderEvent order && order.getArea() == this.area) {
			ventilator.setLigado(order.isLigado());
			historico.registarAcao(order.isLigado() ? "Ventilador ligado" : "Ventilador desligado");
			return true;
		}
		return false; // não é uma ordem para este ventilador
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.WC, DeviceType.Ventilator.name());
		if (a != null) {
			new Ventilator(a.ip, a.porto, a.area).iniciar();
		}
	}
}
