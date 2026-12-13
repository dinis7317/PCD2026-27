package iscot.event;

import java.io.Serializable;

import iscot.enums.Areas;
import iscot.enums.Type;

public abstract class Event implements Serializable {

	private final Areas area;
	private int id = -1;

	public Event(Areas area) {
		this.area = area;
	}

	public Areas getArea() {
		return area;
	}

	public int getId() {
		return id;
	}

	public void atribuirId(int id) {
		this.id = id;
	}

	public abstract Type getType();

	@Override
	public String toString() {
		return "Event {area=" + area + ", topico=" + getType() + "}";
	}
}