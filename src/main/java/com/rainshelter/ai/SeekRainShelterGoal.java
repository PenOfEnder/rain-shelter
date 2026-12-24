package com.rainshelter.ai;

import com.rainshelter.RainShelterTags;
import com.rainshelter.ai.ShelterFinder.ShelterResult;
import com.rainshelter.ai.ShelterFinder.ShelterType;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class SeekRainShelterGoal extends Goal {
	private static final double RAIN_SPEED = 1.15D;
	private static final double THUNDER_SPEED = 1.25D;
	private static final double ARRIVAL_DIST_SQR = 2.25D;

	private final PathfinderMob mob;
	private @Nullable BlockPos targetShelterPos;
	private ShelterType currentShelterType = ShelterType.NONE;
	private int searchCooldown;
	private int repathTimer;
	private int upgradeSearchTimer;

	public SeekRainShelterGoal(PathfinderMob mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}

	private boolean isEligible() {
		if (!this.mob.typeHolder().is(RainShelterTags.SEEKS_RAIN_SHELTER)) {
			return false;
		}
		if (this.mob.isPassenger() || this.mob.isSleeping()) {
			return false;
		}
		if (this.mob instanceof TamableAnimal tamable && tamable.isOrderedToSit()) {
			return false;
		}
		return ShelterFinder.isRainingInBiome(this.mob.level(), this.mob.blockPosition());
	}

	private double getSpeedModifier() {
		return this.mob.level().isThundering() ? THUNDER_SPEED : RAIN_SPEED;
	}

	@Override
	public boolean canUse() {
		if (!this.mob.level().isRaining()) {
			return false;
		}
		if (!this.isEligible()) {
			return false;
		}

		Level level = this.mob.level();
		BlockPos currentPos = this.mob.blockPosition();
		ShelterType standing = ShelterFinder.classifyShelter(level, currentPos, this.mob);
		if (standing != ShelterType.NONE) {
			this.targetShelterPos = currentPos.immutable();
			this.currentShelterType = standing;
			this.upgradeSearchTimer = 100 + this.mob.getRandom().nextInt(60);
			return true;
		}

		if (this.searchCooldown > 0) {
			this.searchCooldown--;
			return false;
		}

		ShelterResult found = ShelterFinder.findShelter(this.mob, false);
		if (found != null) {
			this.targetShelterPos = found.pos();
			this.currentShelterType = found.type();
			this.repathTimer = 20;
			this.upgradeSearchTimer = 100 + this.mob.getRandom().nextInt(60);
			return true;
		}

		this.searchCooldown = 40 + this.mob.getRandom().nextInt(40);
		return false;
	}

	@Override
	public void start() {
		if (this.targetShelterPos == null) {
			return;
		}
		ShelterType standing = ShelterFinder.classifyShelter(this.mob.level(), this.mob.blockPosition(), this.mob);
		if (standing != ShelterType.NONE && (standing == ShelterType.SOLID || this.currentShelterType == ShelterType.LEAVES)) {
			this.mob.getNavigation().stop();
		} else {
			this.mob.getNavigation().moveTo(
				this.targetShelterPos.getX() + 0.5D,
				this.targetShelterPos.getY(),
				this.targetShelterPos.getZ() + 0.5D,
				this.getSpeedModifier()
			);
		}
	}

	@Override
	public boolean canContinueToUse() {
		if (this.targetShelterPos == null || !this.isEligible()) {
			return false;
		}

		Level level = this.mob.level();
		ShelterType targetValidity = ShelterFinder.classifyShelter(level, this.targetShelterPos, this.mob);
		if (targetValidity == ShelterType.NONE) {
			return false;
		}

		ShelterType standing = ShelterFinder.classifyShelter(level, this.mob.blockPosition(), this.mob);
		if (standing != ShelterType.NONE && (standing == ShelterType.SOLID || this.currentShelterType == ShelterType.LEAVES)) {
			return true;
		}

		if (this.mob.getNavigation().isDone() && this.mob.blockPosition().distSqr(this.targetShelterPos) > ARRIVAL_DIST_SQR) {
			if (this.repathTimer <= 0) {
				this.searchCooldown = 30 + this.mob.getRandom().nextInt(30);
				return false;
			}
		}

		return true;
	}

	@Override
	public void tick() {
		if (this.targetShelterPos == null) {
			return;
		}

		Level level = this.mob.level();
		BlockPos currentPos = this.mob.blockPosition();
		ShelterType standing = ShelterFinder.classifyShelter(level, currentPos, this.mob);

		boolean satisfiedAtCurrentPos = standing != ShelterType.NONE
			&& (standing == ShelterType.SOLID || this.currentShelterType == ShelterType.LEAVES);

		if (satisfiedAtCurrentPos) {
			if (this.mob.blockPosition().distSqr(this.targetShelterPos) <= ARRIVAL_DIST_SQR || standing == ShelterType.SOLID) {
				if (!this.mob.getNavigation().isDone()) {
					this.mob.getNavigation().stop();
				}
				this.targetShelterPos = currentPos.immutable();
				this.currentShelterType = standing;
			}

			if (standing == ShelterType.LEAVES) {
				this.upgradeSearchTimer--;
				if (this.upgradeSearchTimer <= 0) {
					this.upgradeSearchTimer = 100 + this.mob.getRandom().nextInt(60);
					ShelterResult solidUpgrade = ShelterFinder.findShelter(this.mob, true);
					if (solidUpgrade != null) {
						this.targetShelterPos = solidUpgrade.pos();
						this.currentShelterType = ShelterType.SOLID;
						this.repathTimer = 20;
						this.mob.getNavigation().moveTo(
							solidUpgrade.pos().getX() + 0.5D,
							solidUpgrade.pos().getY(),
							solidUpgrade.pos().getZ() + 0.5D,
							this.getSpeedModifier()
						);
					}
				}
			}
			return;
		}

		this.repathTimer--;
		if (this.mob.getNavigation().isDone() || this.repathTimer <= 0) {
			this.repathTimer = 20;
			boolean started = this.mob.getNavigation().moveTo(
				this.targetShelterPos.getX() + 0.5D,
				this.targetShelterPos.getY(),
				this.targetShelterPos.getZ() + 0.5D,
				this.getSpeedModifier()
			);
			if (!started && standing == ShelterType.NONE) {
				this.targetShelterPos = null;
				this.searchCooldown = 30 + this.mob.getRandom().nextInt(30);
			}
		}
	}

	@Override
	public void stop() {
		this.targetShelterPos = null;
		this.currentShelterType = ShelterType.NONE;
		this.mob.getNavigation().stop();
	}
}
