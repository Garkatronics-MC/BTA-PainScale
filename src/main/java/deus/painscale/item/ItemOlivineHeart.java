package deus.painscale.item;

import deus.painscale.PainScale;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;

public class ItemOlivineHeart extends Item {
	public ItemOlivineHeart(String name, String namespaceId, int id) {
		super(name, namespaceId, id);
	}

	@Override
	public ItemStack onUse(ItemStack itemstack, World world, Player player) {
		if (PainScale.HEALTH_BACKEND.maxHealth(player) - 20 >= 40) {
			return itemstack;
		}

		if (!itemstack.consumeItem(player)) return itemstack;

		PainScale.HEALTH_BACKEND.grantExtraHeart(player);
		player.sendMessage("Current health: " + player.getMaxHealth());
		return itemstack;
	}
}
