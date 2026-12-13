package iscot.client;

import iscot.enums.Areas;

/**
 * Lê os argumentos de um cliente: IP PORT AreaDispositivo TipoDispositivo.
 * Sem argumentos usa 127.0.0.1, 8080 e a área por omissão (dá jeito para correr no IntelliJ).
 */
public final class ArgumentosCliente {

	public static final String IP_POR_OMISSAO = "127.0.0.1";
	public static final int PORTO_POR_OMISSAO = 8080;

	public final String ip;
	public final int porto;
	public final Areas area;

	private ArgumentosCliente(String ip, int porto, Areas area) {
		this.ip = ip;
		this.porto = porto;
		this.area = area;
	}

	/**
	 * @param areaPorOmissao área usada quando não há argumentos
	 * @param tipoDaClasse   tipo do programa que está a arrancar (ex.: "Light"); se os argumentos
	 *                       trouxerem outro TipoDispositivo dá erro. null = não verificar.
	 * @return os argumentos lidos, ou null se forem inválidos (o erro já foi escrito na consola)
	 */
	public static ArgumentosCliente ler(String[] args, Areas areaPorOmissao, String tipoDaClasse) {
		if (args.length == 0) {
			return new ArgumentosCliente(IP_POR_OMISSAO, PORTO_POR_OMISSAO, areaPorOmissao);
		}
		if (args.length != 3 && args.length != 4) {
			System.err.println("Uso: IP PORT AreaDispositivo TipoDispositivo   (ex.: 127.0.0.1 8080 sala Light)");
			return null;
		}

		int porto;
		try {
			porto = Integer.parseInt(args[1]);
		} catch (NumberFormatException e) {
			System.err.println("Porto inválido: " + args[1]);
			return null;
		}

		Areas area = lerArea(args[2]);
		if (area == null) {
			System.err.println("Área inválida: " + args[2] + " (valores possíveis: sala, quarto, cozinha, wc, jardim)");
			return null;
		}

		if (args.length == 4 && tipoDaClasse != null && !tipoDaClasse.equalsIgnoreCase(args[3])) {
			System.err.println("Este programa é do tipo " + tipoDaClasse + ", não " + args[3]
					+ ". Para escolher o tipo usa: java iscot.Iscot IP PORT AreaDispositivo TipoDispositivo");
			return null;
		}

		return new ArgumentosCliente(args[0], porto, area);
	}

	/**
	 * Converte o nome de uma área em português (sala, quarto, cozinha, wc, jardim) ou o nome
	 * do enum (ex.: LivingRoom). Devolve null se não existir.
	 */
	public static Areas lerArea(String texto) {
		if (texto == null) {
			return null;
		}
		return switch (texto.trim().toLowerCase()) {
			case "sala", "livingroom" -> Areas.LivingRoom;
			case "quarto", "querto", "bedroom" -> Areas.BedRoom;
			case "cozinha", "kitchen" -> Areas.Kitchen;
			case "wc" -> Areas.WC;
			case "jardim", "garden" -> Areas.Garden;
			default -> null;
		};
	}
}
