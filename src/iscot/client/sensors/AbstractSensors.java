package iscot.client.sensors;

import iscot.client.AbstractClient;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.event.sensor.SensorEvent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/** Base dos sensores: ligação ao servidor (herdada) + janela com o slider que emite leituras. */
public abstract class AbstractSensors extends AbstractClient {

    protected AbstractSensors(String ip, int port, Areas area, String tipoDispositivo) {
        super(ip, port, area, tipoDispositivo);
    }

    // 1. Cada sensor filho só diz QUE evento cria com o valor do slider:
    protected abstract SensorEvent criarEvento(float valor);

    // 2. Cada sensor filho abre a sua janela chamando criarJanela(...) com os seus valores:
    protected abstract void iniciarGUI();

    @Override
    protected void aposRegisto() {
        iniciarGUI();
    }

    /** Envia uma leitura ao servidor. */
    public void emitir(SensorEvent evento) {
        try {
            send(evento);
            System.out.println(descricao() + " enviou: " + evento);
        } catch (IOException e) {
            System.err.println(descricao() + ": não foi possível enviar " + evento + " (" + e.getMessage() + ")");
        }
    }

    // 3. O AbstractSensors constrói o slider + JFrame igual para todos os sensores:
    protected void criarJanela(String tituloJanela, String icone, String nome, String unidade,
                               double minimo, double maximo, double passo, double valorInicial) {

        SensorControl slider = new SensorControl(icone, nome + " - " + area, unidade,
                minimo, maximo, passo, valorInicial,
                valor -> emitir(criarEvento((float) valor)));

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(slider, BorderLayout.CENTER);

        JFrame janela = new JFrame(tituloJanela + " - " + area + " (id " + getDeviceId() + ")");
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fecharConexao();
            }
        });
        janela.setContentPane(painel);
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);

        // Envia logo o valor inicial ao servidor
        emitir(criarEvento((float) slider.getValor()));
    }
}
