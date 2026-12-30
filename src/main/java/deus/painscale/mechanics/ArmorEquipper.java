package deus.painscale.mechanics;

import net.minecraft.core.entity.monster.MobMonsterArmored;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.IArmorItem;
import net.minecraft.core.item.ItemStack;

public final class ArmorEquipper {
	private ArmorEquipper() {
	}

	public static void equip(MobMonsterArmored<HumanArmorShape> mob, ArmorSet<IArmorItem> set) {
		for (IArmorItem armor : set.items()) {
			HumanArmorShape shape = (HumanArmorShape) armor.getArmorShape();
			mob.setItemInArmorSlot(shape, new ItemStack(armor.asItem()));
		}
	}
}
