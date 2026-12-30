package deus.painscale.newsystem;

import deus.painscale.config.DifficultyConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DifficultyProfileTest {

	private DifficultyConfig config(int pointsPerDay, int pointsPerHit) {
		return new DifficultyConfig(
			0.05, 0.05,
			1.00, 0.05,
			true, true,
			10, 3.0,
			pointsPerHit, pointsPerDay,
			8, true
		);
	}

	@Test
	void intentEventsProgressionThroughFactorsAndGlobalLevel() {
		DifficultyProfile profile = new DifficultyProfile(config(20, 1));

		for (int i = 0; i < 5; i++) {
			profile.onDaySurvived();
		}

		assertTrue(profile.survivalLevel() > 1);
		assertTrue(profile.globalLevel() > 1);

		for (int i = 0; i < 150; i++) {
			profile.onMeleeHit();
		}

		assertTrue(profile.meleeLevel() > 1);
		assertTrue(profile.attackLevel() > 1);
	}

	@Test
	void monsterKillsAdvanceGlobalDifficultyWithoutChangingMeleeProgress() {
		DifficultyProfile profile = new DifficultyProfile(config(20, 1));
		int meleePointsBefore = profile.meleePoints();

		profile.onMonsterKilled();

		assertEquals(meleePointsBefore, profile.meleePoints());
		assertTrue(profile.globalPoints() > 1 || profile.globalLevel() > 1);
	}

	@Test
	void pointsAreClampedAtMaximumLevelAndPoints() {
		DifficultyProfile profile = new DifficultyProfile(config(20, 1_000_000));

		profile.onMeleeHit();

		assertEquals(DifficultyProfile.MAX_LEVEL, profile.meleeLevel());
		assertEquals(50, profile.meleePoints());
		assertTrue(profile.globalLevel() <= DifficultyProfile.MAX_LEVEL);
		assertTrue(profile.globalPoints() <= 100);
	}

	@Test
	void snapshotRestoresAllFactorState() {
		DifficultyProfile original = new DifficultyProfile(config(20, 7));
		original.onDaySurvived();
		original.onDaySurvived();
		original.onMeleeHit();
		original.onMonsterKilled();

		DifficultyProfile.Snapshot snapshot = original.snapshot();
		DifficultyProfile restored = new DifficultyProfile(config(20, 7));
		restored.restore(snapshot);

		assertEquals(snapshot, restored.snapshot());
		assertEquals(original.globalLevel(), restored.globalLevel());
		assertEquals(original.globalPoints(), restored.globalPoints());
	}

	@Test
	void disposedProfileReleasesItsProgressionAndIgnoresEvents() {
		DifficultyProfile profile = new DifficultyProfile(config(20, 1));
		profile.onMeleeHit();
		DifficultyProfile.Snapshot beforeDispose = profile.snapshot();

		profile.dispose();
		profile.onMeleeHit();
		profile.onDaySurvived();
		profile.onMonsterKilled();

		assertTrue(profile.isDisposed());
		assertEquals(beforeDispose, profile.snapshot());
	}
}
