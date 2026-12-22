package dev.santiagosantofimio.duskholm.world;

import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.entity.MistSpiderlingEntity;
import dev.santiagosantofimio.duskholm.entity.ShadeEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class EclipseBrood {

	private static final int TOUCH_INTERVAL = 20;
	private static final double TOUCH_RANGE = 40.0;
	private static final float SHARD_CHANCE = 0.6F;
	private static final float FRAGMENT_CHANCE = 0.4F;
	private static final float INGOT_CHANCE = 0.1F;
	private static final int SPOT_ATTEMPTS = 10;
	private static final int NEAREST = 12;
	private static final int FARTHEST = 24;
	private static final int REACH_UP = 8;
	private static final int REACH_DOWN = 12;
	private static final int SPIDERLING_ONE_IN = 4;

	private EclipseBrood() {
	}

	public static void tick(ServerLevel level, List<ServerPlayer> players, Set<Monster> touched, int age) {
		reward(level, touched);
		boolean touches = age % TOUCH_INTERVAL == 0;
		boolean spawns = age % DuskholmConfig.get().eclipseSpawnIntervalTicks() == 0 && level.getDifficulty() != Difficulty.PEACEFUL
				&& SkyBridge.mobsMaySpawn(level);
		if (!touches && !spawns) {
			return;
		}
		for (ServerPlayer player : players) {
			List<Monster> nearby = level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(TOUCH_RANGE));
			touched.addAll(nearby);
			if (spawns && !player.isSpectator() && nearby.size() < DuskholmConfig.get().eclipseCreatureCap()) {
				BlockPos spot = spotNear(level, player.blockPosition());
				if (spot != null) {
					spawn(level, spot, player);
				}
			}
		}
	}

	public static void reward(ServerLevel level, Set<Monster> touched) {
		Iterator<Monster> monsters = touched.iterator();
		while (monsters.hasNext()) {
			Monster monster = monsters.next();
			if (monster.isDeadOrDying()) {
				if (monster.getKillCredit() instanceof Player) {
					drop(level, monster, ModItems.DUSK_SHARD.get(), SHARD_CHANCE);
					drop(level, monster, ModItems.STAR_FRAGMENT.get(), FRAGMENT_CHANCE);
					drop(level, monster, ModItems.DUSKITE_INGOT.get(), INGOT_CHANCE);
				}
				monsters.remove();
			} else if (monster.isRemoved()) {
				monsters.remove();
			}
		}
	}

	private static void drop(ServerLevel level, Monster monster, Item item, float chance) {
		if (level.getRandom().nextFloat() < chance) {
			ItemEntity bonus = new ItemEntity(level, monster.getX(), monster.getY() + 0.4, monster.getZ(), new ItemStack(item));
			bonus.setDefaultPickUpDelay();
			level.addFreshEntity(bonus);
		}
	}

	public static void spawn(ServerLevel level, BlockPos spot, LivingEntity prey) {
		SkyBridge.farParticles(level, ParticleTypes.PORTAL, Vec3.atBottomCenterOf(spot), 24, 0.4, 0.2);
		if (level.getRandom().nextInt(SPIDERLING_ONE_IN) == 0) {
			MistSpiderlingEntity.hatch(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, prey);
			return;
		}
		ShadeEntity shade = ModEntities.SHADE.get().create(level, EntitySpawnReason.MOB_SUMMONED);
		if (shade != null) {
			shade.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
			shade.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), EntitySpawnReason.MOB_SUMMONED, null);
			level.addFreshEntity(shade);
		}
	}

	private static BlockPos spotNear(ServerLevel level, BlockPos origin) {
		for (int attempt = 0; attempt < SPOT_ATTEMPTS; attempt++) {
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
			int distance = NEAREST + level.getRandom().nextInt(FARTHEST - NEAREST + 1);
			BlockPos top = origin.offset((int) Math.round(Math.cos(angle) * distance), REACH_UP, (int) Math.round(Math.sin(angle) * distance));
			if (!level.hasChunkAt(top)) {
				continue;
			}
			for (int drop = 0; drop <= REACH_UP + REACH_DOWN; drop++) {
				BlockPos feet = top.below(drop);
				if (isFree(level, feet) && isFree(level, feet.above())) {
					BlockState floor = level.getBlockState(feet.below());
					if (floor.isFaceSturdy(level, feet.below(), Direction.UP)) {
						return feet;
					}
				}
			}
		}
		return null;
	}

	private static boolean isFree(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
	}
}
