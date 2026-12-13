package iscot.client.actuators;

import java.awt.Component;

import iscot.client.ArgumentosCliente;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaIrrigationOrderEvent;

public class Irrigator extends AbstractActuadores {

	private final IrrigationIcon irrigationIcon = new IrrigationIcon();

	public Irrigator(String ip, int port, Areas area) {
		super(ip, port, area, DeviceType.Irrigator.name());
	}

	@Override
	protected String nomeJanela() {
		return "Irrigador";
	}

	@Override
	protected Component icone() {
		return irrigationIcon;
	}

	@Override
	public boolean aplicarEvento(Event message) {
		if (message instanceof AreaIrrigationOrderEvent order && order.getArea() == this.area) {
			irrigationIcon.setAtiva(order.isLigado());
			historico.registarAcao(order.isLigado() ? "Rega ligada" : "Rega desligada");
			return true;
		}
		return false; // não é uma ordem para esta rega
	}

	public static void main(String[] args) {
		ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.Garden, DeviceType.Irrigator.name());
		if (a != null) {
			new Irrigator(a.ip, a.porto, a.area).iniciar();
		}
	}
}
