package iscot.client.actuators;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.AbstractClient;
import iscot.client.gui.PainelHistorico;
import iscot.enums.Areas;
import iscot.event.Event;

/**
 * Base dos atuadores: ligação ao servidor (herdada), janela com o ícone do dispositivo
 * e o histórico de ações, e thread de escuta para receber as ordens.
 */
public abstract class AbstractActuadores extends AbstractClient {

	protected final PainelHistorico historico = new PainelHistorico();

	protected AbstractActuadores(String ip, int port, Areas area, String tipoDispositivo) {
		super(ip, port, area, tipoDispositivo);
	}

	/** Nome que aparece no título da janela, ex.: "Luz". */
	protected abstract String nomeJanela();

	/** Componente gráfico que mostra o estado do dispositivo. */
	protected abstract Component icone();

	/** Aplica uma ordem de alto nível ao dispositivo (atualiza o ícone e o histórico). */
	public abstract void aplicarEvento(Event evento);

	@Override
	protected void aposRegisto() {
		iniciarGUI();
		iniciarEscuta();
	}

	/**
	 * As ordens chegam na thread de escuta, mas a janela (Swing) só pode ser mexida na thread
	 * do Swing (EDT). O invokeLater passa o trabalho para essa thread.
	 */
	@Override
	protected boolean processarEvento(Event evento) {
		System.out.println(descricao() + " recebeu: " + evento);
		SwingUtilities.invokeLater(() -> aplicarEvento(evento));
		return true;
	}

	protected void iniciarGUI() {
		JFrame janela = new JFrame(nomeJanela() + " em " + area + " (id " + getDeviceId() + ")");
		janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		janela.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				fecharConexao();
			}
		});

		JPanel painel = new JPanel(new BorderLayout(5, 5));
		painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		painel.add(icone(), BorderLayout.CENTER);
		painel.add(historico, BorderLayout.SOUTH);

		janela.setContentPane(painel);
		janela.setLocation(600, 400);
		janela.pack();
		janela.setVisible(true);
	}
}
