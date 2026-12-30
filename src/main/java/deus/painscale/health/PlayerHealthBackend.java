package deus.painscale.health;

import net.minecraft.core.entity.player.Player;

public interface PlayerHealthBackend {
	int maxHealth(Player player);

	void setMaxHealth(Player player, int value);

	void grantExtraHeart(Player player);
}
