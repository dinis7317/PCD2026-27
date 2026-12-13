package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.DeviceType;
import iscot.enums.Type;
import iscot.event.Event;
import iscot.event.ReceptionConfirmationMessage;
import iscot.event.RegistrationEvent;
import iscot.event.highlevelorder.HighLevelOrderEvent;
import iscot.event.sensor.SensorEvent;


public class ClientHandler extends Thread {
	private final Socket socket;
	private final IscotServer server;

	private ObjectInputStream in;
	private ObjectOutputStream out;

	private int deviceId = -1;
	private DeviceType tipoDispositivo;
	private Type tipoCliente;
	private Areas area;

	public ClientHandler(Socket socket, IscotServer server) {
		this.socket = socket;
		this.server = server;
	}

	@Override
	public void run() {
		try {
			doConnections();
			if (!registar()) {
				return;
			}
			escutarCliente();
		} catch (IOException | ClassNotFoundException e) {
			if (estaRegistado()) {
				System.out.println("Cliente " + descricao() + " desligou.");
			} else {
				System.out.println("Ligação de " + endereco() + " terminou antes do registo: " + e.getMessage());
			}
		} finally {
			if (estaRegistado()) {
				server.getTopicManager().cancelarSubscricoes(this);
				server.unregisterClient(this);
			}
			try {
				socket.close();
			} catch (IOException e) {
				System.out.println("Erro ao fechar a ligação de " + endereco() + ": " + e.getMessage());
			}
		}
	}

	private void doConnections() throws IOException {
		out = new ObjectOutputStream(socket.getOutputStream());
		out.flush();
		in = new ObjectInputStream(socket.getInputStream());
	}

	private boolean registar() throws IOException, ClassNotFoundException {
		Object primeiro = in.readObject();

		if (!(primeiro instanceof RegistrationEvent reg)) {
			return recusar("a primeira mensagem não é um RegistrationEvent (" + primeiro + ")");
		}
		if (reg.getArea() == null) {
			return recusar("área em falta");
		}
		DeviceType tipo = DeviceType.fromNome(reg.getTipoDispositivo());
		if (tipo == null) {
			return recusar("o tipo de dispositivo '" + reg.getTipoDispositivo() + "' não existe");
		}

		tipoDispositivo = tipo;
		tipoCliente = tipo.getType();
		area = reg.getArea();
		deviceId = server.gerarDeviceId();

		send(deviceId);
		server.registerClient(this);
		System.out.println("Registado: " + descricao());
		server.getTopicManager().subscrever(this);
		return true;
	}

	private boolean recusar(String motivo) throws IOException {
		send(-1);
		System.out.println("Ligação de " + endereco() + " recusada: " + motivo);
		return false;
	}

	private void escutarCliente() throws IOException, ClassNotFoundException {
		while (true) {
			Object recebido = in.readObject();

			if (recebido instanceof ReceptionConfirmationMessage confirmacao) {
				server.getTopicManager().confirmar(this, confirmacao);
			} else if (recebido instanceof Event evento && podePublicar(evento)) {
				System.out.println("[" + descricao() + "] publicou: " + evento);
				server.getTopicManager().publicar(evento);
			} else {
				System.out.println("[" + descricao() + "] mensagem recusada: " + recebido);
			}
		}
	}

	private boolean podePublicar(Event evento) {
		if (evento.getArea() != area) {
			return false;
		}
		return switch (tipoCliente) {
			case SENSOR -> evento instanceof SensorEvent;
			case DECIDER -> evento instanceof HighLevelOrderEvent;
			default -> false;
		};
	}

	public boolean enviar(Event evento) {
		try {
			send(evento);
			return true;
		} catch (IOException e) {
			System.out.println("Não foi possível enviar a " + descricao() + ": " + e.getMessage());
			return false;
		}
	}



	public synchronized void send(Object o) throws IOException {
		out.writeObject(o);
		out.flush();
		out.reset();
	}

	private boolean estaRegistado() {
		return deviceId > 0;
	}

	private String endereco() {
		return String.valueOf(socket.getRemoteSocketAddress());
	}

	public String descricao() {
		return tipoDispositivo + "#" + deviceId + " (" + tipoCliente + ", " + area + ")";
	}

	public int getDeviceId() {
		return deviceId;
	}

	public DeviceType getTipoDispositivo() {
		return tipoDispositivo;
	}

	public Type getTipoCliente() {
		return tipoCliente;
	}

	public Areas getArea() {
		return area;
	}
}
