package com.rainshelter.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import org.jspecify.annotations.Nullable;

public final class ShelterFinder {
	private static final int SEARCH_RADIUS = 16;
	private static final int[] VERTICAL_OFFSETS = {0, 1, -1, 2, -2, 3, -3, 4, -4};
	private static final int MAX_SOLID_CANDIDATES = 8;
	private static final int MAX_LEAVES_CANDIDATES = 6;
	private static final double LEASH_MAX_DIST_SQR = 25.0D;

	public enum ShelterType {
		NONE,
		LEAVES,
		SOLID
	}

	public record ShelterResult(BlockPos pos, ShelterType type) {
	}

	private record ScoredCandidate(BlockPos pos, ShelterType type, double score) {
	}

	private ShelterFinder() {
	}

	public static boolean isRainingInBiome(Level level, BlockPos pos) {
		if (!level.isRaining()) {
			return false;
		}
		return level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel()) == Biome.Precipitation.RAIN;
	}

	public static ShelterType classifyShelter(Level level, BlockPos feetPos, PathfinderMob mob) {
		if (!level.getFluidState(feetPos).isEmpty()) {
			return ShelterType.NONE;
		}

		int headroom = Math.max(1, Mth.ceil(mob.getBbHeight()));
		int minRoofY = feetPos.getY() + headroom;
		int x = feetPos.getX();
		int z = feetPos.getZ();

		int noLeavesHeight = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (noLeavesHeight > minRoofY) {
			ShelterType solidCheck = inspectOverheadColumn(level, x, z, noLeavesHeight - 1, minRoofY, false);
			if (solidCheck == ShelterType.SOLID) {
				return ShelterType.SOLID;
			}
		}

		int motionBlockingHeight = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		if (motionBlockingHeight > minRoofY) {
			return inspectOverheadColumn(level, x, z, motionBlockingHeight - 1, minRoofY, true);
		}

		return ShelterType.NONE;
	}

	private static ShelterType inspectOverheadColumn(
		Level level,
		int x,
		int z,
		int topY,
		int minRoofY,
		boolean allowLeaves
	) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, topY, z);
		boolean sawLeaves = false;

		for (int y = topY; y >= minRoofY; y--) {
			cursor.setY(y);
			BlockState state = level.getBlockState(cursor);
			if (state.isAir()) {
				continue;
			}
			boolean isLeaves = state.is(BlockTags.LEAVES);
			if (!isLeaves && state.is(BlockTags.BLOCKS_MOTION)) {
				return ShelterType.SOLID;
			}
			if (allowLeaves && isLeaves) {
				sawLeaves = true;
			}
		}

		return sawLeaves ? ShelterType.LEAVES : ShelterType.NONE;
	}

	public static boolean isWalkableShelterSpot(Level level, BlockPos feetPos, PathfinderMob mob) {
		BlockPos belowPos = feetPos.below();
		BlockState belowState = level.getBlockState(belowPos);
		if (!belowState.is(BlockTags.BLOCKS_MOTION) || !level.getFluidState(belowPos).isEmpty()) {
			return false;
		}
		if (belowState.is(BlockTags.FENCES) || belowState.is(BlockTags.WALLS) || belowState.getBlock() instanceof FenceGateBlock) {
			return false;
		}
		if (isHazardFloorBlock(belowState)) {
			return false;
		}

		int headroom = Math.max(1, Mth.ceil(mob.getBbHeight()));
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dy = 0; dy < headroom; dy++) {
			cursor.set(feetPos.getX(), feetPos.getY() + dy, feetPos.getZ());
			BlockState state = level.getBlockState(cursor);
			if (!level.getFluidState(cursor).isEmpty()) {
				return false;
			}
			if (!state.getCollisionShape(level, cursor).isEmpty()) {
				return false;
			}
			if (isHazardInsideBlock(state)) {
				return false;
			}
		}

		return true;
	}

	private static boolean isHazardFloorBlock(BlockState state) {
		return state.is(Blocks.MAGMA_BLOCK)
			|| state.is(Blocks.CACTUS)
			|| state.is(Blocks.POWDER_SNOW)
			|| state.is(Blocks.CAMPFIRE)
			|| state.is(Blocks.SOUL_CAMPFIRE)
			|| state.is(BlockTags.FIRE);
	}

	private static boolean isHazardInsideBlock(BlockState state) {
		return state.is(BlockTags.FIRE)
			|| state.is(Blocks.SWEET_BERRY_BUSH)
			|| state.is(Blocks.WITHER_ROSE)
			|| state.is(Blocks.POWDER_SNOW)
			|| state.is(Blocks.CACTUS)
			|| state.getBlock() instanceof CampfireBlock;
	}

	public static @Nullable ShelterResult findShelter(PathfinderMob mob, boolean solidOnly) {
		Level level = mob.level();
		BlockPos origin = mob.blockPosition();
		RandomSource random = mob.getRandom();
		Entity leashHolder = mob.isLeashed() ? mob.getLeashHolder() : null;

		List<ScoredCandidate> solidCandidates = new ArrayList<>();
		List<ScoredCandidate> leavesCandidates = new ArrayList<>();
		int firstSolidRing = -1;

		BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();
		for (int r = 1; r <= SEARCH_RADIUS; r++) {
			if (firstSolidRing != -1 && r >= firstSolidRing + 3) {
				break;
			}

			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
						continue;
					}

					int x = origin.getX() + dx;
					int z = origin.getZ() + dz;

					for (int dy : VERTICAL_OFFSETS) {
						candidate.set(x, origin.getY() + dy, z);

						if (leashHolder != null && leashHolder.blockPosition().distSqr(candidate) > LEASH_MAX_DIST_SQR) {
							continue;
						}

						if (!level.isLoaded(candidate)) {
							continue;
						}

						ShelterType type = classifyShelter(level, candidate, mob);
						if (type == ShelterType.NONE) {
							continue;
						}
						if (solidOnly && type != ShelterType.SOLID) {
							continue;
						}
						if (!isWalkableShelterSpot(level, candidate, mob)) {
							continue;
						}

						BlockPos immutable = candidate.immutable();
						double dist = Math.sqrt(origin.distSqr(immutable));
						double interiorBonus = type == ShelterType.SOLID
							? countSolidNeighbors(level, immutable, mob) * 1.15D
							: 0.0D;
						double jitter = random.nextDouble() * 1.5D;
						double score = dist - interiorBonus + jitter;

						if (type == ShelterType.SOLID) {
							if (firstSolidRing == -1) {
								firstSolidRing = r;
							}
							addBestCandidate(solidCandidates, new ScoredCandidate(immutable, type, score), MAX_SOLID_CANDIDATES);
						} else {
							addBestCandidate(leavesCandidates, new ScoredCandidate(immutable, type, score), MAX_LEAVES_CANDIDATES);
						}
						break;
					}
				}
			}
		}

		ShelterResult solidMatch = firstReachable(mob, solidCandidates);
		if (solidMatch != null) {
			return solidMatch;
		}
		if (!solidOnly) {
			return firstReachable(mob, leavesCandidates);
		}
		return null;
	}

	private static int countSolidNeighbors(Level level, BlockPos pos, PathfinderMob mob) {
		int count = 0;
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (classifyShelter(level, pos.relative(dir), mob) == ShelterType.SOLID) {
				count++;
			}
		}
		return count;
	}

	private static void addBestCandidate(List<ScoredCandidate> list, ScoredCandidate candidate, int limit) {
		list.add(candidate);
		list.sort(Comparator.comparingDouble(ScoredCandidate::score));
		if (list.size() > limit) {
			list.remove(list.size() - 1);
		}
	}

	private static @Nullable ShelterResult firstReachable(PathfinderMob mob, List<ScoredCandidate> candidates) {
		for (ScoredCandidate candidate : candidates) {
			Path path = mob.getNavigation().createPath(candidate.pos(), 0);
			if (path != null && path.canReach()) {
				return new ShelterResult(candidate.pos(), candidate.type());
			}
		}
		return null;
	}
}
