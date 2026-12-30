package deus.painscale.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import deus.painscale.PainScale;
import deus.painscale.api.IPainScaleMobMonster;
import deus.painscale.api.IPainScalePlayer;
import deus.painscale.api.IPainScaleSpawnerMobs;
import deus.painscale.mobs.MobScaling;
import deus.painscale.mobs.MobScalingPolicy;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.monster.MobMonster;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.SpawnerMobs;
import net.minecraft.core.world.World;
import net.minecraft.core.world.config.spawning.SpawnerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

import static deus.painscale.PainScale.DYNAMIC_DIFFICULTY;
import static deus.painscale.PainScale.MP_NEARBY_PLAYER_AFFECTS;

@Mixin(value = SpawnerMobs.class, remap = false)
public class SpawnerMobsMixin implements IPainScaleSpawnerMobs {

	@Inject(
		method = "performSpawning",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/entity/Mob;moveTo(DDDFF)V"
		),
		remap = false
	)
	private static void applyPainScaleAttributes(
		World world,
		SpawnerConfig spawnerConfig,
		CallbackInfoReturnable<Integer> cir,
		@Local Mob mobToSpawn
	) {
		if (!world.getGameRuleValue(DYNAMIC_DIFFICULTY)) return;

		if (mobToSpawn instanceof MobMonster && world.getGameRuleValue(MP_NEARBY_PLAYER_AFFECTS)) {
			List<MobScalingPolicy.PlayerSample> samples = new ArrayList<>();
			if (world.players != null) {
				for (Player player : world.players) {
					if (player instanceof IPainScalePlayer painScalePlayer) {
						samples.add(new MobScalingPolicy.PlayerSample(
							player.x,
							player.z,
							painScalePlayer.ps$getDifficultyProfile().globalLevel()
						));
					}
				}
			}
			MobScaling scaling = MobScalingPolicy.forNearbyPlayers(samples, PainScale.DIFFICULTY_CONFIG);
			((IPainScaleMobMonster) mobToSpawn).ps$setScaling(scaling);
		}
	}
}
