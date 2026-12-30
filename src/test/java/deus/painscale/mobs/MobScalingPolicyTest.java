package deus.painscale.mobs;

import deus.painscale.config.DifficultyConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MobScalingPolicyTest {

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
	void singlePlayerLevelIsUsedDirectly() {
		assertEquals(12.0, MobScalingPolicy.averageNearbyLevel(List.of(new MobScalingPolicy.PlayerSample(0, 0, 12)), 8), 0.0001);
	}

	@Test
	void nearbyPlayersAreAveragedAndDistantPlayersAreExcluded() {
		List<MobScalingPolicy.PlayerSample> players = List.of(
			new MobScalingPolicy.PlayerSample(0, 0, 10),
			new MobScalingPolicy.PlayerSample(2, 0, 20),
			new MobScalingPolicy.PlayerSample(100, 100, 100)
		);

		assertEquals(15.0, MobScalingPolicy.averageNearbyLevel(players, 8), 0.0001);
	}

	@Test
	void whenNoPlayersAreCloseAllPlayersAreAveraged() {
		List<MobScalingPolicy.PlayerSample> players = List.of(
			new MobScalingPolicy.PlayerSample(0, 0, 4),
			new MobScalingPolicy.PlayerSample(50, 0, 8)
		);

		assertEquals(6.0, MobScalingPolicy.averageNearbyLevel(players, 8), 0.0001);
	}

	@Test
	void policyBuildsScalingFromAverageLevelAndConfig() {
		MobScaling scaling = MobScalingPolicy.scalingFor(15, config());

		assertEquals(15, scaling.dfLevel());
		assertEquals(0.75, scaling.attackMultiplier(), 0.0001);
		assertEquals(1.0, scaling.healthMultiplier(), 0.0001);
	}

	@Test
	void scalingForNearbyPlayersUsesProximityRadiusFromConfig() {
		MobScaling scaling = MobScalingPolicy.forNearbyPlayers(List.of(
			new MobScalingPolicy.PlayerSample(0, 0, 10),
			new MobScalingPolicy.PlayerSample(14, 0, 20)
		), config());

		assertEquals(15, scaling.dfLevel());
	}
}
