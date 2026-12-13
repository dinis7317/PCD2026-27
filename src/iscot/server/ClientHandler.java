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


/**
 * Thread dedicada a um cliente: faz o registo e depois fica a ouvir o que o cliente envia
 * até ele se desligar.
 */
public class ClientHandler extends Thread {
	private final Socket socket;
	private final IscotServer server;

	private ObjectInputStream in;
	private ObjectOutputStream out;

	private int deviceId = -1; // só é atribuído quando o registo é aceite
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

	/**
	 * Lê o RegistrationEvent e valida a área e o tipo de dispositivo.
	 * Se for válido responde com o id único do dispositivo; senão responde -1 (ligação recusada).
	 */
	private boolean registar() throws IOException, ClassNotFoundException {
		Object primeiro = in.readObject(); // bloqueia só esta thread até o cliente enviar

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

		send(deviceId); // o cliente fica a saber o seu id único
		server.registerClient(this);
		System.out.println("Registado: " + descricao());
		server.getTopicManager().subscrever(this); // só depois de enviar o id, para nenhum evento chegar antes dele
		return true;
	}

	private boolean recusar(String motivo) throws IOException {
		send(-1);
		System.out.println("Ligação de " + endereco() + " recusada: " + motivo);
		return false;
	}

	/**
	 * Fica a ler o que o cliente envia. Termina com exceção quando o cliente fecha a ligação.
	 * Só aceita os eventos que este cliente pode publicar e as confirmações de consumo.
	 */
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

	/**
	 * Regras do enunciado: os sensores só publicam eventos Sensor, os decisores só publicam
	 * ordens de alto nível e os atuadores não publicam. Cada cliente só publica da sua área.
	 */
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

	/** Envia um evento a este cliente. Devolve false se a ligação já caiu. */
	public boolean enviar(Event evento) {
		try {
			send(evento);
			return true;
		} catch (IOException e) {
			System.out.println("Não foi possível enviar a " + descricao() + ": " + e.getMessage());
			return false;
		}
	}



	// synchronized: várias threads do servidor vão poder escrever para este cliente
	public synchronized void send(Object o) throws IOException {
		out.writeObject(o);
		out.flush();
		out.reset(); // esquece os objetos já enviados (senão o stream guarda-os todos em memória)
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
