package dev.santiagosantofimio.duskholm.world;

public final class SilkLine {

	public static final double SPEED = 1.15;
	public static final double ARRIVAL_DISTANCE = 1.7;
	public static final double RELEASE_LIFT = 0.48;
	public static final double LANDING_DISTANCE = 0.9;
	public static final double LANDING_LIFT = 0.2;
	private static final double RELEASE_DRIFT = 0.35;
	private static final int GRACE_TICKS = 12;

	private SilkLine() {
	}

	public static boolean arrived(double dx, double dy, double dz, boolean landing) {
		double reach = landing ? LANDING_DISTANCE : ARRIVAL_DISTANCE;
		return dx * dx + dy * dy + dz * dz <= reach * reach;
	}

	public static double[] pull(double dx, double dy, double dz) {
		double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (length < 1.0E-6) {
			return new double[] {0.0, 0.0, 0.0};
		}
		double scale = Math.min(SPEED, length) / length;
		return new double[] {dx * scale, dy * scale, dz * scale};
	}

	public static double[] release(double dx, double dz, double lift) {
		double length = Math.sqrt(dx * dx + dz * dz);
		if (length < 1.0E-6) {
			return new double[] {0.0, lift, 0.0};
		}
		return new double[] {dx / length * RELEASE_DRIFT, lift, dz / length * RELEASE_DRIFT};
	}

	public static int maxTicks(double distance) {
		return (int) Math.ceil(distance / SPEED) + GRACE_TICKS;
	}
}
