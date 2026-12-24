package dev.santiagosantofimio.duskholm.entity;

public enum BossBarRange {
	CUSTODIAN(24.0, 6.0),
	MATRIARCH(32.0, 12.0),
	SOVEREIGN(40.0, 20.0),
	WEAVER(40.0, 20.0);

	private final double horizontal;
	private final double vertical;

	BossBarRange(double horizontal, double vertical) {
		this.horizontal = horizontal;
		this.vertical = vertical;
	}

	public boolean covers(double dx, double dy, double dz) {
		return Math.abs(dy) <= vertical && dx * dx + dz * dz <= horizontal * horizontal;
	}
}
