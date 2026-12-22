package dev.santiagosantofimio.duskholm.entity;

import dev.santiagosantofimio.duskholm.registry.ModSounds;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MarshWispEntity extends FlyingMob {

	private static final int GUIDE_TICKS = 900;
	private static final double WAIT_DISTANCE = 9.0;

	private Vec3 destination;
	private BlockPos goal;
	private Player follower;
	private int guideTicks;

	public MarshWispEntity(EntityType<? extends MarshWispEntity> type, Level level) {
		super(type, level);
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.FOLLOW_RANGE, 16.0);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack offered = player.getItemInHand(hand);
		if (offered.getItem() != ModItems.DUSK_SHARD.get()) {
			return super.mobInteract(player, hand);
		}
		if (level instanceof ServerLevel serverLevel) {
			BlockPos found = nearestChest(serverLevel);
			if (found == null) {
				player.displayClientMessage(new TranslatableComponent("message.duskholm.wisp_lost"), true);
				return InteractionResult.CONSUME;
			}
			if (!player.abilities.instabuild) {
				offered.shrink(1);
			}
			goal = found;
			follower = player;
			guideTicks = GUIDE_TICKS;
			playSound(SoundEvents.NOTE_BLOCK_CHIME, 1.5F, 0.8F);
			player.displayClientMessage(new TranslatableComponent("message.duskholm.wisp_guides"), true);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	private BlockPos nearestChest(ServerLevel serverLevel) {
		BlockPos found = null;
		ChunkPos centre = new ChunkPos(blockPosition());
		for (int x = -8; x <= 8; x++) {
			for (int z = -8; z <= 8; z++) {
				LevelChunk chunk = serverLevel.getChunkSource().getChunkNow(centre.x + x, centre.z + z);
				if (chunk == null) {
					continue;
				}
				for (BlockPos pos : chunk.getBlockEntities().keySet()) {
					if (chunk.getBlockEntities().get(pos) instanceof ChestBlockEntity && pos.distSqr(blockPosition()) > 100.0
							&& (found == null || pos.distSqr(blockPosition()) < found.distSqr(blockPosition()))) {
						found = pos.immutable();
					}
				}
			}
		}
		return found;
	}

	public boolean isGuiding() {
		return guideTicks > 0;
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		double speed = 0.07;
		if (guideTicks > 0 && follower != null && follower.isAlive() && follower.level == level) {
			guideTicks--;
			speed = 0.28;
			Vec3 way = new Vec3(goal.getX() - getX(), 0.0, goal.getZ() - getZ());
			if (way.lengthSqr() < 64.0) {
				guideTicks = 0;
			} else if (distanceTo(follower) > WAIT_DISTANCE) {
				destination = follower.position().add(way.normalize().scale(4.0)).add(0.0, 2.0, 0.0);
			} else {
				destination = position().add(way.normalize().scale(5.0)).add(0.0, follower.getY() + 2.0 - getY(), 0.0);
			}
			if (level instanceof ServerLevel serverLevel && tickCount % 3 == 0) {
				serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 1, 0.1, 0.1, 0.1, 0.0);
			}
		} else if (destination == null || destination.distanceToSqr(position()) < 1.0 || tickCount % 100 == 0) {
			destination = wanderPoint();
		}
		Vec3 wanted = destination.subtract(position()).normalize().scale(speed);
		setDeltaMovement(getDeltaMovement().add(wanted.subtract(getDeltaMovement()).scale(0.2)));
	}

	private Vec3 wanderPoint() {
		BlockPos pos = blockPosition().offset(random.nextInt(11) - 5, random.nextInt(5) - 2, random.nextInt(11) - 5);
		if (level.isEmptyBlock(pos.below(3))) {
			pos = pos.below();
		}
		return Vec3.atCenterOf(level.isEmptyBlock(pos) ? pos : blockPosition().above(2));
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.MARSH_WISP.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.MARSH_WISP.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.MARSH_WISP.death().get();
	}
}
