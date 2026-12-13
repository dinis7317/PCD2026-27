package iscot.client.actuators;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.PainelHistorico;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;

public class Ventilator extends AbstractActuadores {

	private JFrame janela;
	private VentilatorIcon ventilator;
	private PainelHistorico historico;

	public Ventilator(String[] args) {
		super(args, Areas.WC);
	}

	@Override
	public void iniciarGUI() {
		janela = new JFrame("Ventilador em " + area);
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		fecharAoSair(janela);

		JPanel painel = new JPanel(new BorderLayout(5, 5));
		painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		ventilator = new VentilatorIcon();
		painel.add(ventilator, BorderLayout.CENTER);

		historico = new PainelHistorico();
		painel.add(historico, BorderLayout.SOUTH);

		janela.setContentPane(painel);
		janela.setLocation(600, 400);
		janela.pack();
		janela.setVisible(true);
	}

	@Override
	public void aplicarEvento(Event message) {
		if (message instanceof AreaVentilationOrderEvent order && order.getArea() == this.area) {
				ventilator.setLigado(order.isLigado());
				historico.registarAcao(order.isLigado() ? "Ventilador ligado" : "Ventilador desligado");
		}
	}

	public static void main(String[] args) {
		Ventilator atuador = new Ventilator(args);
		if (atuador.connect()) {
			atuador.iniciarGUI();
			atuador.startListening();
		}
	}
}
