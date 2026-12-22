import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.santiagosantofimio.duskholm.world.SilkLine;
import dev.santiagosantofimio.duskholm.world.SilkProgress;
import org.junit.jupiter.api.Test;

class SilkLineTest {

	@Test
	void pullKeepsDirectionAndSpeed() {
		double[] motion = SilkLine.pull(12.0, 9.0, 0.0);
		assertEquals(SilkLine.SPEED, Math.hypot(motion[0], motion[1]), 1.0E-9);
		assertEquals(12.0 / 9.0, motion[0] / motion[1], 1.0E-9);
	}

	@Test
	void pullNeverOvershootsTheAnchor() {
		assertArrayEquals(new double[] {0.0, 0.5, 0.0}, SilkLine.pull(0.0, 0.5, 0.0), 1.0E-9);
		assertArrayEquals(new double[] {0.0, 0.0, 0.0}, SilkLine.pull(0.0, 0.0, 0.0), 1.0E-9);
	}

	@Test
	void everyRangeArrivesBeforeTheDeadline() {
		for (double distance = 2.0; distance <= 48.0; distance += 0.5) {
			double left = distance;
			int ticks = 0;
			while (!SilkLine.arrived(left, 0.0, 0.0, true)) {
				left -= SilkLine.pull(left, 0.0, 0.0)[0];
				ticks++;
			}
			assertTrue(ticks < SilkLine.maxTicks(distance), "distance " + distance);
		}
	}

	@Test
	void releaseLiftsOverTheEdge() {
		assertEquals(SilkLine.RELEASE_LIFT, SilkLine.release(1.0, 1.0, SilkLine.RELEASE_LIFT)[1]);
		assertEquals(SilkLine.RELEASE_LIFT, SilkLine.release(0.0, 0.0, SilkLine.RELEASE_LIFT)[1]);
	}

	@Test
	void slowClientsKeepTheirHook() {
		SilkProgress progress = new SilkProgress(20);
		for (int tick = 0; tick < 25; tick++) {
			assertFalse(progress.ended(0.0), "tick " + tick);
		}
		for (int tick = 0; tick < 20; tick++) {
			assertFalse(progress.ended(1.0), "tick " + tick);
		}
		assertTrue(progress.ended(1.0));
	}

	@Test
	void hookLetsGoWhenThePlayerIsBlocked() {
		SilkProgress progress = new SilkProgress(40);
		progress.ended(1.0);
		for (int tick = 0; tick < SilkProgress.MAX_STALLED_TICKS; tick++) {
			assertFalse(progress.ended(0.0));
		}
		assertTrue(progress.ended(0.0));
	}
}
