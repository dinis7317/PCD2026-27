package iscot.client.actuators;

import java.awt.Component;

import iscot.client.ArgumentosCliente;
import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaTemperatureOrderEvent;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;

public class ArCondicionado extends AbstractActuadores {

    private final ACIcon arCond = new ACIcon();

    public ArCondicionado(String ip, int port, Areas area) {
        super(ip, port, area, DeviceType.ArCondicionado.name());
    }

    @Override
    protected String nomeJanela() {
        return "Ar Condicionado";
    }

    @Override
    protected Component icone() {
        return arCond;
    }

    @Override
    public boolean aplicarEvento(Event message) {
        if (message instanceof AreaTemperatureOrderEvent order && order.getArea() == this.area) {
            turnAC(order);
            return true;
        }
        if (message instanceof AreaVentilationOrderEvent order && order.getArea() == this.area) {
            AirConditioningMode atual = arCond.getModo();
            if (order.isLigado()) {
                if (atual == AirConditioningMode.Frio || atual == AirConditioningMode.Aquecimento) {
                    System.out.println("Ordem de ventilação ignorada: AC em " + atual);
                    return false; // a aquecer/arrefecer não passa a ventilação: ordem não cumprida
                }
                arCond.setModo(AirConditioningMode.Ventilação);
                historico.registarAcao("AC em Ventilação");
            } else if (atual == AirConditioningMode.Ventilação) {
                arCond.setModo(AirConditioningMode.Desligado);
                historico.registarAcao("AC desligado");
            }
            return true; // desligar a ventilação com o AC noutro modo: já está cumprido
        }
        return false; // não é uma ordem para este AC
    }

    private void turnAC(AreaTemperatureOrderEvent order) {
        if (order.getModo() == AirConditioningMode.Desligado) {
            arCond.setModo(AirConditioningMode.Desligado);
            historico.registarAcao("AC desligado");
        } else {
            if (order.getTemperatura() >= 16 && order.getTemperatura() <= 30) {
                arCond.setTemperatura(order.getTemperatura());
            }
            arCond.setModo(order.getModo());
            historico.registarAcao("AC em " + order.getModo() + " (" + order.getTemperatura() + " ºC)");
        }
    }

    public static void main(String[] args) {
        ArgumentosCliente a = ArgumentosCliente.ler(args, Areas.BedRoom, DeviceType.ArCondicionado.name());
        if (a != null) {
            new ArCondicionado(a.ip, a.porto, a.area).iniciar();
        }
    }
}
