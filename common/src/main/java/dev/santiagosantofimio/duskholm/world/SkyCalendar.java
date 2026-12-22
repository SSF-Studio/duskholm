package dev.santiagosantofimio.duskholm.world;

import java.util.function.IntUnaryOperator;

public final class SkyCalendar {

	private SkyEvent event;
	private boolean active;
	private int ticksLeft;

	public SkyCalendar() {
		this(SkyEvent.NONE, false, 0);
	}

	public SkyCalendar(SkyEvent event, boolean active, int ticksLeft) {
		this.event = event;
		this.active = active && event != SkyEvent.NONE;
		this.ticksLeft = Math.max(0, ticksLeft);
	}

	public SkyEvent event() {
		return event;
	}

	public boolean isActive() {
		return active;
	}

	public int ticksLeft() {
		return ticksLeft;
	}

	public int minutesLeft() {
		return (ticksLeft + 1199) / 1200;
	}

	public boolean tick(Rules rules, IntUnaryOperator random) {
		if (!active && event != SkyEvent.NONE && rules.weight(event) == 0) {
			plan(rules, random);
			return false;
		}
		if (ticksLeft > 0) {
			ticksLeft--;
			return false;
		}
		if (active || event == SkyEvent.NONE) {
			boolean finished = active;
			plan(rules, random);
			return finished;
		}
		begin(event, rules);
		return true;
	}

	public void begin(SkyEvent chosen, Rules rules) {
		event = chosen;
		active = chosen != SkyEvent.NONE;
		ticksLeft = active ? rules.duration(chosen) : 0;
	}

	public void plan(Rules rules, IntUnaryOperator random) {
		active = false;
		int starfall = rules.weight(SkyEvent.STARFALL);
		int total = starfall + rules.weight(SkyEvent.ECLIPSE);
		if (total == 0) {
			event = SkyEvent.NONE;
		} else {
			event = random.applyAsInt(total) < starfall ? SkyEvent.STARFALL : SkyEvent.ECLIPSE;
		}
		int spread = Math.max(0, rules.maxWait() - rules.minWait());
		ticksLeft = rules.minWait() + random.applyAsInt(spread + 1);
	}

	public interface Rules {

		int minWait();

		int maxWait();

		int weight(SkyEvent event);

		int duration(SkyEvent event);
	}
}
