package dev.santiagosantofimio.duskholm.entity;

import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.world.DuskholmSavedData;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;

public class DuskSovereignEntity extends Monster {

	private final ServerBossEvent bossEvent = new ServerBossEvent(UUID.randomUUID(), getDisplayName(), BossEvent.BossBarColor.PURPLE,
			BossEvent.BossBarOverlay.PROGRESS);
	private final NearbyBossBar nearbyBar = new NearbyBossBar(this, bossEvent, BossBarRange.SOVEREIGN);
	private int summonCooldown = 200;

	public DuskSovereignEntity(EntityType<? extends DuskSovereignEntity> type, Level level) {
		super(type, level);
		xpReward = 100;
		setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		DuskholmConfig config = DuskholmConfig.get();
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, config.bossHealth())
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, config.bossDamage())
				.add(Attributes.FOLLOW_RANGE, 40.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.ARMOR, 8.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
		goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
		goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
		goalSelector.addGoal(4, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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
		bossEvent.setProgress(getHealth() / getMaxHealth());
		nearbyBar.tick();
		if (getTarget() == null) {
			return;
		}
		boolean enraged = getHealth() < getMaxHealth() * 0.5F;
		bossEvent.setColor(enraged ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE);
		if (!enraged) {
			return;
		}
		if (--summonCooldown > 0) {
			return;
		}
		summonCooldown = DuskholmConfig.get().bossSummonIntervalTicks();
		AABB area = getBoundingBox().inflate(24.0);
		int nearby = serverLevel.getEntitiesOfClass(ShadeEntity.class, area).size();
		int cap = DuskholmConfig.get().bossShadeCap();
		for (int i = 0; i < 2 && nearby + i < cap; i++) {
			ShadeEntity shade = ModEntities.SHADE.get().create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
			if (shade != null) {
				shade.snapTo(getX() + random.nextInt(7) - 3, getY(), getZ() + random.nextInt(7) - 3, random.nextFloat() * 360.0F, 0.0F);
				shade.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(shade.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
				shade.setTarget(getTarget());
				serverLevel.addFreshEntity(shade);
			}
		}
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel serverLevel) {
			DuskholmSavedData.get(serverLevel.getServer()).markBossDefeated();
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.SOVEREIGN.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.SOVEREIGN.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.SOVEREIGN.death().get();
	}
}
