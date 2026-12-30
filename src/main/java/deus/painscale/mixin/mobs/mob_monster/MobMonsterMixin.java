package deus.painscale.mixin.mobs.mob_monster;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.nbt.tags.CompoundTag;
import deus.painscale.PainScale;
import deus.painscale.api.IPainScaleMobMonster;
import deus.painscale.mobs.MobScaling;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.entity.monster.MobMonster;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MobMonster.class, remap = false)
public class MobMonsterMixin extends MobPathfinder implements IPainScaleMobMonster {

	@Shadow(remap = false) protected int attackStrength;

	@Unique private MobScaling scaling = MobScaling.none();

	public MobMonsterMixin(@Nullable World world) {
		super(world);
	}

	@Override
	public MobScaling ps$getScaling() {
		return scaling;
	}

	@Override
	public void ps$setScaling(MobScaling scaling) {
		this.scaling = scaling == null ? MobScaling.none() : scaling;
	}

	@Redirect(
		method = "attackEntity(Lnet/minecraft/core/entity/Entity;F)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/core/entity/Entity;hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z"
		), remap = false
	)
	private boolean redirectAttackEntity(Entity instance, Entity attacker, int baseDamage, DamageType type) {
		if (PainScale.DIFFICULTY_CONFIG.scaleMonsterStrength()) {
			return instance.hurt(attacker, scaling.attackDamage(this.attackStrength), type);
		}
		return instance.hurt(attacker, baseDamage, type);
	}

	@ModifyReturnValue(
		method = "getMaxHealth", at = @At("RETURN"), remap = false)
	private int modifyGetMaxHealth(int original) {
		if (PainScale.DIFFICULTY_CONFIG.scaleMonsterHealth()) {
			return scaling.maxHealth(original);
		}
		return original;
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = false)
	public void modifiedAddAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
		CompoundTag scalingTag = scaling.toNbt();
		tag.putInt("PsDfLevel", scalingTag.getInteger("PsDfLevel"));
		tag.putDouble("PsDfAttackPowerMultiplier", scalingTag.getDouble("PsDfAttackPowerMultiplier"));
		tag.putDouble("PsHealthMultiplier", scalingTag.getDouble("PsHealthMultiplier"));
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = false)
	public void modifiedReadAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
		CompoundTag scalingTag = tag.containsKey("PsScaling") ? tag.getCompound("PsScaling") : tag;
		scaling = MobScaling.fromNbt(scalingTag);
	}
}
