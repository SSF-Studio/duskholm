package dev.santiagosantofimio.duskholm.world;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

final class StarChart {

	private static final int SIZE = 128;
	private static final int STEP = 4;
	private static final int SAMPLES = SIZE / STEP + 1;
	private static final int STARS = 220;
	private static final int VOID_DEPTH = 40;
	private static final int CONTOUR = 8;

	private StarChart() {
	}

	static void draw(ServerLevel level, MapItemSavedData map) {
		byte[] sky = sky(map);
		System.arraycopy(sky, 0, map.colors, 0, sky.length);
		map.setDirty();
		CompletableFuture.supplyAsync(() -> heights(level, map)).thenAcceptAsync(heights -> drawIslands(map, sky, heights), level.getServer());
	}

	private static byte[] sky(MapItemSavedData map) {
		Random random = new Random(map.centerX * 31L + map.centerZ);
		byte[] sky = new byte[SIZE * SIZE];
		Arrays.fill(sky, shade(MapColor.COLOR_BLUE, 3));
		for (int star = 0; star < STARS; star++) {
			sky[random.nextInt(sky.length)] = shade(MapColor.SNOW, random.nextInt(3));
		}
		return sky;
	}

	private static void drawIslands(MapItemSavedData map, byte[] sky, float[][] heights) {
		for (int x = 0; x < SIZE; x++) {
			for (int z = 0; z < SIZE; z++) {
				int spot = x + z * SIZE;
				if (heights[x][z] > 0 && map.colors[spot] == sky[spot]) {
					map.setColor(x, z, land(heights, x, z));
				}
			}
		}
	}

	private static byte land(float[][] heights, int x, int z) {
		if (isVoid(heights, x - 1, z) || isVoid(heights, x + 1, z) || isVoid(heights, x, z - 1) || isVoid(heights, x, z + 1)) {
			return shade(MapColor.DIAMOND, 1);
		}
		return shade(MapColor.TERRACOTTA_BLUE, (int) heights[x][z] / CONTOUR % 2 + 1);
	}

	private static boolean isVoid(float[][] heights, int x, int z) {
		return x >= 0 && z >= 0 && x < SIZE && z < SIZE && heights[x][z] <= 0;
	}

	private static float[][] heights(ServerLevel level, MapItemSavedData map) {
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		RandomState noise = level.getChunkSource().randomState();
		int blocks = 1 << map.scale;
		float[][] samples = new float[SAMPLES][SAMPLES];
		for (int x = 0; x < SAMPLES; x++) {
			for (int z = 0; z < SAMPLES; z++) {
				int surface = generator.getFirstFreeHeight(map.centerX + (x * STEP - SIZE / 2) * blocks, map.centerZ + (z * STEP - SIZE / 2) * blocks,
						Heightmap.Types.WORLD_SURFACE_WG, level, noise);
				samples[x][z] = surface > GeyserLaunch.ISLANDS_BOTTOM ? surface - GeyserLaunch.ISLANDS_BOTTOM : -VOID_DEPTH;
			}
		}
		float[][] heights = new float[SIZE][SIZE];
		for (int x = 0; x < SIZE; x++) {
			for (int z = 0; z < SIZE; z++) {
				int column = x / STEP;
				int row = z / STEP;
				float east = x % STEP / (float) STEP;
				float south = z % STEP / (float) STEP;
				float north = samples[column][row] * (1 - east) + samples[column + 1][row] * east;
				float below = samples[column][row + 1] * (1 - east) + samples[column + 1][row + 1] * east;
				heights[x][z] = north * (1 - south) + below * south;
			}
		}
		return heights;
	}

	private static byte shade(MapColor color, int brightness) {
		return (byte) (color.id * 4 + brightness);
	}
}
