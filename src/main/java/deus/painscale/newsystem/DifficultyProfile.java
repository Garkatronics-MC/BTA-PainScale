package deus.painscale.newsystem;

import deus.painscale.config.DifficultyConfig;

public class DifficultyProfile {
	public static final int MAX_LEVEL = 100;
	private static final int DIRECT_MAX_POINTS = 50;
	private static final int COMPOSITE_MAX_POINTS = 100;

	private final DifficultyConfig config;
	private final FactorState melee = new FactorState(MAX_LEVEL, DIRECT_MAX_POINTS, 1, 1);
	private final FactorState distance = new FactorState(MAX_LEVEL, DIRECT_MAX_POINTS, 1, 1);
	private final FactorState survival = new FactorState(MAX_LEVEL, DIRECT_MAX_POINTS, 1, 1);
	private final FactorState attack = new FactorState(MAX_LEVEL, COMPOSITE_MAX_POINTS, 1, 1);
	private final FactorState global = new FactorState(MAX_LEVEL, COMPOSITE_MAX_POINTS, 1, 1);
	private int globalBonusPoints = 0;
	private boolean disposed = false;

	public DifficultyProfile(DifficultyConfig config) {
		this.config = config;
	}

	public void onMeleeHit() {
		if (disposed) return;
		melee.addPoints(config.pointsForMeleeHit());
		recompute();
	}

	public void onDaySurvived() {
		if (disposed) return;
		survival.addPoints(config.pointsForDay());
		recompute();
	}

	public void onMonsterKilled() {
		if (disposed) return;
		globalBonusPoints += config.pointsForMonsterKill(globalLevel());
		recompute();
	}

	public int globalLevel() {
		return global.level;
	}

	public int globalPoints() {
		return global.points;
	}

	public int meleeLevel() {
		return melee.level;
	}

	public int meleePoints() {
		return melee.points;
	}

	public int distanceLevel() {
		return distance.level;
	}

	public int distancePoints() {
		return distance.points;
	}

	public int survivalLevel() {
		return survival.level;
	}

	public int survivalPoints() {
		return survival.points;
	}

	public int attackLevel() {
		return attack.level;
	}

	public int attackPoints() {
		return attack.points;
	}

	public Snapshot snapshot() {
		return new Snapshot(
			new FactorSnapshot(melee.level, melee.points),
			new FactorSnapshot(distance.level, distance.points),
			new FactorSnapshot(survival.level, survival.points),
			new FactorSnapshot(attack.level, attack.points),
			new FactorSnapshot(global.level, global.points),
			globalBonusPoints
		);
	}

	public void restore(Snapshot snapshot) {
		if (disposed || snapshot == null) return;
		melee.restore(snapshot.melee());
		distance.restore(snapshot.distance());
		survival.restore(snapshot.survival());
		attack.restore(snapshot.attack());
		global.restore(snapshot.global());
		globalBonusPoints = Math.max(0, snapshot.globalBonusPoints());
	}

	public void dispose() {
		disposed = true;
	}

	public boolean isDisposed() {
		return disposed;
	}

	private void recompute() {
		double attackPercentage = (melee.percentage() + distance.percentage()) / 2.0;
		attack.setFromPercentage(attackPercentage);
		double globalPercentage = (attack.percentage() + survival.percentage()) / 2.0;
		global.setFromPercentage(globalPercentage);
		if (globalBonusPoints > 0) {
			global.addPoints(globalBonusPoints);
		}
	}

	public record FactorSnapshot(int level, int points) {
	}

	public record Snapshot(
		FactorSnapshot melee,
		FactorSnapshot distance,
		FactorSnapshot survival,
		FactorSnapshot attack,
		FactorSnapshot global,
		int globalBonusPoints
	) {
	}

	private static final class FactorState {
		private final int maxLevel;
		private final int maxPoints;
		private int level;
		private int points;

		private FactorState(int maxLevel, int maxPoints, int level, int points) {
			this.maxLevel = maxLevel;
			this.maxPoints = maxPoints;
			this.level = clampLevel(level);
			this.points = clampPoints(points);
		}

		private void addPoints(int amount) {
			if (amount <= 0) return;
			long total = (long) (level - 1) * maxPoints + points + amount;
			setFromTotal(total);
		}

		private void setFromTotal(long total) {
			long cap = (long) maxLevel * maxPoints;
			if (total >= cap) {
				level = maxLevel;
				points = maxPoints;
				return;
			}
			if (total <= 0) {
				level = 1;
				points = 0;
				return;
			}
			level = (int) (total / maxPoints) + 1;
			points = (int) (total % maxPoints);
			level = clampLevel(level);
			points = clampPoints(points);
		}

		private void setFromPercentage(double percentage) {
			double clampedPercentage = Math.max(0.0, Math.min(100.0, percentage));
			long units = Math.round(clampedPercentage / 100.0 * maxLevel * maxPoints);
			if (units >= (long) maxLevel * maxPoints) {
				level = maxLevel;
				points = maxPoints;
				return;
			}
			level = (int) (units / maxPoints);
			points = (int) (units % maxPoints);
			level = clampLevel(level);
			points = clampPoints(points);
		}

		private double percentage() {
			double numerator = (double) level * maxPoints + points;
			double denom = (double) maxLevel * maxPoints;
			return Math.min(100.0, numerator / denom * 100.0);
		}

		private void restore(FactorSnapshot snapshot) {
			if (snapshot == null) return;
			level = clampLevel(snapshot.level());
			points = clampPoints(snapshot.points());
		}

		private int clampLevel(int value) {
			return Math.max(1, Math.min(maxLevel, value));
		}

		private int clampPoints(int value) {
			return Math.max(0, Math.min(maxPoints, value));
		}
	}
}
