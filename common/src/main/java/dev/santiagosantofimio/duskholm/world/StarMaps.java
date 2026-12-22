package dev.santiagosantofimio.duskholm.world;

import net.minecraft.network.chat.TranslatableComponent;
import java.util.Optional;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Registry;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class StarMaps {

	public static final List<String> TARGETS = List.of("watchtower", "ruined_library", "sunken_graveyard", "matriarch_nest", "fortress", "mist_lair");
	private static final byte SCALE = 2;
	private static final int MAX_VISITS = 12;

	private StarMaps() {
	}

	public static BlockPos find(ServerLevel level, BlockPos origin, String target, int radius, boolean unvisited) {
		PlacedFeature feature = level.registryAccess().registryOrThrow(Registry.PLACED_FEATURE_REGISTRY).get(DuskholmMod.id(target));
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		List<BiomeSource.StepFeatureData> steps = generator.getBiomeSource().featuresPerStep();
		for (int step = 0; step < steps.size(); step++) {
			if (steps.get(step).features().contains(feature)) {
				return search(level, generator, new ChunkPos(origin), feature, step, steps.get(step).indexMapping().applyAsInt(feature), target, radius);
			}
		}
		return null;
	}

	private static BlockPos search(ServerLevel level, ChunkGenerator generator, ChunkPos centre, PlacedFeature feature, int step, int index,
			String target, int radius) {
		int visits = 0;
		for (int ring = 0; ring <= radius; ring++) {
			for (int dx = -ring; dx <= ring; dx++) {
				for (int dz = -ring; dz <= ring; dz += Math.abs(dx) == ring ? 1 : ring * 2) {
					ChunkPos chunk = new ChunkPos(centre.x + dx, centre.z + dz);
					if (isChosen(level, generator, chunk, feature, step, index)) {
						BlockPos chest = StarChests.unopened(level, chunk, target);
						if (chest != null || ++visits >= MAX_VISITS) {
							return chest;
						}
					}
				}
			}
		}
		return null;
	}

	private static boolean isChosen(ServerLevel level, ChunkGenerator generator, ChunkPos chunk, PlacedFeature feature, int step, int index) {
		WorldgenRandom random = new WorldgenRandom(new XoroshiroRandomSource(RandomSupport.seedUniquifier()));
		long decoration = random.setDecorationSeed(level.getSeed(), chunk.getMinBlockX(), chunk.getMinBlockZ());
		random.setFeatureSeed(decoration, index, step);
		PlacementContext context = new PlacementContext(level, generator, Optional.of(feature));
		BlockPos corner = new BlockPos(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ());
		Optional<BlockPos> passed = feature.placement().get(0).getPositions(context, random, corner).findFirst();
		if (passed.isEmpty()) {
			return false;
		}
		BlockPos spot = feature.placement().get(1).getPositions(context, random, passed.get()).findFirst().orElse(corner);
		int surface = generator.getBaseHeight(spot.getX(), spot.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level);
		return surface > GeyserLaunch.ISLANDS_BOTTOM
				&& generator.getNoiseBiome(spot.getX() >> 2, surface >> 2, spot.getZ() >> 2).value().getGenerationSettings().hasFeature(feature);
	}

	public static ItemStack chart(ServerLevel level, BlockPos place, String target) {
		ItemStack map = MapItem.create(level, place.getX(), place.getZ(), SCALE, true, true);
		StarChart.draw(level, MapItem.getSavedData(map, level));
		MapItemSavedData.addTargetDecoration(map, place, "+", MapDecoration.Type.RED_X);
		map.setHoverName(new TranslatableComponent("map.duskholm." + target));
		return map;
	}
}
