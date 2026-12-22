import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.santiagosantofimio.duskholm.world.SkyCalendar;
import dev.santiagosantofimio.duskholm.world.SkyEvent;
import org.junit.jupiter.api.Test;

class SkyCalendarTest {

	private static final class Settings implements SkyCalendar.Rules {

		private final int starfall;
		private final int eclipse;

		private Settings(int starfall, int eclipse) {
			this.starfall = starfall;
			this.eclipse = eclipse;
		}

		@Override
		public int minWait() {
			return 100;
		}

		@Override
		public int maxWait() {
			return 200;
		}

		@Override
		public int weight(SkyEvent event) {
			return event == SkyEvent.STARFALL ? starfall : event == SkyEvent.ECLIPSE ? eclipse : 0;
		}

		@Override
		public int duration(SkyEvent event) {
			return 40;
		}
	}

	@Test
	void plansTheFirstEventAndRunsIt() {
		SkyCalendar sky = new SkyCalendar();
		Settings rules = new Settings(3, 1);
		assertFalse(sky.tick(rules, bound -> 0));
		assertEquals(SkyEvent.STARFALL, sky.event());
		assertFalse(sky.isActive());
		assertEquals(100, sky.ticksLeft());
		for (int i = 0; i < 100; i++) {
			assertFalse(sky.tick(rules, bound -> 0));
		}
		assertTrue(sky.tick(rules, bound -> 0));
		assertTrue(sky.isActive());
		for (int i = 0; i < 40; i++) {
			assertFalse(sky.tick(rules, bound -> 0));
		}
		assertTrue(sky.tick(rules, bound -> bound - 1));
		assertFalse(sky.isActive());
		assertEquals(SkyEvent.ECLIPSE, sky.event());
		assertEquals(200, sky.ticksLeft());
	}

	@Test
	void aZeroWeightNeverHappens() {
		SkyCalendar sky = new SkyCalendar();
		sky.plan(new Settings(0, 1), bound -> 0);
		assertEquals(SkyEvent.ECLIPSE, sky.event());
		sky.plan(new Settings(1, 0), bound -> bound - 1);
		assertEquals(SkyEvent.STARFALL, sky.event());
	}

	@Test
	void noEventsWhenEverythingIsOff() {
		SkyCalendar sky = new SkyCalendar();
		Settings off = new Settings(0, 0);
		for (int i = 0; i < 1000; i++) {
			assertFalse(sky.tick(off, bound -> 0));
			assertEquals(SkyEvent.NONE, sky.event());
		}
	}

	@Test
	void turningAnEventOffReplansTheWait() {
		SkyCalendar sky = new SkyCalendar(SkyEvent.ECLIPSE, false, 50);
		sky.tick(new Settings(1, 0), bound -> 0);
		assertEquals(SkyEvent.STARFALL, sky.event());
		assertFalse(sky.isActive());
	}

	@Test
	void minutesRoundUp() {
		assertEquals(1, new SkyCalendar(SkyEvent.STARFALL, false, 1).minutesLeft());
		assertEquals(2, new SkyCalendar(SkyEvent.STARFALL, false, 1201).minutesLeft());
	}
}
