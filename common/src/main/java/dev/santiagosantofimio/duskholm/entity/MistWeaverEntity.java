package dev.santiagosantofimio.duskholm.entity;

import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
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
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MistWeaverEntity extends Monster {

	private static final int MIST_INTERVAL_TICKS = 160;
	private static final int MIST_WINDUP_TICKS = 24;
	private static final double MIST_RADIUS = 12.0;
	private static final int WEB_INTERVAL_TICKS = 90;
	private static final double WEB_MIN_RANGE = 5.0;
	private static final double WEB_MAX_RANGE = 18.0;
	private static final int BROOD_INTERVAL_TICKS = 240;
	private static final int BROOD_CAP = 4;

	private final ServerBossEvent bossEvent = new ServerBossEvent(java.util.UUID.randomUUID(), getDisplayName(), BossEvent.BossBarColor.WHITE,
			BossEvent.BossBarOverlay.NOTCHED_12);

	private int mistCooldown = MIST_INTERVAL_TICKS;
	private int mistWindup = -1;
	private int webCooldown = WEB_INTERVAL_TICKS;
	private int broodCooldown = 100;

	public MistWeaverEntity(EntityType<? extends MistWeaverEntity> type, Level level) {
		super(type, level);
		xpReward = 40;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		DuskholmConfig config = DuskholmConfig.get();
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, config.weaverHealth())
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, config.weaverDamage())
				.add(Attributes.FOLLOW_RANGE, 32.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
				.add(Attributes.ARMOR, 4.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
		goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7));
		goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
		goalSelector.addGoal(4, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	public boolean isPulsing() {
		return mistWindup >= 0;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossEvent.removePlayer(player);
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
		if (getTarget() == null) {
			return;
		}
		tickMist(serverLevel);
		tickWeb(serverLevel);
		tickBrood(serverLevel);
	}

	private void tickMist(ServerLevel level) {
		if (mistWindup >= 0) {
			level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.4, getZ(), 10, MIST_RADIUS * 0.3, 0.2, MIST_RADIUS * 0.3, 0.01);
			if (--mistWindup < 0) {
				pulse(level);
				mistCooldown = MIST_INTERVAL_TICKS;
			}
			return;
		}
		if (--mistCooldown <= 0) {
			mistWindup = MIST_WINDUP_TICKS;
			level.playSound(null, blockPosition(), SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.4F, 0.5F);
		}
	}

	private void pulse(ServerLevel level) {
		level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.6F, 1.4F);
		level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 1.0, getZ(), 40, MIST_RADIUS * 0.4, 0.8, MIST_RADIUS * 0.4, 0.02);
		for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(MIST_RADIUS),
				entity -> entity != this && !(entity instanceof CaveSpider) && !(entity instanceof MistWeaverEntity))) {
			victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), this);
			victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0), this);
			victim.hurtServer(level, damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.4F);
		}
	}

	private void tickWeb(ServerLevel level) {
		if (--webCooldown > 0) {
			return;
		}
		LivingEntity target = getTarget();
		if (target == null) {
			return;
		}
		double distance = distanceTo(target);
		if (distance < WEB_MIN_RANGE || distance > WEB_MAX_RANGE || !getSensing().hasLineOfSight(target)) {
			return;
		}
		webCooldown = WEB_INTERVAL_TICKS;
		level.playSound(null, blockPosition(), SoundEvents.SPIDER_HURT, SoundSource.HOSTILE, 1.0F, 1.6F);
		Vec3 pull = position().subtract(target.position()).normalize().scale(1.1);
		target.setDeltaMovement(pull.x, 0.35, pull.z);
		target.syncVelocity = true;
		target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), this);
		Vec3 from = position().add(0.0, getEyeHeight(), 0.0);
		Vec3 to = target.position().add(0.0, target.getEyeHeight(), 0.0);
		for (int i = 1; i <= 12; i++) {
			Vec3 point = from.add(to.subtract(from).scale(i / 12.0));
			level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0.0);
		}
	}

	private void tickBrood(ServerLevel level) {
		if (getHealth() >= getMaxHealth() * 0.5F || --broodCooldown > 0) {
			return;
		}
		broodCooldown = BROOD_INTERVAL_TICKS;
		int nearby = level.getEntitiesOfClass(CaveSpider.class, getBoundingBox().inflate(20.0)).size();
		for (int i = 0; i < 2 && nearby + i < BROOD_CAP; i++) {
			CaveSpider spider = net.minecraft.world.entity.EntityTypes.CAVE_SPIDER.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (spider != null) {
				spider.snapTo(getX() + random.nextInt(7) - 3, getY(), getZ() + random.nextInt(7) - 3, random.nextFloat() * 360.0F, 0.0F);
				spider.finalizeSpawn(level, level.getCurrentDifficultyAt(spider.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
				spider.setTarget(getTarget());
				level.addFreshEntity(spider);
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SPIDER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SPIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SPIDER_DEATH;
	}
}
