package iscot.client.sensors;

import iscot.client.AbstractClient;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.sensor.SensorEvent;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public abstract class AbstractSensors extends AbstractClient {

    protected AbstractSensors(String[] args, Areas defaultArea) {
        super(args, defaultArea, Type.SENSOR);
    }

    public void emitir(SensorEvent evento) {
        try {
            send(evento);
            System.out.println("[" + nome() + "] " + evento);
        } catch (IOException e) {
            System.err.println("Erro ao enviar evento: " + e.getMessage());
        }
    }

    // Cada sensor filho só diz QUE evento cria com o valor do slider.
    protected abstract SensorEvent criarEvento(float valor);

    // O AbstractSensors constrói o slider + JFrame igual para todos os sensores.
    protected void iniciarGUI(String tituloJanela, String icone, String nome, String unidade,
                              double minimo, double maximo, double passo, double valorInicial) {

        SensorControl slider = new SensorControl(icone, nome + " - " + area, unidade,
                minimo, maximo, passo, valorInicial,
                valor -> emitir(criarEvento((float) valor)));

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(slider, BorderLayout.CENTER);

        JFrame janela = new JFrame(tituloJanela + " - " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        fecharAoSair(janela);
        janela.setContentPane(painel);
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);

        // Envia logo o valor inicial ao servidor.
        emitir(criarEvento((float) slider.getValor()));
    }
}
