package dev.santiagosantofimio.duskholm.world.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class HollowCryptFeature implements Feature {

	public static final MapCodec<HollowCryptFeature> CODEC = MapCodec.unit(HollowCryptFeature::new);

	private static final Identifier TEMPLATE = DuskholmMod.id("crypt/main");
	private static final int SIZE = 31;
	private static final int SCAN_TOP = 46;
	private static final int SCAN_BOTTOM = 6;
	private static final int MAX_SPREAD = 10;
	private static final int MAX_DEPTH = 24;
	private static final int MAX_RAMP = 15;
	private static final int MIN_Y = 4;
	private static final int FLOOR_LAYER = 2;

	@Override
	public MapCodec<HollowCryptFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos base) {
		StructureTemplate template = level.getLevel().getStructureTemplateManager().get(TEMPLATE).orElse(null);
		if (template == null) {
			return false;
		}
		int originX = base.getX() & ~15;
		int originZ = (base.getZ() & ~15) - 14;
		if (!level.getChunk(originX >> 4, (originZ + 16) >> 4).getBlockEntitiesPos().isEmpty()) {
			return false;
		}
		int lowest = Integer.MAX_VALUE;
		int highest = Integer.MIN_VALUE;
		for (int dx = 3; dx < SIZE; dx += 12) {
			for (int dz = 3; dz < SIZE; dz += 12) {
				int floor = floorTop(level, originX + dx, originZ + dz);
				if (floor < 0) {
					return false;
				}
				lowest = Math.min(lowest, floor);
				highest = Math.max(highest, floor);
			}
		}
		if (highest - lowest > MAX_SPREAD) {
			return false;
		}
		BlockPos start = new BlockPos(originX, highest - FLOOR_LAYER, originZ);
		if (!template.placeInWorld(level, start, start, new StructurePlaceSettings(), random, 2)) {
			return false;
		}
		buildFoundation(level, start);
		buildRamp(level, start, (base.getZ() & ~15) + 31);
		return true;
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
					if (pos.getY() < MIN_Y || !level.getBlockState(pos).isAir() && !level.getBlockState(pos).canBeReplaced()) {
						break;
					}
					setBlock(level, pos, stone);
				}
			}
		}
	}

	private void buildRamp(WorldGenLevel level, BlockPos start, int maxZ) {
		BlockState stone = ModBlocks.DUSK_STONE.get().defaultBlockState();
		BlockState stairs = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
		for (int x = 14; x <= 16; x++) {
			for (int step = 0; step <= MAX_RAMP; step++) {
				BlockPos pos = start.offset(x, FLOOR_LAYER - step, SIZE + step);
				if (pos.getZ() > maxZ || pos.getY() < MIN_Y || !level.getBlockState(pos).isAir() && !level.getBlockState(pos).canBeReplaced()) {
					break;
				}
				setBlock(level, pos, stairs);
				for (int up = 1; up <= 3; up++) {
					setBlock(level, pos.above(up), Blocks.AIR.defaultBlockState());
				}
				for (int depth = 1; depth <= MAX_DEPTH; depth++) {
					BlockPos below = pos.below(depth);
					if (below.getY() < MIN_Y || !level.getBlockState(below).isAir() && !level.getBlockState(below).canBeReplaced()) {
						break;
					}
					setBlock(level, below, stone);
				}
			}
		}
	}
}
