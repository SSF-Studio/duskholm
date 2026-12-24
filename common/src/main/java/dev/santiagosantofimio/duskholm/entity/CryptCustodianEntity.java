package dev.santiagosantofimio.duskholm.entity;

import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CryptCustodianEntity extends Monster {

	private static final int SLAM_INTERVAL_TICKS = 110;
	private static final int SLAM_WINDUP_TICKS = 20;
	private static final double SLAM_RADIUS = 5.0;
	private static final int SUMMON_INTERVAL_TICKS = 260;
	private static final int SHADE_CAP = 3;

	private final ServerBossEvent bossEvent = new ServerBossEvent(java.util.UUID.randomUUID(), getDisplayName(), BossEvent.BossBarColor.PURPLE,
			BossEvent.BossBarOverlay.NOTCHED_10);
	private final NearbyBossBar nearbyBar = new NearbyBossBar(this, bossEvent, BossBarRange.CUSTODIAN);

	private int slamCooldown = SLAM_INTERVAL_TICKS;
	private int slamWindup = -1;
	private int summonCooldown = 80;

	public CryptCustodianEntity(EntityType<? extends CryptCustodianEntity> type, Level level) {
		super(type, level);
		xpReward = 25;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		DuskholmConfig config = DuskholmConfig.get();
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, config.custodianHealth())
				.add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ATTACK_DAMAGE, config.custodianDamage())
				.add(Attributes.FOLLOW_RANGE, 24.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.ARMOR, 6.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
		goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.6));
		goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
		goalSelector.addGoal(4, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	public boolean isSlamming() {
		return slamWindup >= 0;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		nearbyBar.watch(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		nearbyBar.unwatch(player);
	}

	public boolean showsBossBarTo(ServerPlayer player) {
		return bossEvent.getPlayers().contains(player);
	}

	@Override
	public void setCustomName(Component name) {
		super.setCustomName(name);
		bossEvent.setName(getDisplayName());
	}

	@Override
	protected void customServerAiStep(ServerLevel serverLevel) {
		super.customServerAiStep(serverLevel);
		bossEvent.setProgress(getHealth() / getMaxHealth());
		nearbyBar.tick();
		if (getTarget() == null) {
			return;
		}
		tickSlam(serverLevel);
		tickSummon(serverLevel);
	}

	private void tickSlam(ServerLevel level) {
		if (slamWindup >= 0) {
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 6, 1.2, 0.1, 1.2, 0.02);
			if (--slamWindup < 0) {
				slam(level);
				slamCooldown = SLAM_INTERVAL_TICKS;
			}
			return;
		}
		if (--slamCooldown <= 0 && distanceTo(getTarget()) < SLAM_RADIUS + 1.0) {
			slamWindup = SLAM_WINDUP_TICKS;
			level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0F, 0.6F);
		}
	}

	private void slam(ServerLevel level) {
		level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.8F, 0.7F);
		level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 6, 1.5, 0.1, 1.5, 0.0);
		for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SLAM_RADIUS, 1.0, SLAM_RADIUS),
				entity -> entity != this && !(entity instanceof CryptCustodianEntity))) {
			Vec3 push = victim.position().subtract(position()).normalize().scale(0.9);
			victim.hurtServer(level, damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F);
			victim.setDeltaMovement(push.x, 0.5, push.z);
			victim.syncVelocity = true;
			victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
		}
	}

	private void tickSummon(ServerLevel level) {
		if (getHealth() >= getMaxHealth() * 0.5F || --summonCooldown > 0) {
			return;
		}
		summonCooldown = SUMMON_INTERVAL_TICKS;
		int nearby = level.getEntitiesOfClass(ShadeEntity.class, getBoundingBox().inflate(20.0)).size();
		for (int i = 0; i < 2 && nearby + i < SHADE_CAP; i++) {
			ShadeEntity shade = ModEntities.SHADE.get().create(level, EntitySpawnReason.MOB_SUMMONED);
			if (shade != null) {
				shade.snapTo(getX() + random.nextInt(7) - 3, getY(), getZ() + random.nextInt(7) - 3, random.nextFloat() * 360.0F, 0.0F);
				shade.finalizeSpawn(level, level.getCurrentDifficultyAt(shade.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
				shade.setTarget(getTarget());
				level.addFreshEntity(shade);
			}
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return super.hurtServer(level, source, isSlamming() ? amount * 0.5F : amount);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.CRYPT_CUSTODIAN.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.CRYPT_CUSTODIAN.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.CRYPT_CUSTODIAN.death().get();
	}
}
