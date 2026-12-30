package deus.painscale.mechanics;

import net.minecraft.core.item.IArmorItem;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.Items;

import java.util.HashMap;
import java.util.Map;

public final class ArmorItemLookup {
	private ArmorItemLookup() {
	}

	public static Map<String, IArmorItem> create() {
		Map<String, IArmorItem> armor = new HashMap<>();
		add(armor, Items.ARMOR_BOOTS_CHAINMAIL);
		add(armor, Items.ARMOR_LEGGINGS_CHAINMAIL);
		add(armor, Items.ARMOR_CHESTPLATE_CHAINMAIL);
		add(armor, Items.ARMOR_HELMET_CHAINMAIL);
		add(armor, Items.ARMOR_BOOTS_LEATHER);
		add(armor, Items.ARMOR_LEGGINGS_LEATHER);
		add(armor, Items.ARMOR_CHESTPLATE_LEATHER);
		add(armor, Items.ARMOR_HELMET_LEATHER);
		add(armor, Items.ARMOR_BOOTS_IRON);
		add(armor, Items.ARMOR_LEGGINGS_IRON);
		add(armor, Items.ARMOR_CHESTPLATE_IRON);
		add(armor, Items.ARMOR_HELMET_IRON);
		add(armor, Items.ARMOR_BOOTS_GOLD);
		add(armor, Items.ARMOR_LEGGINGS_GOLD);
		add(armor, Items.ARMOR_CHESTPLATE_GOLD);
		add(armor, Items.ARMOR_HELMET_GOLD);
		add(armor, Items.ARMOR_BOOTS_DIAMOND);
		add(armor, Items.ARMOR_LEGGINGS_DIAMOND);
		add(armor, Items.ARMOR_CHESTPLATE_DIAMOND);
		add(armor, Items.ARMOR_HELMET_DIAMOND);
		add(armor, Items.ARMOR_BOOTS_STEEL);
		add(armor, Items.ARMOR_LEGGINGS_STEEL);
		add(armor, Items.ARMOR_CHESTPLATE_STEEL);
		add(armor, Items.ARMOR_HELMET_STEEL);
		return armor;
	}

	private static void add(Map<String, IArmorItem> armor, Item item) {
		armor.put(item.namespaceID.toString(), (IArmorItem) item);
	}
}
