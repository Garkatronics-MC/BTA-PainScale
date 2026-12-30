package deus.painscale.health;

import net.minecraft.core.entity.player.Player;

public interface PlayerHealthBackend {
	int maxHealth(Player player);

	default int maxHealth(Player player, int original) {
		return maxHealth(player);
	}

	void setMaxHealth(Player player, int value);

	void grantExtraHeart(Player player);
}
