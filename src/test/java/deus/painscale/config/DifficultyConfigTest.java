package deus.painscale.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DifficultyConfigTest {

	private DifficultyConfig config() {
		return new DifficultyConfig(
			0.05, 0.05,
			1.00, 0.05,
			true, true,
			10, 3.0,
			1, 20,
			8, true
		);
	}

	@Test
	void attackMultiplierUsesBaseUntilPerLevelScalingCatchesUp() {
		DifficultyConfig config = config();

		assertEquals(0.05, config.attackMultiplierFor(0), 0.0001);
		assertEquals(0.20, config.attackMultiplierFor(4), 0.0001);
		assertEquals(0.50, config.attackMultiplierFor(10), 0.0001);
	}

	@Test
	void healthMultiplierUsesBaseUntilPerLevelScalingCatchesUp() {
		DifficultyConfig config = config();

		assertEquals(1.00, config.healthMultiplierFor(0), 0.0001);
		assertEquals(1.00, config.healthMultiplierFor(10), 0.0001);
		assertEquals(1.50, config.healthMultiplierFor(30), 0.0001);
	}

	@Test
	void pointQueriesUseConfiguredValues() {
		DifficultyConfig config = config();

		assertEquals(20, config.pointsForDay());
		assertEquals(1, config.pointsForMeleeHit());
		assertEquals(10, config.pointsForMonsterKill(1));
		assertEquals(30, config.pointsForMonsterKill(10));
	}
}
