package dev.santiagosantofimio.duskholm.world.feature;

import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import java.util.Random;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class HangingVinesFeature extends Feature<NoneFeatureConfiguration> {

	private static final int ATTEMPTS = 40;
	private static final int TOP = 200;

	public HangingVinesFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, Random random, BlockPos base,
			NoneFeatureConfiguration config) {
		BlockPos corner = base;
		boolean placed = false;
		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(corner.getX() + random.nextInt(16), TOP,
					corner.getZ() + random.nextInt(16));
			boolean ceiling = false;
			for (int y = TOP; y > 1; y--) {
				pos.setY(y);
				boolean empty = level.isEmptyBlock(pos);
				if (empty && ceiling) {
					if (isCryptCeiling(level.getBlockState(pos.above()).getBlock()) || isCryptCeiling(level.getBlockState(pos.above(2)).getBlock())) {
						break;
					}
					Vines.hang(level, ModBlocks.LANTERN_VINE.get(), pos.immutable(), 2 + random.nextInt(6));
					placed = true;
					break;
				}
				ceiling = !empty && level.getBlockState(pos).getMaterial().isSolid();
			}
		}
		return placed;
	}

	private static boolean isCryptCeiling(Block block) {
		return block == Blocks.POLISHED_BLACKSTONE_BRICKS || block == Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS
				|| block == Blocks.POLISHED_BLACKSTONE || block == Blocks.CHISELED_POLISHED_BLACKSTONE;
	}
}
