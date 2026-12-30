package deus.painscale.mobs;

import deus.painscale.config.DifficultyConfig;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MobScalingPolicy {
	public record PlayerSample(double x, double z, int level) {
	}

	public static MobScaling forNearbyPlayers(List<PlayerSample> players, DifficultyConfig config) {
		return scalingFor(averageNearbyLevel(players, config.playerProximityRadius()), config);
	}

	public static MobScaling scalingFor(double averageLevel, DifficultyConfig config) {
		return new MobScaling(
			(int) averageLevel,
			config.attackMultiplierFor(averageLevel),
			config.healthMultiplierFor(averageLevel)
		);
	}

	public static double averageNearbyLevel(List<PlayerSample> players, double proximityRadius) {
		if (players == null || players.isEmpty()) {
			return 0.0;
		}
		if (players.size() == 1) {
			return players.get(0).level();
		}

		Set<PlayerSample> countedPlayers = new HashSet<>();
		for (PlayerSample player : players) {
			for (PlayerSample other : players) {
				if (player == other) continue;
				double dx = player.x() - other.x();
				double dz = player.z() - other.z();
				double distanceSquared = dx * dx + dz * dz;
				if (distanceSquared <= proximityRadius * proximityRadius) {
					countedPlayers.add(player);
					countedPlayers.add(other);
				}
			}
		}

		if (countedPlayers.isEmpty()) {
			countedPlayers.addAll(players);
		}

		int totalLevel = 0;
		for (PlayerSample player : countedPlayers) {
			totalLevel += player.level();
		}
		return (double) totalLevel / countedPlayers.size();
	}
}
