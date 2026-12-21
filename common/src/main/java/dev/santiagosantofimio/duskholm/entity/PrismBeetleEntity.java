package dev.santiagosantofimio.duskholm.entity;

import net.minecraft.server.level.ServerLevel;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class PrismBeetleEntity extends PathfinderMob {

	private static final EntityDataAccessor<Boolean> CURLED = SynchedEntityData.defineId(PrismBeetleEntity.class, EntityDataSerializers.BOOLEAN);
	private static final int CURL_TICKS = 80;
	private static final float SHELL_PROTECTION = 0.25F;

	private int curlTicks;

	public PrismBeetleEntity(EntityType<? extends PrismBeetleEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 18.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.9) {
			@Override
			public boolean canUse() {
				return !isCurled() && super.canUse();
			}
		});
		goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(3, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(CURLED, false);
	}

	public boolean isCurled() {
		return entityData.get(CURLED);
	}

	@Override
	public boolean hurtServer(ServerLevel serverWorld, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_PROJECTILE)) {
			playSound(SoundEvents.AMETHYST_BLOCK.hitSound().orElseThrow(), 1.5F, 1.4F);
			return false;
		}
		float taken = isCurled() ? amount * SHELL_PROTECTION : amount;
		if (isCurled() && source.getDirectEntity() instanceof LivingEntity attacker) {
			attacker.knockback(0.8, getX() - attacker.getX(), getZ() - attacker.getZ(), source, 0.0F);
			attacker.syncVelocity = true;
		}
		boolean hurt = super.hurtServer(serverWorld, source, taken);
		if (hurt) {
			curlTicks = CURL_TICKS;
			entityData.set(CURLED, true);
			getNavigation().stop();
		}
		return hurt;
	}

	@Override
	protected void customServerAiStep(ServerLevel serverWorld) {
		super.customServerAiStep(serverWorld);
		if (curlTicks > 0 && --curlTicks == 0) {
			entityData.set(CURLED, false);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.GLOOMHORN.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.AMETHYST_BLOCK.breakSound().orElseThrow().value();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GLOOMHORN.death().get();
	}

	@Override
	public float getVoicePitch() {
		return 1.8F;
	}
}
