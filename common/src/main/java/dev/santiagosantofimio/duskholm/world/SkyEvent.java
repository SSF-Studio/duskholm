package dev.santiagosantofimio.duskholm.world;

public enum SkyEvent {

	NONE("quiet"),
	STARFALL("starfall"),
	ECLIPSE("eclipse");

	private final String key;

	SkyEvent(String key) {
		this.key = key;
	}

	public String key() {
		return key;
	}

	public static SkyEvent byIndex(int index) {
		return index >= 0 && index < values().length ? values()[index] : NONE;
	}
}
