package deus.painscale.item;

import deus.painscale.PainScale;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;

public class ItemOlivineHeart extends Item {
	private static final int BASE_MAX_HEALTH = 20;
	private static final int MAX_EXTRA_HEALTH = 40;

	public ItemOlivineHeart(String name, String namespaceId, int id) {
		super(name, namespaceId, id);
	}

	@Override
	public ItemStack onUse(ItemStack itemstack, World world, Player player) {
		if (PainScale.HEALTH_BACKEND.maxHealth(player) - BASE_MAX_HEALTH >= MAX_EXTRA_HEALTH) {
			return itemstack;
		}

		if (!itemstack.consumeItem(player)) return itemstack;

		PainScale.HEALTH_BACKEND.grantExtraHeart(player);
		player.sendMessage("Current health: " + player.getMaxHealth());
		return itemstack;
	}
}
