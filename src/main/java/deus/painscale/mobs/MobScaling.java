package deus.painscale.mobs;

import com.mojang.nbt.tags.CompoundTag;

public record MobScaling(int dfLevel, double attackMultiplier, double healthMultiplier) {
	public MobScaling {
		dfLevel = Math.max(0, dfLevel);
		attackMultiplier = validMultiplier(attackMultiplier);
		healthMultiplier = validMultiplier(healthMultiplier);
	}

	public static MobScaling none() {
		return new MobScaling(0, 1.0, 1.0);
	}

	public int attackDamage(int baseAttackPower) {
		return (int) (baseAttackPower * attackMultiplier);
	}

	public int maxHealth(int baseHealth) {
		return (int) Math.max(Math.round(baseHealth * healthMultiplier), baseHealth);
	}

	public CompoundTag toNbt() {
		CompoundTag tag = new CompoundTag();
		tag.putInt("PsDfLevel", dfLevel);
		tag.putDouble("PsDfAttackPowerMultiplier", attackMultiplier);
		tag.putDouble("PsHealthMultiplier", healthMultiplier);
		return tag;
	}

	public static MobScaling fromNbt(CompoundTag tag) {
		if (tag == null) {
			return none();
		}
		int level = tag.containsKey("PsDfLevel") ? tag.getInteger("PsDfLevel") : 0;
		double attack = tag.containsKey("PsDfAttackPowerMultiplier") ? tag.getDouble("PsDfAttackPowerMultiplier") : 1.0;
		double health = tag.containsKey("PsHealthMultiplier") ? tag.getDouble("PsHealthMultiplier") : 1.0;
		return new MobScaling(level, attack, health);
	}

	private static double validMultiplier(double value) {
		return Double.isFinite(value) && value > 0.0 ? value : 1.0;
	}
}
