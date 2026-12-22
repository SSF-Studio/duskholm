package dev.santiagosantofimio.duskholm.entity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DuskRayEntity extends Mob {

	private static final double CRUISE_SPEED = 0.18;
	private static final double RESCUE_SPEED = 0.9;
	private static final double RESCUE_RANGE = 32.0;
	private static final float RESCUE_FALL = 6.0F;
	private static final int RESCUE_COOLDOWN = 400;
	private static final int SLOW_FALL_TICKS = 300;

	private Vec3 destination;
	private int rescueCooldown;

	public DuskRayEntity(EntityType<? extends DuskRayEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	public void travel(Vec3 input) {
		travelFlying(input, 0.02F);
	}

	@Override
	protected void checkFallDamage(double distance, boolean onGround, BlockState state, BlockPos pos) {
	}

	@Override
	protected void customServerAiStep(ServerLevel serverWorld) {
		super.customServerAiStep(serverWorld);
		if (rescueCooldown > 0) {
			rescueCooldown--;
		}
		Player falling = rescueCooldown == 0 ? fallingPlayer() : null;
		double speed = CRUISE_SPEED;
		if (falling != null) {
			destination = falling.position().add(falling.getDeltaMovement().scale(4.0));
			speed = RESCUE_SPEED;
			if (distanceToSqr(falling) < 12.0) {
				falling.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALL_TICKS, 0));
				falling.resetFallDistance();
				playSound(ModSounds.GLIMMERHEN.ambient().get(), 1.2F, 0.5F);
				rescueCooldown = RESCUE_COOLDOWN;
				destination = null;
			}
		} else if (destination == null || destination.distanceToSqr(position()) < 6.0 || horizontalCollision || tickCount % 200 == 0) {
			destination = wanderPoint();
		}
		if (destination == null) {
			return;
		}
		Vec3 wanted = destination.subtract(position()).normalize().scale(speed);
		setDeltaMovement(getDeltaMovement().lerp(wanted, falling != null ? 0.3 : 0.05));
		Vec3 motion = getDeltaMovement();
		if (motion.horizontalDistanceSqr() > 1.0E-4) {
			setYRot((float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0F);
			yBodyRot = getYRot();
			yHeadRot = getYRot();
		}
	}

	private Player fallingPlayer() {
		for (Player player : level().players()) {
			if (!player.isSpectator() && !player.isCreative() && !player.onGround() && player.fallDistance > RESCUE_FALL
					&& !player.hasEffect(MobEffects.SLOW_FALLING) && distanceToSqr(player) < RESCUE_RANGE * RESCUE_RANGE) {
				return player;
			}
		}
		return null;
	}

	private Vec3 wanderPoint() {
		for (int attempt = 0; attempt < 8; attempt++) {
			BlockPos pos = blockPosition().offset(random.nextInt(33) - 16, random.nextInt(11) - 4, random.nextInt(33) - 16);
			if (level().isEmptyBlock(pos) && level().isEmptyBlock(pos.below(3))) {
				return Vec3.atCenterOf(pos);
			}
		}
		return position().add(0.0, 6.0, 0.0);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.DUSK_RAY.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.DUSK_RAY.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.DUSK_RAY.death().get();
	}

	@Override
	public float getVoicePitch() {
		return 0.55F;
	}
}
