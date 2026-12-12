package iscot.client.actuators;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.ACIcon;
import iscot.client.gui.PainelHistorico;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.highlevelorder.AreaTemperatureOrderEvent;
import iscot.event.highlevelorder.AreaVentilationOrderEvent;

public class ArCondicionado {

    private final Areas area;
    private final JFrame janela;
    private final ACIcon arCond;
    private final PainelHistorico painelHistorico;

    public ArCondicionado(Areas area) {
        this.area = area;

        janela = new JFrame("Ar Condicionado em " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        arCond = new ACIcon();
        painel.add(arCond, BorderLayout.CENTER);

        painelHistorico = new PainelHistorico();
        painel.add(painelHistorico, BorderLayout.SOUTH);

        janela.setContentPane(painel);
        janela.setLocation(600, 400);
        janela.pack();
        janela.setVisible(true);
    }

    public void aplicarEvento(Event message) {
        if (message instanceof AreaTemperatureOrderEvent order && order.getArea() == this.area) {
            turnAC(order);
        } else if (message instanceof AreaVentilationOrderEvent order && order.getArea() == this.area) {
            AirConditioningMode atual = arCond.getModo();
            if (atual == AirConditioningMode.Cold || atual == AirConditioningMode.Heating) {
                System.out.println("Ordem de Ventilation ignorada: AC em " + atual);
            } else if (order.isLigado()) {
                arCond.setModo(AirConditioningMode.Ventilation);
                painelHistorico.registarAcao("AC em Ventilation");
            } else if (atual == AirConditioningMode.Ventilation) {
                arCond.setModo(AirConditioningMode.Off);
                painelHistorico.registarAcao("AC Off");
            }
        }
    }

    private void turnAC(AreaTemperatureOrderEvent order) {
        if (order.getModo() == AirConditioningMode.Off) {
            arCond.setModo(AirConditioningMode.Off);
            painelHistorico.registarAcao("AC Off");
        } else {
            if (order.getTemperatura() >= 16 && order.getTemperatura() <= 30) {
                arCond.setTemperatura(order.getTemperatura());
            }
            arCond.setModo(order.getModo());
            painelHistorico.registarAcao("AC em " + order.getModo() + " (" + order.getTemperatura() + " ºC)");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 0 && args.length != 1) {
            System.err.println("Invalid arguments!");
            return;
        }
        Areas area = (args.length == 1) ? Areas.valueOf(args[0]) : Areas.BedRoom;
        ArCondicionado ac = new ArCondicionado(area);
        Thread.sleep(1000);
        ac.aplicarEvento(new AreaTemperatureOrderEvent(area, AirConditioningMode.Cold, 21.0f));
    }
}