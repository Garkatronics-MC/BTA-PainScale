package deus.painscale.health;

import deus.painscale.PainScale;
import net.minecraft.core.entity.player.Player;
import sunsetsatellite.catalyst.effects.helper.HealthHelper;

public class CatalystHealthBackend implements PlayerHealthBackend {
	@Override
	public int maxHealth(Player player) {
		return 20 + HealthHelper.getExtraHealth(player);
	}

	@Override
	public int maxHealth(Player player, int original) {
		return original;
	}

	@Override
	public void setMaxHealth(Player player, int value) {
		PainScale.LOGGER.warn("Don't use setMaxHealth if catalyst-effects is present!.");
	}

	@Override
	public void grantExtraHeart(Player player) {
		HealthHelper.addExtraHealth(player, 2);
		player.heal(player.getMaxHealth());
		PainScale.LOGGER.info("Applied catalyst effect");
	}
}
