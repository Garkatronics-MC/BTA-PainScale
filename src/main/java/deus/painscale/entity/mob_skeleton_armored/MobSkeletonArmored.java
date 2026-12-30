package deus.painscale.entity.mob_skeleton_armored;

import deus.painscale.PainScale;
import deus.painscale.api.IPainScaleMobMonster;
import deus.painscale.mechanics.ArmorSet;
import net.minecraft.core.entity.monster.MobSkeleton;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.IArmorItem;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;

public class MobSkeletonArmored extends MobSkeleton {

	public MobSkeletonArmored(World world) {
		super(world);
	}

	@Override
	public void spawnInit() {
		super.spawnInit();
		IPainScaleMobMonster mob = (IPainScaleMobMonster) this;
		ArmorSet<IArmorItem> set = PainScale.ARMOR_SETS.pickForLevel(mob.ps$getScaling().dfLevel());
		for (IArmorItem armor : set.items()) {
			HumanArmorShape shape = (HumanArmorShape) armor.getArmorShape();
			setItemInArmorSlot(shape, new ItemStack(armor.asItem()));
		}
	}
}
