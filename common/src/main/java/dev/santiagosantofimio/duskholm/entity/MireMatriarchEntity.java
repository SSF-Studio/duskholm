package dev.santiagosantofimio.duskholm.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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

public class MireMatriarchEntity extends Monster {

	private static final int TONGUE_COOLDOWN = 90;
	private int tongueCooldown = 60;
	private static final int SUMMON_INTERVAL_TICKS = 300;
	private static final int LURKER_CAP = 4;
	private static final int SLOW_TICKS = 60;

	private final ServerBossEvent bossEvent = new ServerBossEvent(UUID.randomUUID(), getDisplayName(), BossEvent.BossBarColor.GREEN,
			BossEvent.BossBarOverlay.PROGRESS);
	private final NearbyBossBar nearbyBar = new NearbyBossBar(this, bossEvent, BossBarRange.MATRIARCH);
	private int summonCooldown = 40;

	public MireMatriarchEntity(EntityType<? extends MireMatriarchEntity> type, Level level) {
		super(type, level);
		xpReward = 40;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		DuskholmConfig config = DuskholmConfig.get();
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, config.matriarchHealth())
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.ATTACK_DAMAGE, config.matriarchDamage())
				.add(Attributes.FOLLOW_RANGE, 24.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.ARMOR, 4.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
		goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7));
		goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
		goalSelector.addGoal(4, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hurt = super.doHurtTarget(level, target);
		if (hurt && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 1), this);
		}
		return hurt;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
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
		lashTongue();
		bossEvent.setProgress(getHealth() / getMaxHealth());
		nearbyBar.tick();
		if (getTarget() == null || getHealth() >= getMaxHealth() * 0.5F) {
			return;
		}
		if (--summonCooldown > 0) {
			return;
		}
		summonCooldown = SUMMON_INTERVAL_TICKS;
		int nearby = serverLevel.getEntitiesOfClass(MireLurkerEntity.class, getBoundingBox().inflate(20.0)).size();
		for (int i = 0; i < 2 && nearby + i < LURKER_CAP; i++) {
			MireLurkerEntity lurker = ModEntities.MIRE_LURKER.get().create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
			if (lurker != null) {
				lurker.snapTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360.0F, 0.0F);
				lurker.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(lurker.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
				lurker.setTarget(getTarget());
				serverLevel.addFreshEntity(lurker);
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.MIRE_MATRIARCH.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.MIRE_MATRIARCH.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.MIRE_MATRIARCH.death().get();
	}

	private void lashTongue() {
		LivingEntity target = getTarget();
		if (tongueCooldown > 0) {
			tongueCooldown--;
			return;
		}
		if (target == null || distanceTo(target) < 5.0 || distanceTo(target) > 16.0 || !hasLineOfSight(target)) {
			return;
		}
		tongueCooldown = TONGUE_COOLDOWN;
		Vec3 pull = position().subtract(target.position()).normalize().scale(1.8).add(0.0, 0.35, 0.0);
		target.setDeltaMovement(pull);
		target.syncVelocity = true;
		playSound(ModSounds.MIRE_MATRIARCH.hurt().get(), 1.5F, 1.4F);
		if (level() instanceof ServerLevel serverLevel) {
			Vec3 mouth = position().add(0.0, 1.0, 0.0);
			Vec3 line = target.position().add(0.0, 1.0, 0.0).subtract(mouth);
			for (int i = 1; i <= 14; i++) {
				Vec3 point = mouth.add(line.scale(i / 14.0));
				serverLevel.sendParticles(ParticleTypes.ITEM_SLIME, point.x, point.y, point.z, 2, 0.05, 0.05, 0.05, 0.0);
			}
		}
	}
}
