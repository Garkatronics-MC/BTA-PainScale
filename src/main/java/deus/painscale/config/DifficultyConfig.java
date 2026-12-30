package deus.painscale.config;

import turniplabs.halplibe.util.TomlConfigHandler;

public record DifficultyConfig(
	double attackBaseMultiplier,
	double attackMultiplierPerLevel,
	double healthBaseMultiplier,
	double healthMultiplierPerLevel,
	boolean scaleMonsterHealth,
	boolean scaleMonsterStrength,
	double pointsBasePerMonster,
	double pointsPerLevelMultiplierPerMonster,
	int pointsPerMeleeHit,
	int pointsPerDaySurvived,
	int playerProximityRadius,
	boolean enableArmoredSkeletons
) {
	public static DifficultyConfig fromToml(TomlConfigHandler cfg) {
		return new DifficultyConfig(
			cfg.getDouble("Enemies.base_attack_multiplier"),
			cfg.getDouble("Enemies.attack_multiplier_per_level"),
			cfg.getDouble("Enemies.base_health_multiplier"),
			cfg.getDouble("Enemies.health_multiplier_per_level"),
			cfg.getBoolean("Enemies.scale_monster_health"),
			cfg.getBoolean("Enemies.scale_monster_strength"),
			cfg.getDouble("Points.base_points_per_monster"),
			cfg.getDouble("Points.points_per_level_multiplier_per_monster"),
			cfg.getInt("Points.points_gained_per_monster_hit"),
			cfg.getInt("Points.points_per_day_survived_per_level"),
			cfg.getInt("Multiplayer.player_proximity_radius"),
			cfg.getBoolean("Enemies.enable_armored_skeletons")
		);
	}

	public double attackMultiplierFor(double level) {
		return Math.max(attackBaseMultiplier, attackMultiplierPerLevel * level);
	}

	public double healthMultiplierFor(double level) {
		return Math.max(healthBaseMultiplier, healthMultiplierPerLevel * level);
	}

	public int pointsForDay() {
		return pointsPerDaySurvived;
	}

	public int pointsForMeleeHit() {
		return pointsPerMeleeHit;
	}

	public int pointsForMonsterKill(int level) {
		return (int) Math.max(pointsBasePerMonster, pointsPerLevelMultiplierPerMonster * level);
	}
}
