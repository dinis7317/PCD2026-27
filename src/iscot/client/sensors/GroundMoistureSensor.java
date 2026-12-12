package iscot.client.sensors;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.sensor.GroundMoistureSensorEvent;
import iscot.event.sensor.SensorEvent;

public class GroundMoistureSensor extends AbstractSensors {

	public GroundMoistureSensor(String ip, int port, Areas area) {
		super(ip, port, area);
	}

	public GroundMoistureSensor(String[] args) {
		super(args, Areas.Garden);
	}

	@Override
	protected SensorEvent criarEvento(float valor) {
		return new GroundMoistureSensorEvent(area, valor);
	}

	public void iniciarGUI() throws IOException {
		iniciarGUI("Sensor de Humidade do Solo", "ground_moisture.png", "Humidade do solo", "%",
				0, 100, 5, 40);
	}

	public static void main(String[] args) throws IOException {
		GroundMoistureSensor gsm = new GroundMoistureSensor(args);
		if (gsm.connect()) {
			gsm.iniciarGUI();
		}
	}
}
