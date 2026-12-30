package deus.painscale.mixin.player;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.nbt.tags.CompoundTag;
import deus.painscale.api.IPainScalePlayer;
import deus.painscale.newsystem.DifficultyProfile;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static deus.painscale.PainScale.*;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin extends Mob implements IPainScalePlayer {
	@Unique int survivedDayCount = 0;
	@Unique boolean isFirstTick = true;

	@Unique int dayCountLastTick = -1; // Initialize to -1 to ensure first day is detected
	@Unique private boolean killedBy = false;

	@Unique private DifficultyProfile difficultyProfile;

	@Shadow(remap = false) public abstract void readAdditionalSaveData(@NotNull CompoundTag tag);
	@Shadow public abstract void addAdditionalSaveData(@NotNull CompoundTag tag);
	@Shadow public abstract void sendMessage(String string);

	public PlayerMixin(@Nullable World world) {
		super(world);
	}


	@Inject(method = "<init>", at = @At("TAIL"), remap = false)
	public void init(World world, CallbackInfo ci) {
		difficultyProfile = new DifficultyProfile(DIFFICULTY_CONFIG);
	}

	@Inject(method = "remove", at = @At("TAIL"), remap = false)
	public void onRemove(CallbackInfo ci) {
		difficultyProfile.dispose();
	}


	@Override
	public boolean ps$wasKilledByPlayer() {
		return killedBy;
	}


	@Override
	public DifficultyProfile ps$getDifficultyProfile() {
		return difficultyProfile;
	}

	@Inject(method = "tick", at = @At("TAIL"), remap = false)
	public void postTick(CallbackInfo ci) {
		if (world != null) {
			int currentDayCount = (int) (world.getLevelData().getWorldTime() / 24000L);
			if (isFirstTick) {
				dayCountLastTick = currentDayCount;
				isFirstTick = false;
			} else if (currentDayCount != dayCountLastTick) {
				dayCountLastTick = currentDayCount;
				survivedDayCount++;
				difficultyProfile.onDaySurvived();
				if (world.getGameRuleValue(DAY_SURVIVED_MESSAGE)) {
					sendMessage("You have survived " + survivedDayCount + " days!");
				}
			}
		}
	}

	@Inject(method = "attackTargetEntityWithCurrentItem", at = @At("TAIL"), remap = false)
	public void addPointsOnAttackTargetEntityWithCurrentItem(Entity entity, CallbackInfo ci) {
		difficultyProfile.onMeleeHit();
	}

	@Inject(method = "onDeath", at = @At("TAIL"), remap = false)
	public void losePointsWhenKilledBy(Entity entityKilledBy, CallbackInfo ci) {
		if (entityKilledBy instanceof Player) {
			killedBy = true;
		}
	}



	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = false)
	public void modifiedAddAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
		tag.putInt("PsDfMaxHealth", Math.max(HEALTH_BACKEND.maxHealth((Player) (Object) this), 20));
		tag.putInt("PsDfSurvivedDayCount", survivedDayCount);

		DifficultyProfile.Snapshot snapshot = difficultyProfile.snapshot();
		CompoundTag profileTag = new CompoundTag();
		writeFactor(profileTag, "melee", snapshot.melee());
		writeFactor(profileTag, "distance", snapshot.distance());
		writeFactor(profileTag, "survival", snapshot.survival());
		writeFactor(profileTag, "attack", snapshot.attack());
		writeFactor(profileTag, "global", snapshot.global());
		profileTag.putInt("globalBonusPoints", snapshot.globalBonusPoints());
		tag.put("PsDifficultyProfile", profileTag);
	}

	@Unique
	private static void writeFactor(CompoundTag tag, String prefix, DifficultyProfile.FactorSnapshot factor) {
		tag.putInt(prefix + "Level", factor.level());
		tag.putInt(prefix + "Points", factor.points());
	}

	@Unique
	private static DifficultyProfile.FactorSnapshot readFactor(CompoundTag tag, String prefix) {
		return new DifficultyProfile.FactorSnapshot(
			tag.getInteger(prefix + "Level"),
			tag.getInteger(prefix + "Points")
		);
	}


	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = false)
	public void modifiedReadAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
		HEALTH_BACKEND.setMaxHealth((Player) (Object) this, Math.max(tag.getInteger("PsDfMaxHealth"), 20));
		survivedDayCount = tag.getInteger("PsDfSurvivedDayCount");

		if (tag.containsKey("PsDifficultyProfile")) {
			CompoundTag profileTag = tag.getCompound("PsDifficultyProfile");
			difficultyProfile.restore(new DifficultyProfile.Snapshot(
				readFactor(profileTag, "melee"),
				readFactor(profileTag, "distance"),
				readFactor(profileTag, "survival"),
				readFactor(profileTag, "attack"),
				readFactor(profileTag, "global"),
				profileTag.getInteger("globalBonusPoints")
			));
		}
	}

	@ModifyReturnValue(
		method = "getMaxHealth", at = @At("RETURN"), remap = false)
	private int modifyGetMaxHealth(int original) {
		return HEALTH_BACKEND.maxHealth((Player) (Object) this, original);
	}


}
