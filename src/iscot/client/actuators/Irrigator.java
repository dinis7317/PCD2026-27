package iscot.client.actuators;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.IrrigationIcon;
import iscot.client.gui.PainelHistorico;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaIrrigationOrderEvent;

public class Irrigator extends AbstractActuadores {

	private JFrame janela;
	private IrrigationIcon irrigationIcon;
	private PainelHistorico historico;

	public Irrigator(String[] args) {
		super(args, Areas.Garden);
	}

	@Override
	public void iniciarGUI() {
		janela = new JFrame("Irrigador em " + area);
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		fecharAoSair(janela);

		JPanel painel = new JPanel(new BorderLayout(5, 5));
		painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		irrigationIcon = new IrrigationIcon();
		painel.add(irrigationIcon, BorderLayout.CENTER);

		historico = new PainelHistorico();
		painel.add(historico, BorderLayout.SOUTH);

		janela.setContentPane(painel);
		janela.setLocation(600, 400);
		janela.pack();
		janela.setVisible(true);
	}

	@Override
	public void aplicarEvento(Event message) {
		if (message instanceof AreaIrrigationOrderEvent order && order.getArea() == this.area) {
				irrigationIcon.setAtiva(order.isLigado());
				historico.registarAcao(order.isLigado() ? "Rega ligada" : "Rega desligada");
			}
		}

	public static void main(String[] args) {
		Irrigator atuador = new Irrigator(args);
		if (atuador.connect()) {
			atuador.iniciarGUI();
			atuador.startListening();
		}
	}
}
