package iscot.client;

import java.awt.Frame;
import java.awt.Toolkit;
import java.io.IOException;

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
import iscot.enums.Areas;
import iscot.server.IscotServer;

/**
 * Arranca tudo numa só JVM: o servidor e uma casa de exemplo, com todos os clientes ligados
 * ao servidor. Mexer nos sliders dos sensores faz as ordens chegarem aos atuadores:
 * sensor -> servidor -> decisor -> servidor -> atuadores.
 *
 *   Sala:   sensor de luz, decisor de iluminação, 2 lâmpadas
 *   Quarto: sensores de temperatura e humidade, decisores de temperatura e ventilação,
 *           ar condicionado e ventilador
 *   Jardim: sensor de humidade do solo, decisor de rega, rega
 */
public class RunEverything {

	private static final String IP = ArgumentosCliente.IP_POR_OMISSAO;
	private static final int PORTO = ArgumentosCliente.PORTO_POR_OMISSAO;

	public static void main(String[] args) {
		arrancarServidor();

		// Primeiro decisores e atuadores, para já estarem subscritos quando os sensores enviarem o valor inicial
		new LightingDecider(IP, PORTO, Areas.LivingRoom).iniciar();
		new TemperatureDecider(IP, PORTO, Areas.BedRoom).iniciar();
		new VentilationDecider(IP, PORTO, Areas.BedRoom).iniciar();
		new IrrigationDecider(IP, PORTO, Areas.Garden).iniciar();

		new Light(IP, PORTO, Areas.LivingRoom).iniciar();
		new Light(IP, PORTO, Areas.LivingRoom).iniciar();
		new ArCondicionado(IP, PORTO, Areas.BedRoom).iniciar();
		new Ventilator(IP, PORTO, Areas.BedRoom).iniciar();
		new Irrigator(IP, PORTO, Areas.Garden).iniciar();

		new LightSensor(IP, PORTO, Areas.LivingRoom).iniciar();
		new TemperatureSensor(IP, PORTO, Areas.BedRoom).iniciar();
		new HumiditySensor(IP, PORTO, Areas.BedRoom).iniciar();
		new GroundMoistureSensor(IP, PORTO, Areas.Garden).iniciar();

		// Requisito 2.1: um tipo que não existe é recusado pelo servidor
		Iscot.main(new String[] { IP, String.valueOf(PORTO), "sala", "Torradeira" });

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
}