package dev.santiagosantofimio.duskholm.world;

import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class SilkHook {

	private static final double PARTICLE_SPACING = 0.8;
	private static final double EYE_HEIGHT = 1.62;
	private static final double CLEARANCE = 0.9;
	private static final double FACE_GAP = 0.45;
	private static final int LEDGE_SEARCH = 3;
	private static final Map<UUID, Flight> FLIGHTS = new ConcurrentHashMap<>();

	private SilkHook() {
	}

	public static boolean cast(ServerLevel level, Player player) {
		if (player.isPassenger()) {
			return false;
		}
		Vec3 eye = player.getEyePosition(1.0F);
		Vec3 end = eye.add(player.getViewVector(1.0F).scale(DuskholmConfig.get().silkHookRange()));
		BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (hit.getType() != HitResult.Type.BLOCK || !level.getWorldBorder().isWithinBounds(hit.getBlockPos())) {
			return false;
		}
		Flight flight = plan(level, hit, player);
		FLIGHTS.put(player.getUUID(), flight);
		player.stopFallFlying();
		pull(player, flight.goal);
		drawLine(level, eye, flight.anchor);
		return true;
	}

	private static Flight plan(ServerLevel level, BlockHitResult hit, Player player) {
		Vec3 anchor = hit.getLocation();
		Direction face = hit.getDirection();
		if (face == Direction.UP) {
			return new Flight(level, anchor, anchor.add(0.0, EYE_HEIGHT + CLEARANCE, 0.0), Vec3.ZERO, true, SilkLine.LANDING_LIFT, player);
		}
		if (face == Direction.DOWN) {
			return new Flight(level, anchor, anchor, Vec3.ZERO, false, 0.0, player);
		}
		Vec3 inward = new Vec3(-face.getStepX(), 0.0, -face.getStepZ());
		BlockPos ledge = ledgeAbove(level, hit.getBlockPos(), face);
		if (ledge == null) {
			return new Flight(level, anchor, anchor, inward, false, SilkLine.RELEASE_LIFT, player);
		}
		Vec3 goal = new Vec3(anchor.x - inward.x * FACE_GAP, ledge.getY() + EYE_HEIGHT + CLEARANCE, anchor.z - inward.z * FACE_GAP);
		return new Flight(level, anchor, goal, inward, true, SilkLine.LANDING_LIFT, player);
	}

	private static BlockPos ledgeAbove(ServerLevel level, BlockPos grabbed, Direction face) {
		BlockPos ledge = grabbed;
		for (int step = 0; step < LEDGE_SEARCH; step++) {
			ledge = ledge.above();
			if (hasRoom(level, ledge)) {
				return hasRoom(level, ledge.relative(face)) ? ledge : null;
			}
		}
		return null;
	}

	private static boolean hasRoom(ServerLevel level, BlockPos feet) {
		return isOpen(level, feet) && isOpen(level, feet.above());
	}

	private static boolean isOpen(ServerLevel level, BlockPos pos) {
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	public static boolean isFlying(Player player) {
		return FLIGHTS.containsKey(player.getUUID());
	}

	public static void tick(ServerLevel level, Player player) {
		Flight flight = FLIGHTS.get(player.getUUID());
		if (flight == null || flight.lastTick == level.getGameTime()) {
			return;
		}
		flight.lastTick = level.getGameTime();
		if (flight.level != level || !player.isAlive() || player.isPassenger() || player.isShiftKeyDown()
				|| flight.ended(player.position())) {
			FLIGHTS.remove(player.getUUID());
			return;
		}
		player.fallDistance = 0.0F;
		Vec3 eye = player.getEyePosition(1.0F);
		Vec3 gap = flight.goal.subtract(eye);
		if (SilkLine.arrived(gap.x, gap.y, gap.z, flight.landing)) {
			FLIGHTS.remove(player.getUUID());
			push(player, SilkLine.release(flight.inward.x, flight.inward.z, flight.lift));
			return;
		}
		pull(player, flight.goal);
		if (level.getGameTime() % 3 == 0) {
			drawLine(level, eye, flight.anchor);
		}
	}

	private static void pull(Player player, Vec3 goal) {
		Vec3 gap = goal.subtract(player.getEyePosition(1.0F));
		push(player, SilkLine.pull(gap.x, gap.y, gap.z));
	}

	private static void push(Player player, double[] motion) {
		player.setDeltaMovement(motion[0], motion[1], motion[2]);
		player.syncVelocity = true;
	}

	private static void drawLine(ServerLevel level, Vec3 from, Vec3 to) {
		Vec3 gap = to.subtract(from);
		int steps = Math.max(1, (int) (gap.length() / PARTICLE_SPACING));
		for (int step = 2; step <= steps; step++) {
			Vec3 point = from.add(gap.scale(step / (double) steps));
			level.sendParticles(ParticleTypes.END_ROD, point.x, point.y - 0.2, point.z, 1, 0.0, 0.0, 0.0, 0.0);
		}
	}

	private static final class Flight {

		private final ServerLevel level;
		private final Vec3 anchor;
		private final Vec3 goal;
		private final Vec3 inward;
		private final boolean landing;
		private final double lift;
		private final SilkProgress progress;
		private Vec3 lastPosition;
		private long lastTick = -1L;

		private Flight(ServerLevel level, Vec3 anchor, Vec3 goal, Vec3 inward, boolean landing, double lift, Player player) {
			this.level = level;
			this.anchor = anchor;
			this.goal = goal;
			this.inward = inward;
			this.landing = landing;
			this.lift = lift;
			this.lastPosition = player.position();
			this.progress = new SilkProgress(SilkLine.maxTicks(player.getEyePosition(1.0F).distanceTo(goal)));
		}

		private boolean ended(Vec3 position) {
			double step = position.distanceTo(lastPosition);
			lastPosition = position;
			return progress.ended(step);
		}
	}
}
