package dev.santiagosantofimio.duskholm.world;

public final class SilkProgress {

	public static final double STALL_DISTANCE = 0.12;
	public static final int MAX_LAUNCH_TICKS = 30;
	public static final int MAX_STALLED_TICKS = 8;
	private final int maxFlightTicks;
	private boolean launched;
	private int idleTicks;
	private int flownTicks;

	public SilkProgress(int maxFlightTicks) {
		this.maxFlightTicks = maxFlightTicks;
	}

	public boolean ended(double step) {
		if (step >= STALL_DISTANCE) {
			launched = true;
			idleTicks = 0;
		} else {
			idleTicks++;
		}
		if (!launched) {
			return idleTicks > MAX_LAUNCH_TICKS;
		}
		return ++flownTicks > maxFlightTicks || idleTicks > MAX_STALLED_TICKS;
	}
}
