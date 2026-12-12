package iscot.client.sensors;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.sensor.LightSensorEvent;
import iscot.event.sensor.SensorEvent;

public class LightSensor extends AbstractSensors {

	public LightSensor(String ip, int port, Areas area) {
		super(ip, port, area);
	}

	public LightSensor(String[] args) {
		super(args, Areas.LivingRoom);
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new LightSensorEvent(area, valor);
	}

	public void iniciarGUI() throws IOException {
		iniciarGUI("Sensor de Luz", "💡", "Luz ambiente", "lux", 0, 1000, 5, 300);
	}

	public static void main(String[] args) throws IOException {
		LightSensor sensor = new LightSensor(args);
		if (sensor.connect()) {
			sensor.iniciarGUI();
		}
	}
}
