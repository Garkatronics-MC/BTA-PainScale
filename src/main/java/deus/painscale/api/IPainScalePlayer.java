package deus.painscale.api;

import deus.painscale.newsystem.DifficultyProfile;

public interface IPainScalePlayer {

	DifficultyProfile ps$getDifficultyProfile();

	boolean ps$wasKilledByPlayer();
}
