package deus.painscale.health;

import deus.painscale.PainScale;
import net.minecraft.core.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

public class VanillaHealthBackend implements PlayerHealthBackend {
	private final Map<Player, Integer> maxHealthByPlayer = new WeakHashMap<>();

	@Override
	public int maxHealth(Player player) {
		if (player.world != null && !player.world.getGameRuleValue(PainScale.MORE_HEARTS)) {
			return 20;
		}
		return Math.max(20, maxHealthByPlayer.getOrDefault(player, 20));
	}

	@Override
	public void setMaxHealth(Player player, int value) {
		maxHealthByPlayer.put(player, Math.max(value, 20));
	}

	@Override
	public void grantExtraHeart(Player player) {
		if (player.world != null && !player.world.getGameRuleValue(PainScale.MORE_HEARTS)) {
			return;
		}
		int newMaxHealth = maxHealth(player) + 2;
		setMaxHealth(player, newMaxHealth);
		player.setHealthRaw(newMaxHealth);
	}
}
