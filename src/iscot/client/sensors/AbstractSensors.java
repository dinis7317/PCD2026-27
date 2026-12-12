package iscot.client.sensors;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.RegistrationEvent;
import iscot.event.sensor.SensorEvent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.Socket;

public abstract class AbstractSensors{
    protected final String ip;
    protected final int port;
    protected final Areas area;
    protected final Type tipo;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private int deviceId;

    protected AbstractSensors(String ip, int port, Areas area) {
        this.ip = ip;
        this.port = port;
        this.area = area;
        this.tipo = Type.SENSOR;
        this.deviceId = -1;
    }

    protected AbstractSensors(String[] args, Areas defaultArea) {
        this(
                (args.length >= 2) ? args[0] : "127.0.0.1",
                (args.length >= 2) ? Integer.parseInt(args[1]) : 8080,
                (args.length >= 3) ? Areas.valueOf(args[2]) : defaultArea
        );
    }

    public boolean connect() throws IOException {
        try {
            socket = new Socket(ip, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            out.writeObject(new RegistrationEvent(area, tipo));
            out.flush();

            int id =(int) in.readObject();
            if (id == -1) {
                System.err.println("Error a conectar ao servidor: ID inválido recebido.");
                socket.close();
                return false;
            }else{
                this.deviceId = id;
                System.out.println("Conectado ao servidor com sucesso. ID do dispositivo: " + deviceId);
                return true;
            }


        } catch (IOException e) {
            throw new IOException("Erro ao conectar ao servidor: " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized void emitir(SensorEvent evento) throws IOException {
        if (out == null){
            throw new IOException("Não está conectado ao servidor.");
        }
        try {
            out.writeObject(evento);
            out.flush();
            System.out.println("Emitido ao servidor com sucesso.");
        }catch (IOException e){
            throw new IOException("Erro ao enviar evento: " + e.getMessage(), e);
        }
    }

    public void fecharConexao() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();

            System.out.println("Conexão fechada com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao fechar a conexão: " + e.getMessage());
        }
    }

    // 1. Cada sensor filho só diz QUE evento cria com o valor do slider:
    protected abstract SensorEvent criarEvento(float valor);

    // 2. O AbstractSensors constrói o slider + JFrame igual para todos os sensores:
    protected void iniciarGUI(String tituloJanela, String icone, String nome, String unidade,
                              double minimo, double maximo, double passo, double valorInicial) throws IOException {

        SensorControl slider = new SensorControl(icone, nome + " - " + area, unidade,
                minimo, maximo, passo, valorInicial,
                valor -> {
                    try {
                        emitir(criarEvento((float) valor));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(slider, BorderLayout.CENTER);

        JFrame janela = new JFrame(tituloJanela + " - " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.addWindowListener(new WindowAdapter() {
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

    protected void inicialArgs(String[] args) throws IOException {
        String ip = (args.length >= 2) ? args[0] : "127.0.0.1";
        int port = (args.length >= 2) ? Integer.parseInt(args[1]) : 8080;
        Areas area = (args.length >= 3) ? Areas.valueOf(args[2]) : Areas.LivingRoom;
    }
}
