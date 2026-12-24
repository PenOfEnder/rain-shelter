package com.rainshelter;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class RainShelterTags {
	public static final TagKey<EntityType<?>> SEEKS_RAIN_SHELTER = TagKey.create(
		Registries.ENTITY_TYPE,
		RainShelterMod.id("seeks_rain_shelter")
	);

	private RainShelterTags() {
	}
}
