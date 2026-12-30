package deus.painscale.api;

import deus.painscale.mobs.MobScaling;

public interface IPainScaleMobMonster {
	MobScaling ps$getScaling();

	void ps$setScaling(MobScaling scaling);
}
