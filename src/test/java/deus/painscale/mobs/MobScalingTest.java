package deus.painscale.mobs;

import com.mojang.nbt.tags.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MobScalingTest {

	@Test
	void appliesMultipliersToBaseDamageAndHealth() {
		MobScaling scaling = new MobScaling(4, 0.5, 1.5);

		assertEquals(5, scaling.attackDamage(10));
		assertEquals(30, scaling.maxHealth(20));
	}

	@Test
	void healthNeverDropsBelowBaseHealth() {
		MobScaling scaling = new MobScaling(1, 1.0, 0.5);

		assertEquals(20, scaling.maxHealth(20));
	}

	@Test
	void nbtRoundTripPreservesScaling() {
		MobScaling scaling = new MobScaling(7, 0.35, 1.4);

		MobScaling restored = MobScaling.fromNbt(scaling.toNbt());

		assertEquals(scaling, restored);
	}

	@Test
	void missingOrInvalidNbtFallsBackToSafeDefaults() {
		assertEquals(MobScaling.none(), MobScaling.fromNbt(new CompoundTag()));
		assertEquals(MobScaling.none(), MobScaling.fromNbt(null));

		CompoundTag legacyZeroTag = new CompoundTag();
		legacyZeroTag.putDouble("PsDfAttackPowerMultiplier", 0.0);
		legacyZeroTag.putDouble("PsHealthMultiplier", 0.0);
		assertEquals(MobScaling.none(), MobScaling.fromNbt(legacyZeroTag));
	}
}
