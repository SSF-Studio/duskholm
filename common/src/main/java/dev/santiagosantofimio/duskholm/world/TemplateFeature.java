package dev.santiagosantofimio.duskholm.world;

import net.minecraft.world.level.ChunkPos;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class TemplateFeature extends Feature<TemplateConfig> {

	private static final int FOUNDATION_DEPTH = 12;

	public TemplateFeature() {
		super(TemplateConfig.CODEC);
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, Random random, BlockPos pos, TemplateConfig config) {
		ServerLevel serverLevel = level.getLevel();
		StructureTemplate template = serverLevel.getServer().getStructureManager().get(new ResourceLocation(config.template));
		if (template == null) {
			return false;
		}
		Vec3i size = template.getSize();
		int x0 = pos.getX() & ~15;
		int z0 = pos.getZ() & ~15;
		if (!isChosenChunk(level.getSeed(), x0 >> 4, z0 >> 4, config)) {
			return false;
		}
		if (!level.getChunk(x0 >> 4, z0 >> 4).getBlockEntitiesPos().isEmpty()) {
			return false;
		}
		int[][] samples = {
				{0, 0}, {size.getX() - 1, 0}, {0, size.getZ() - 1}, {size.getX() - 1, size.getZ() - 1},
				{size.getX() / 2, size.getZ() / 2}};
		int low = Integer.MAX_VALUE;
		int high = Integer.MIN_VALUE;
		for (int[] sample : samples) {
			int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x0 + sample[0], z0 + sample[1]);
			if (y <= 1) {
				return false;
			}
			low = Math.min(low, y);
			high = Math.max(high, y);
		}
		if (high - low > config.maxSlope || low + size.getY() + 2 >= level.getMaxBuildHeight()) {
			return false;
		}
		BlockPos origin = new BlockPos(x0, low - 1, z0);
		for (int dx = 0; dx < size.getX(); dx++) {
			for (int dz = 0; dz < size.getZ(); dz++) {
				for (int dy = 1; dy <= FOUNDATION_DEPTH; dy++) {
					BlockPos below = origin.offset(dx, -dy, dz);
					if (!level.getBlockState(below).isAir()) {
						break;
					}
					level.setBlock(below, ModBlocks.DUSK_STONE.get().defaultBlockState(), 2);
				}
			}
		}
		StructurePlaceSettings settings = new StructurePlaceSettings();
		return template.placeInWorld(level, origin, origin, settings, random, 2);
	}

	private static boolean isChosenChunk(long seed, int chunkX, int chunkZ, TemplateConfig config) {
		ChunkPos chosen = chosenChunk(seed, Math.floorDiv(chunkX, config.spacing), Math.floorDiv(chunkZ, config.spacing), config);
		return chunkX == chosen.x && chunkZ == chosen.z;
	}

	static ChunkPos chosenChunk(long seed, int regionX, int regionZ, TemplateConfig config) {
		WorldgenRandom spread = new WorldgenRandom();
		spread.setLargeFeatureWithSalt(seed, regionX, regionZ, config.salt);
		int offsetX = spread.nextInt(config.spacing - config.separation);
		int offsetZ = spread.nextInt(config.spacing - config.separation);
		return new ChunkPos(regionX * config.spacing + offsetX, regionZ * config.spacing + offsetZ);
	}
}
