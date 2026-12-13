package iscot.client;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.event.RegistrationEvent;

import javax.swing.JFrame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

// Código comum a sensores, decisores e atuadores: argumentos, ligação, registo e envio.
public abstract class AbstractClient {
    protected final String ip;
    protected final int port;
    protected final Areas area;
    protected final Type tipo;
    private final Type tipoDoDispositivo;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private int deviceId = -1;

    // Argumentos: { IP PORT AreaDispositivo TipoDispositivo }; sem argumentos usa localhost:8080.
    protected AbstractClient(String[] args, Areas defaultArea, Type tipoDoDispositivo) {
        this.ip = (args.length >= 1) ? args[0] : "127.0.0.1";
        this.port = (args.length >= 2) ? parsePort(args[1]) : 8080;
        this.area = (args.length >= 3) ? parseArea(args[2]) : defaultArea;
        this.tipo = (args.length >= 4) ? parseType(args[3]) : tipoDoDispositivo;
        this.tipoDoDispositivo = tipoDoDispositivo;
    }

    public boolean connect() {
        if (area == null || port <= 0) {
            System.err.println("Uso: { IP PORT Area Tipo } com Area em sala, quarto, cozinha, wc, jardim");
            return false;
        }
        if (tipo != tipoDoDispositivo && (tipo == Type.SENSOR || tipo == Type.DECIDER || tipo == Type.ACTUATOR)) {
            System.err.println(getClass().getSimpleName() + " é do tipo " + tipoDoDispositivo + ", não " + tipo);
            return false;
        }
        try {
            socket = new Socket(ip, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            // Tipo desconhecido segue como null: é o servidor que recusa a ligação.
            send(new RegistrationEvent(area, tipo));

            Object resposta = in.readObject();
            if (resposta instanceof Integer id && id > 0) {
                deviceId = id;
                System.out.println(nome() + " ligado ao servidor.");
                return true;
            }
            System.err.println("Ligação recusada pelo servidor.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao ligar ao servidor: " + e.getMessage());
        }
        fecharConexao();
        return false;
    }

    protected synchronized void send(Object obj) throws IOException {
        if (out == null) {
            throw new IOException("Não está ligado ao servidor.");
        }
        out.writeObject(obj);
        out.flush();
    }

    protected Object receber() throws IOException, ClassNotFoundException {
        return in.readObject();
    }

    public synchronized void fecharConexao() {
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Erro ao fechar a conexão: " + e.getMessage());
        }
        out = null;
    }

    // Fechar a janela fecha a ligação, para o servidor deixar de contar com este cliente.
    protected void fecharAoSair(JFrame janela) {
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fecharConexao();
            }
        });
    }

    public int getDeviceId() {
        return deviceId;
    }

    protected String nome() {
        return getClass().getSimpleName() + " " + deviceId;
    }

    // Aceita os nomes do enunciado (sala, quarto, cozinha, wc, jardim) e os do enum Areas.
    public static Areas parseArea(String texto) {
        switch (texto.trim().toLowerCase()) {
            case "sala": return Areas.LivingRoom;
            case "quarto": case "querto": return Areas.BedRoom;
            case "cozinha": return Areas.Kitchen;
            case "wc": return Areas.WC;
            case "jardim": return Areas.Garden;
        }
        for (Areas a : Areas.values()) {
            if (a.name().equalsIgnoreCase(texto.trim())) return a;
        }
        return null;
    }

    // Aceita os nomes do enum Type e sensor/decisor/atuador; desconhecido devolve null.
    public static Type parseType(String texto) {
        switch (texto.trim().toLowerCase()) {
            case "sensor": return Type.SENSOR;
            case "decisor": return Type.DECIDER;
            case "atuador": return Type.ACTUATOR;
        }
        for (Type t : Type.values()) {
            if (t.name().equalsIgnoreCase(texto.trim())) return t;
        }
        return null;
    }

    public static int parsePort(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
