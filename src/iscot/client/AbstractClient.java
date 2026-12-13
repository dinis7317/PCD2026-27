package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.event.Event;
import iscot.event.RegistrationEvent;
import iscot.event.ReceptionConfirmationMessage;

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

	public boolean iniciar() {
		if (!connect()) {
			return false;
		}
		aposRegisto();
		return true;
	}

	protected abstract void aposRegisto();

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

	public synchronized void send(Object obj) throws IOException {
		if (out == null) {
			throw new IOException("não está ligado ao servidor");
		}
		out.writeObject(obj);
		out.flush();
		out.reset();
	}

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

	private void aoReceber(Object obj) throws IOException {
		if (obj instanceof Event evento) {
			boolean ok = processarEvento(evento);
			send(new ReceptionConfirmationMessage(evento, deviceId, ok));
		} else {
			System.out.println(descricao() + " recebeu um objeto inesperado: " + obj);
		}
	}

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
