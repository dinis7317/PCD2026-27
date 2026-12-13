package iscot.client;

import java.awt.*;
import java.io.IOException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.Iscot;
import iscot.client.actuators.ArCondicionado;
import iscot.client.actuators.Irrigator;
import iscot.client.actuators.Light;
import iscot.client.actuators.Ventilator;
import iscot.client.deciders.IrrigationDecider;
import iscot.client.deciders.LightingDecider;
import iscot.client.deciders.TemperatureDecider;
import iscot.client.deciders.VentilationDecider;
import iscot.client.sensors.GroundMoistureSensor;
import iscot.client.sensors.HumiditySensor;
import iscot.client.sensors.LightSensor;
import iscot.client.sensors.TemperatureSensor;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaIrrigationOrderEvent;
import iscot.event.highlevelorder.AreaLightingOrderEvent;
import iscot.event.highlevelorder.AreaTemperatureOrderEvent;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;
import iscot.server.IscotServer;

/**
 * Arranca tudo numa só JVM: o servidor, os 4 decisores, os 4 atuadores e os 4 sensores,
 * todos ligados e registados no servidor. Mostra também um tipo inexistente a ser recusado.
 */
public class RunEverything {

	private static final String IP = ArgumentosCliente.IP_POR_OMISSAO;
	private static final int PORTO = ArgumentosCliente.PORTO_POR_OMISSAO;

	public static void main(String[] args) {
		arrancarServidor();

		new LightingDecider(IP, PORTO, Areas.LivingRoom).iniciar();
		new TemperatureDecider(IP, PORTO, Areas.BedRoom).iniciar();
		new VentilationDecider(IP, PORTO, Areas.WC).iniciar();
		new IrrigationDecider(IP, PORTO, Areas.Garden).iniciar();

		Light luz = new Light(IP, PORTO, Areas.LivingRoom);
		ArCondicionado ac = new ArCondicionado(IP, PORTO, Areas.BedRoom);
		Ventilator ventilador = new Ventilator(IP, PORTO, Areas.WC);
		Irrigator rega = new Irrigator(IP, PORTO, Areas.Garden);
		luz.iniciar();
		ac.iniciar();
		ventilador.iniciar();
		rega.iniciar();

		new LightSensor(IP, PORTO, Areas.LivingRoom).iniciar();
		new TemperatureSensor(IP, PORTO, Areas.BedRoom).iniciar();
		new HumiditySensor(IP, PORTO, Areas.WC).iniciar();
		new GroundMoistureSensor(IP, PORTO, Areas.Garden).iniciar();

		// Requisito 2.1: um tipo que não existe é recusado pelo servidor
		Iscot.main(new String[] { IP, String.valueOf(PORTO), "sala", "Torradeira" });

		// Até à fase 6 as ordens ainda não passam pelo servidor: este painel aplica-as diretamente
		criarCentroDeComando(luz, ac, ventilador, rega);
		arrumarJanelas();
	}

	/** Abre o servidor nesta JVM. Se o porto já estiver ocupado, assume que já há um servidor a correr. */
	private static void arrancarServidor() {
		IscotServer servidor = new IscotServer(IP, PORTO);
		try {
			servidor.abrir(); // depois disto os clientes já se podem ligar, sem precisar de sleep
		} catch (IOException e) {
			System.out.println("Não abri o servidor (" + e.getMessage() + "): uso o que já está a correr.");
			return;
		}
		new Thread(servidor::atenderClientes, "servidor").start();
	}

	private static void arrumarJanelas() {
		int larguraEcra = Toolkit.getDefaultToolkit().getScreenSize().width;
		int x = 10, y = 10, alturaLinha = 0;
		for (Frame f : Frame.getFrames()) {
			if (x + f.getWidth() > larguraEcra) {
				x = 10;
				y += alturaLinha + 10;
				alturaLinha = 0;
			}
			f.setLocation(x, y);
			x += f.getWidth() + 10;
			alturaLinha = Math.max(alturaLinha, f.getHeight());
		}
	}

	private static void criarCentroDeComando(Light luz, ArCondicionado ac, Ventilator ventilador, Irrigator rega) {
		JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));
		painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel pLuz = grupo(painel, "Luz - LivingRoom");
		botao(pLuz, "Ligar luz", new AreaLightingOrderEvent(Areas.LivingRoom, true), luz::aplicarEvento);
		botao(pLuz, "Desligar luz", new AreaLightingOrderEvent(Areas.LivingRoom, false), luz::aplicarEvento);

		JPanel pAc = grupo(painel, "Ar condicionado - BedRoom");
		botao(pAc, "AC frio 19 ºC", new AreaTemperatureOrderEvent(Areas.BedRoom, AirConditioningMode.Frio, 19), ac::aplicarEvento);
		botao(pAc, "AC quente 23 ºC", new AreaTemperatureOrderEvent(Areas.BedRoom, AirConditioningMode.Aquecimento, 23), ac::aplicarEvento);
		botao(pAc, "AC ventilação", new AreaVentilationOrderEvent(Areas.BedRoom, true), ac::aplicarEvento);
		botao(pAc, "AC desligar", new AreaTemperatureOrderEvent(Areas.BedRoom, AirConditioningMode.Desligado, 0), ac::aplicarEvento);

		JPanel pVent = grupo(painel, "Ventilador - WC");
		botao(pVent, "Ligar ventilador", new AreaVentilationOrderEvent(Areas.WC, true), ventilador::aplicarEvento);
		botao(pVent, "Desligar ventilador", new AreaVentilationOrderEvent(Areas.WC, false), ventilador::aplicarEvento);

		JPanel pRega = grupo(painel, "Rega - Garden");
		botao(pRega, "Ligar rega", new AreaIrrigationOrderEvent(Areas.Garden, true), rega::aplicarEvento);
		botao(pRega, "Desligar rega", new AreaIrrigationOrderEvent(Areas.Garden, false), rega::aplicarEvento);

		JFrame janela = new JFrame("Centro de comando");
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(10, 10);
		janela.setVisible(true);
	}

	private static JPanel grupo(JPanel pai, String titulo) {
		JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
		p.setBorder(BorderFactory.createTitledBorder(titulo));
		pai.add(p);
		return p;
	}

	private static void botao(JPanel p, String texto, Event evento, Consumer<Event> atuador) {
		JButton b = new JButton(texto);
		b.addActionListener(a -> {
			System.out.println("Ordem enviada: " + evento);
			atuador.accept(evento);
		});
		p.add(b);
	}
}
