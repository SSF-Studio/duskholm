package dev.santiagosantofimio.duskholm.world;

import net.minecraft.network.chat.TranslatableComponent;
import java.util.Arrays;
import java.util.Comparator;
import java.util.ArrayList;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.biome.Biome;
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

	public static final List<String> TARGETS = Arrays.asList("watchtower", "ruined_library", "sunken_graveyard", "matriarch_nest", "fortress", "mist_lair");
	private static final byte SCALE = 2;
	private static final int MAX_VISITS = 12;

	private StarMaps() {
	}

	public static BlockPos find(ServerLevel level, BlockPos origin, String target, int radius, boolean unvisited) {
		Registry<ConfiguredFeature<?, ?>> features = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY);
		ConfiguredFeature<?, ?> feature = features.get(DuskholmMod.id(target));
		if (feature == null || !(feature.config instanceof TemplateConfig)) {
			return null;
		}
		TemplateConfig config = (TemplateConfig) feature.config;
		ChunkPos centre = new ChunkPos(origin);
		List<ChunkPos> candidates = new ArrayList<>();
		for (int regionX = Math.floorDiv(centre.x - radius, config.spacing); regionX <= Math.floorDiv(centre.x + radius, config.spacing); regionX++) {
			for (int regionZ = Math.floorDiv(centre.z - radius, config.spacing); regionZ <= Math.floorDiv(centre.z + radius, config.spacing); regionZ++) {
				ChunkPos chunk = TemplateFeature.chosenChunk(level.getSeed(), regionX, regionZ, config);
				if (Math.max(Math.abs(chunk.x - centre.x), Math.abs(chunk.z - centre.z)) <= radius && isPossible(level, chunk, target, features)) {
					candidates.add(chunk);
				}
			}
		}
		candidates.sort(Comparator.comparingInt(chunk -> (chunk.x - centre.x) * (chunk.x - centre.x) + (chunk.z - centre.z) * (chunk.z - centre.z)));
		for (ChunkPos chunk : candidates.subList(0, Math.min(MAX_VISITS, candidates.size()))) {
			BlockPos chest = StarChests.unopened(level, chunk, target);
			if (chest != null) {
				return chest;
			}
		}
		return null;
	}

	private static boolean isPossible(ServerLevel level, ChunkPos chunk, String target, Registry<ConfiguredFeature<?, ?>> features) {
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		int x = chunk.getMinBlockX();
		int z = chunk.getMinBlockZ();
		if (generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG) <= 1) {
			return false;
		}
		Biome biome = generator.getBiomeSource().getNoiseBiome((x >> 2) + 2, 2, (z >> 2) + 2);
		return biome.getGenerationSettings().features().stream()
				.anyMatch(step -> step.stream().anyMatch(entry -> DuskholmMod.id(target).equals(features.getKey(entry.get()))));
	}

	public static ItemStack chart(ServerLevel level, BlockPos place, String target) {
		ItemStack map = MapItem.create(level, place.getX(), place.getZ(), SCALE, true, true);
		StarChart.draw(level, MapItem.getSavedData(map, level));
		MapItemSavedData.addTargetDecoration(map, place, "+", MapDecoration.Type.RED_X);
		map.setHoverName(new TranslatableComponent("map.duskholm." + target));
		return map;
	}
}
