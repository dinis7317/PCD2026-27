package iscot.client;

import java.awt.Frame;
import java.awt.Toolkit;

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
import iscot.server.IscotServer;

// Demo completa num só processo: servidor, decisores, atuadores e sensores, todos ligados por sockets.
public class RunEverything {

	private static final String IP = "127.0.0.1";
	private static final String PORT = "8080";

	public static void main(String[] args) throws InterruptedException {
		new Thread(() -> IscotServer.main(new String[] { IP, PORT }), "IscotServer").start();
		Thread.sleep(500); // shortcut: espera fixa pelo ServerSocket; numa máquina lenta pode não chegar

		// Decisores e atuadores primeiro: o servidor só entrega cada evento a quem já estava registado.
		LightingDecider.main(argumentos("sala", "DECIDER"));
		TemperatureDecider.main(argumentos("quarto", "DECIDER"));
		VentilationDecider.main(argumentos("quarto", "DECIDER"));
		IrrigationDecider.main(argumentos("jardim", "DECIDER"));

		// Duas lâmpadas na sala: o ModifiedCountdownLatch do servidor espera pelas duas confirmações.
		Light.main(argumentos("sala", "ACTUATOR"));
		Light.main(argumentos("sala", "ACTUATOR"));
		// AC e ventilador no quarto: a ventilação é ignorada pelo AC se estiver em Cold/Heating.
		ArCondicionado.main(argumentos("quarto", "ACTUATOR"));
		Ventilator.main(argumentos("quarto", "ACTUATOR"));
		Irrigator.main(argumentos("jardim", "ACTUATOR"));

		LightSensor.main(argumentos("sala", "SENSOR"));
		TemperatureSensor.main(argumentos("quarto", "SENSOR"));
		HumiditySensor.main(argumentos("quarto", "SENSOR"));
		GroundMoistureSensor.main(argumentos("jardim", "SENSOR"));

		arrumarJanelas();
	}

	private static String[] argumentos(String area, String tipo) {
		return new String[] { IP, PORT, area, tipo };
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
