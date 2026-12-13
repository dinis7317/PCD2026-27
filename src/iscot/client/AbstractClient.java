package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.RegistrationEvent;
import iscot.event.ReceptionConfirmationMessage;

/**
 * Base de todos os clientes (sensores, decisores e atuadores): liga-se ao servidor, regista-se
 * com a área e o tipo de dispositivo e guarda o id único que o servidor lhe atribui.
 */
public abstract class AbstractClient {

	protected final String ip;
	protected final int port;
	protected final Areas area;
	protected final String tipoDispositivo;

	private Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;
	private int deviceId = -1;

	protected AbstractClient(String ip, int port, Areas area, String tipoDispositivo) {
		this.ip = ip;
		this.port = port;
		this.area = area;
		this.tipoDispositivo = tipoDispositivo;
	}

	/** Liga-se e regista-se; se o servidor aceitar, arranca o resto do cliente (janela, escuta...). */
	public boolean iniciar() {
		if (!connect()) {
			return false;
		}
		aposRegisto();
		return true;
	}

	/** O que cada tipo de cliente faz depois de o servidor aceitar o registo. */
	protected abstract void aposRegisto();

	/** Abre a ligação e envia o RegistrationEvent. Devolve false se não ligar ou se for recusado. */
	public boolean connect() {
		try {
			socket = new Socket(ip, port);
			out = new ObjectOutputStream(socket.getOutputStream());
			out.flush();
			in = new ObjectInputStream(socket.getInputStream());

			send(new RegistrationEvent(area, tipoDispositivo));

			Object resposta = in.readObject();
			if (!(resposta instanceof Integer id) || id < 0) {
				System.err.println(tipoDispositivo + " em " + area + ": ligação recusada pelo servidor.");
				fecharConexao();
				return false;
			}
			deviceId = id;
			System.out.println(descricao() + ": registado no servidor " + ip + ":" + port);
			return true;
		} catch (IOException | ClassNotFoundException e) {
			System.err.println(tipoDispositivo + " em " + area + ": não foi possível ligar a " + ip + ":" + port
					+ " (" + e.getMessage() + ")");
			fecharConexao();
			return false;
		}
	}

	/** Envia um objeto ao servidor. synchronized: a GUI e a thread de escuta podem enviar ao mesmo tempo. */
	public synchronized void send(Object obj) throws IOException {
		if (out == null) {
			throw new IOException("não está ligado ao servidor");
		}
		out.writeObject(obj);
		out.flush();
		out.reset(); // esquece os objetos já enviados (senão o stream guarda-os todos em memória)
	}

	/**
	 * Arranca a thread que fica a ouvir o servidor (decisores e atuadores). Mantém o cliente vivo
	 * e deteta quando o servidor se desliga.
	 */
	protected void iniciarEscuta() {
		new Thread(() -> {
			try {
				while (true) {
					aoReceber(in.readObject());
				}
			} catch (IOException | ClassNotFoundException e) {
				System.out.println(descricao() + ": ligação ao servidor terminada.");
			} finally {
				fecharConexao();
			}
		}, "escuta-" + tipoDispositivo + "-" + deviceId).start();
	}

	/**
	 * Chamado na thread de escuta por cada objeto que chega do servidor. Depois de tratar um
	 * evento, confirma ao servidor que o consumiu (é isto que faz andar o latch do tópico).
	 */
	private void aoReceber(Object obj) throws IOException {
		if (obj instanceof Event evento) {
			boolean ok = processarEvento(evento);
			send(new ReceptionConfirmationMessage(evento, deviceId, ok));
		} else {
			System.out.println(descricao() + " recebeu um objeto inesperado: " + obj);
		}
	}

	/**
	 * Trata um evento enviado pelo servidor e diz se correu bem. Por omissão só o mostra;
	 * decisores e atuadores redefinem.
	 */
	protected boolean processarEvento(Event evento) {
		System.out.println(descricao() + " recebeu: " + evento);
		return true;
	}

	public void fecharConexao() {
		try {
			if (socket != null) {
				socket.close();
			}
		} catch (IOException e) {
			System.err.println(descricao() + ": erro ao fechar a ligação: " + e.getMessage());
		}
	}

	public int getDeviceId() {
		return deviceId;
	}

	public Areas getArea() {
		return area;
	}

	public String getTipoDispositivo() {
		return tipoDispositivo;
	}

	public String descricao() {
		return tipoDispositivo + "#" + deviceId + " (" + area + ")";
	}
}
