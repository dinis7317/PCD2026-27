package iscot.client.sensors;


import iscot.enums.Areas;
import iscot.event.sensor.SensorEvent;
import iscot.event.sensor.TemperatureSensorEvent;

public class TemperatureSensor extends AbstractSensors {

    public TemperatureSensor(String[] args) {
        super(args, Areas.BedRoom);
    }

    @Override
    protected SensorEvent criarEvento(float valor) {
        return new TemperatureSensorEvent(area, valor);
    }

    public void iniciarGUI() {
        iniciarGUI("Sensor de Temperatura","🌡","Temperatura","°C",0, 40, 0.5, 20);
    }

    public static void main(String[] args) {
        TemperatureSensor sensor = new TemperatureSensor(args);

        if (sensor.connect()) {
            sensor.iniciarGUI();
        }
    }
}