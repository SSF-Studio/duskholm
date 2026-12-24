import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.santiagosantofimio.duskholm.entity.BossBarRange;
import org.junit.jupiter.api.Test;

class BossBarRangeTest {

	@Test
	void coversTheCustodianChamber() {
		assertTrue(BossBarRange.CUSTODIAN.covers(0, 0, 0));
		assertTrue(BossBarRange.CUSTODIAN.covers(14, 3.2, 10));
		assertTrue(BossBarRange.CUSTODIAN.covers(-24, -6, 0));
	}

	@Test
	void ignoresPlayersOnTheCryptRoof() {
		assertFalse(BossBarRange.CUSTODIAN.covers(0, 7, 0));
	}

	@Test
	void ignoresPlayersOnTheIslandsAboveTheCrypt() {
		assertFalse(BossBarRange.CUSTODIAN.covers(0, 14, 0));
		assertFalse(BossBarRange.CUSTODIAN.covers(3, 60, 3));
	}

	@Test
	void coversTheMatriarchSwampButNotTheNextOne() {
		assertTrue(BossBarRange.MATRIARCH.covers(22, -12, 22));
		assertFalse(BossBarRange.MATRIARCH.covers(24, 0, 24));
		assertFalse(BossBarRange.MATRIARCH.covers(0, 13, 0));
	}

	@Test
	void coversTheFortressButNotTheHorizon() {
		assertTrue(BossBarRange.SOVEREIGN.covers(10, 12, 10));
		assertTrue(BossBarRange.SOVEREIGN.covers(0, -20, 40));
		assertFalse(BossBarRange.SOVEREIGN.covers(30, 0, 30));
		assertFalse(BossBarRange.SOVEREIGN.covers(0, 21, 0));
	}

	@Test
	void coversTheWeaverArenaButNotTheNextIsland() {
		assertTrue(BossBarRange.WEAVER.covers(25, 6, 25));
		assertFalse(BossBarRange.WEAVER.covers(0, 0, 41));
	}

	@Test
	void ignoresEveryBossAtTrackingDistance() {
		for (BossBarRange range : BossBarRange.values()) {
			assertFalse(range.covers(100, 0, 0));
			assertFalse(range.covers(0, 0, -160));
		}
	}
}
