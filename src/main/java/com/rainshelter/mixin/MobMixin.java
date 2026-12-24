package com.rainshelter.mixin;

import com.rainshelter.ai.SeekRainShelterGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
	@Shadow
	@Final
	protected GoalSelector goalSelector;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void rainShelter$addGoal(EntityType<? extends Mob> entityType, Level level, CallbackInfo ci) {
		if ((Object) this instanceof PathfinderMob pathfinderMob && level != null && !level.isClientSide()) {
			this.goalSelector.addGoal(4, new SeekRainShelterGoal(pathfinderMob));
		}
	}
}
