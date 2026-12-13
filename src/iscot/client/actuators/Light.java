package iscot.client.actuators;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.LightIcon;
import iscot.client.gui.PainelHistorico;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaLightingOrderEvent;

public class Light extends AbstractActuadores {

	private JFrame janela;
	private LightIcon luz;
	private PainelHistorico historico;

	public Light(String[] args) {
		super(args, Areas.LivingRoom);
	}

	@Override
	public void iniciarGUI() {
		janela = new JFrame("Luz em " + area);
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		fecharAoSair(janela);

		JPanel painel = new JPanel(new BorderLayout(5, 5));
		painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		luz = new LightIcon();
		painel.add(luz, BorderLayout.CENTER);

		historico = new PainelHistorico();
		painel.add(historico, BorderLayout.SOUTH);

		janela.setContentPane(painel);
		janela.setLocation(600, 400);
		janela.pack();
		janela.setVisible(true);
	}

	@Override
	public void aplicarEvento(Event message) {
		if (message instanceof AreaLightingOrderEvent order && order.getArea() == this.area) {
				luz.setLigada(order.isLigado());
				historico.registarAcao(order.isLigado() ? "Lâmpada ligada" : "Lâmpada desligada");
		}
	}

	public static void main(String[] args) {
		Light atuador = new Light(args);
		if (atuador.connect()) {
			atuador.iniciarGUI();
			atuador.startListening();
		}
	}
}
