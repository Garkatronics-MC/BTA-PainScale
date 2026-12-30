package deus.painscale;

import deus.painscale.entity.mob_skeleton_armored.MobSkeletonArmored;
import deus.painscale.entity.mob_zombie_armored.MobPainScaleZombieArmored;
import deus.painscale.item.PainScaleItems;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.TileEntityRenderDispatcher;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.entity.MobRendererSkeleton;
import net.minecraft.client.render.entity.MobRendererZombie;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import turniplabs.halplibe.helper.ModelHelper;
import turniplabs.halplibe.util.ModelEntrypoint;

import static deus.painscale.PainScale.MOD_ID;

public class PainScaleModels implements ModelEntrypoint {
	@Override
	public void initBlockModels(BlockModelDispatcher blockModelDispatcher) {

	}

	@Override
	public void initItemModels(ItemModelDispatcher itemModelDispatcher) {
		ModelHelper.setItemModel(PainScaleItems.OLIVINE_HEART,
			() -> {
				ItemModelStandard model = new ItemModelStandard(PainScaleItems.OLIVINE_HEART, MOD_ID);
				model.icon = TextureRegistry.getTexture(PainScaleItems.OLIVINE_HEART.namespaceID);
				return model;
			});
//		ModelHelper.setItemModel(PainScaleItems.ITEM_LVL_DOWN,
//			() -> {
//				ItemModelStandard model = new ItemModelStandard(PainScaleItems.ITEM_LVL_DOWN, MOD_ID);
//				model.icon = TextureRegistry.getTexture(PainScaleItems.ITEM_LVL_DOWN.namespaceID);
//				return model;
//			});
	}
	@Override
	public void initEntityModels(EntityRendererDispatcher dispatcher) {
		MobRendererSkeleton skeletonRenderer = new MobRendererSkeleton(0.5F);
		configureArmorModels(skeletonRenderer, "geometry.skeleton");
		dispatcher.assignRenderer(MobSkeletonArmored.class, skeletonRenderer);

		MobRendererZombie zombieRenderer = new MobRendererZombie(0.5F);
		configureArmorModels(zombieRenderer, "geometry.zombie");
		dispatcher.assignRenderer(MobPainScaleZombieArmored.class, zombieRenderer);
	}

	private static void configureArmorModels(net.minecraft.client.render.entity.EntityRenderer<?> renderer, String mainModel) {
		renderer.setModel("main", mainModel, 0.0);
		renderer.setModel("armor.boots", "geometry.humanoid.armor.boots", 1.0);
		renderer.setModel("armor.leggings", "geometry.humanoid.armor.leggings", 0.5);
		renderer.setModel("armor.chestplate", "geometry.humanoid.armor.chestplate", 1.0);
		renderer.setModel("armor.helmet", "geometry.humanoid.armor.helmet", 1.0);
	}

	@Override
	public void initTileEntityModels(TileEntityRenderDispatcher tileEntityRenderDispatcher) {

	}

	@Override
	public void initBlockColors(BlockColorDispatcher blockColorDispatcher) {

	}
}
