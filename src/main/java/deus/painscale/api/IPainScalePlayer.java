package deus.painscale.api;

import deus.painscale.newsystem.DifficultyProfile;

public interface IPainScalePlayer {

	DifficultyProfile ps$getDifficultyProfile();

	void ps$setMaxHealth(int value);
	boolean ps$wasKilledByPlayer();
}
