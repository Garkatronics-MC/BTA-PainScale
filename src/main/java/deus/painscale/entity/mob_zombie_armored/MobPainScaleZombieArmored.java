package deus.painscale.entity.mob_zombie_armored;

import deus.painscale.PainScale;
import deus.painscale.api.IPainScaleMobMonster;
import deus.painscale.mechanics.ArmorEquipper;
import deus.painscale.mechanics.ArmorSet;
import net.minecraft.core.entity.monster.MobZombieArmored;
import net.minecraft.core.item.IArmorItem;
import net.minecraft.core.world.World;

public class MobPainScaleZombieArmored extends MobZombieArmored {

	public MobPainScaleZombieArmored(World world) {
		super(world);
	}

	@Override
	public void spawnInit() {
		super.spawnInit();
		IPainScaleMobMonster mob = (IPainScaleMobMonster) this;
		ArmorSet<IArmorItem> set = PainScale.ARMOR_SETS.pickForLevel(mob.ps$getScaling().dfLevel());
		ArmorEquipper.equip(this, set);
	}
}
