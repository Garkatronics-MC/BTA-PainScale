package deus.painscale.mixin.mobs.mob;

import deus.painscale.PainScale;
import deus.painscale.api.IPainScalePlayer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Mob.class, remap = false)
public class MobMixin {


	@Inject(method = "onDeath", at = @At("TAIL"), remap = false)
	public void addPointsOnDeath(Entity entityKilledBy, CallbackInfo ci) {
		if (entityKilledBy instanceof Player player) {
			IPainScalePlayer p = (IPainScalePlayer) player;
			p.ps$getDifficultyProfile().onMonsterKilled();
		}
	}



}
