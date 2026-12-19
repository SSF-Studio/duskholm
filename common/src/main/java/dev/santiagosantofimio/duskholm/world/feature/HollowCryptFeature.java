package dev.santiagosantofimio.duskholm.world.feature;

import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class HollowCryptFeature extends Feature<NoneFeatureConfiguration> {

	private static final ResourceLocation TEMPLATE = new ResourceLocation("duskholm", "crypt/main");
	private static final int SIZE = 31;
	private static final int SCAN_TOP = 120;
	private static final int SCAN_BOTTOM = 30;
	private static final int MAX_SPREAD = 20;
	private static final int MIN_SOLID_POINTS = 4;
	private static final int MAX_DEPTH = 20;
	private static final int MAX_RAMP = 15;
	private static final int FLOOR_LAYER = 2;
	private static final int SPACING = 4;
	private static final int SEPARATION = 3;
	private static final int SALT = 14141414;

	public HollowCryptFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, Random random, BlockPos pos, NoneFeatureConfiguration config) {
		StructureTemplate template = level.getLevel().getServer().getStructureManager().get(TEMPLATE);
		if (template == null) {
			return false;
		}
		int originX = pos.getX() & ~15;
		int originZ = (pos.getZ() & ~15) - 16;
		if (!isChosenChunk(level.getSeed(), originX >> 4, (originZ + 16) >> 4)) {
			return false;
		}
		if (!level.getChunk(originX >> 4, (originZ + 16) >> 4).getBlockEntitiesPos().isEmpty()) {
			return false;
		}
		int lowest = Integer.MAX_VALUE;
		int highest = Integer.MIN_VALUE;
		int solidPoints = 0;
		for (int dx = 3; dx < SIZE; dx += 12) {
			for (int dz = 3; dz < SIZE; dz += 12) {
				int floor = floorTop(level, originX + dx, originZ + dz);
				if (floor < 0) {
					continue;
				}
				solidPoints++;
				lowest = Math.min(lowest, floor);
				highest = Math.max(highest, floor);
			}
		}
		if (solidPoints < MIN_SOLID_POINTS || highest - lowest > MAX_SPREAD) {
			return false;
		}
		BlockPos start = new BlockPos(originX, highest - FLOOR_LAYER, originZ);
		if (!template.placeInWorld(level, start, start, new StructurePlaceSettings(), random, 2)) {
			return false;
		}
		buildFoundation(level, start);
		buildRamp(level, start);
		return true;
	}

	private static boolean isChosenChunk(long seed, int chunkX, int chunkZ) {
		int regionX = Math.floorDiv(chunkX, SPACING);
		int regionZ = Math.floorDiv(chunkZ, SPACING);
		WorldgenRandom spread = new WorldgenRandom();
		spread.setLargeFeatureWithSalt(seed, regionX, regionZ, SALT);
		int offsetX = spread.nextInt(SPACING - SEPARATION);
		int offsetZ = spread.nextInt(SPACING - SEPARATION);
		return chunkX == regionX * SPACING + offsetX && chunkZ == regionZ * SPACING + offsetZ;
	}

	private static int floorTop(WorldGenLevel level, int x, int z) {
		for (int y = SCAN_TOP; y > SCAN_BOTTOM; y--) {
			BlockPos pos = new BlockPos(x, y, z);
			if (!level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) {
				return y;
			}
		}
		return -1;
	}

	private void buildFoundation(WorldGenLevel level, BlockPos start) {
		BlockState stone = ModBlocks.DUSK_STONE.get().defaultBlockState();
		for (int x = 0; x < SIZE; x++) {
			for (int z = 0; z < SIZE; z++) {
				for (int depth = 1; depth <= MAX_DEPTH; depth++) {
					BlockPos pos = start.offset(x, -depth, z);
					if (!level.getBlockState(pos).isAir() && !level.getBlockState(pos).getMaterial().isReplaceable()) {
						break;
					}
					level.setBlock(pos, stone, 2);
				}
			}
		}
	}

	private void buildRamp(WorldGenLevel level, BlockPos start) {
		BlockState stone = ModBlocks.DUSK_STONE.get().defaultBlockState();
		BlockState stairs = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
		for (int x = 14; x <= 16; x++) {
			for (int step = 0; step <= MAX_RAMP; step++) {
				BlockPos pos = start.offset(x, FLOOR_LAYER - step, SIZE + step);
				if (!level.getBlockState(pos).isAir() && !level.getBlockState(pos).getMaterial().isReplaceable()) {
					break;
				}
				level.setBlock(pos, stairs, 2);
				for (int up = 1; up <= 3; up++) {
					level.setBlock(pos.above(up), Blocks.AIR.defaultBlockState(), 2);
				}
				for (int depth = 1; depth <= MAX_DEPTH; depth++) {
					BlockPos below = pos.below(depth);
					if (!level.getBlockState(below).isAir() && !level.getBlockState(below).getMaterial().isReplaceable()) {
						break;
					}
					level.setBlock(below, stone, 2);
				}
			}
		}
	}
}
