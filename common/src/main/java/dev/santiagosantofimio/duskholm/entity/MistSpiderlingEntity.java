package dev.santiagosantofimio.duskholm.entity;

import net.minecraft.world.entity.EntitySpawnReason;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class MistSpiderlingEntity extends Spider {

	private static final int SLOW_TICKS = 50;

	public MistSpiderlingEntity(EntityType<? extends MistSpiderlingEntity> type, Level level) {
		super(type, level);
		xpReward = 3;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 12.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.ATTACK_DAMAGE, 3.0);
	}

	public static void hatch(ServerLevel level, double x, double y, double z, LivingEntity target) {
		MistSpiderlingEntity spiderling = ModEntities.MIST_SPIDERLING.get().create(level, EntitySpawnReason.MOB_SUMMONED);
		if (spiderling == null) {
			return;
		}
		spiderling.snapTo(x, y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
		spiderling.setTarget(target);
		level.addFreshEntity(spiderling);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hurt = super.doHurtTarget(level, target);
		if (hurt && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0), this);
		}
		return hurt;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.MIST_SPIDERLING.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.MIST_SPIDERLING.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.MIST_SPIDERLING.death().get();
	}
}
