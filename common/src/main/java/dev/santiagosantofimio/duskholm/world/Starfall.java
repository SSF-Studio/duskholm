package dev.santiagosantofimio.duskholm.world;

import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class Starfall {

	private static final int LANDING_ATTEMPTS = 8;
	private static final int NEAREST = 5;
	private static final int FARTHEST = 22;
	private static final double FALL_HEIGHT = 48.0;
	private static final double FALL_DRIFT = 26.0;
	private static final int FALL_TICKS = 32;
	private static final int STREAK_INTERVAL = 8;
	private static final int STREAK_TICKS = 14;
	private static final int MAX_FLYING = 48;

	private Starfall() {
	}

	public static void tick(ServerLevel level, List<ServerPlayer> players, List<FallingStar> stars, int age) {
		boolean dropsStar = age % DuskholmConfig.get().starfallIntervalTicks() == 0;
		for (ServerPlayer player : players) {
			if (stars.size() >= MAX_FLYING) {
				return;
			}
			if (age % STREAK_INTERVAL == 0) {
				stars.add(streak(level, player));
			}
			if (dropsStar) {
				BlockPos landing = landingNear(level, player.blockPosition());
				if (landing != null) {
					stars.add(towards(level, landing));
				}
			}
		}
	}

	public static FallingStar towards(ServerLevel level, BlockPos landing) {
		Vec3 end = new Vec3(landing.getX() + 0.5, landing.getY() + 0.1, landing.getZ() + 0.5);
		double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
		Vec3 start = end.add(Math.cos(angle) * FALL_DRIFT, FALL_HEIGHT, Math.sin(angle) * FALL_DRIFT);
		return new FallingStar(start, end, FALL_TICKS, true);
	}

	private static FallingStar streak(ServerLevel level, ServerPlayer player) {
		double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
		double distance = 30.0 + level.getRandom().nextDouble() * 50.0;
		Vec3 start = new Vec3(player.getX() + Math.cos(angle) * distance, player.getY() + 40.0 + level.getRandom().nextDouble() * 30.0,
				player.getZ() + Math.sin(angle) * distance);
		double heading = level.getRandom().nextDouble() * Math.PI * 2.0;
		return new FallingStar(start, start.add(Math.cos(heading) * 24.0, -14.0, Math.sin(heading) * 24.0), STREAK_TICKS, false);
	}

	public static BlockPos landingNear(ServerLevel level, BlockPos origin) {
		for (int attempt = 0; attempt < LANDING_ATTEMPTS; attempt++) {
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
			int distance = NEAREST + level.getRandom().nextInt(FARTHEST - NEAREST + 1);
			BlockPos column = origin.offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance));
			if (!level.hasChunkAt(column)) {
				continue;
			}
			BlockPos landing = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
			if (landing.getY() > GeyserLaunch.ISLANDS_BOTTOM && level.getFluidState(landing.below()).isEmpty()) {
				return landing;
			}
		}
		return null;
	}
}
