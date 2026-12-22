package dev.santiagosantofimio.duskholm.entity;

import dev.santiagosantofimio.duskholm.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class LampSnailEntity extends PathfinderMob {

	private static final int AURA_INTERVAL = 40;
	private static final int LIGHT_TICKS = 300;
	private static final double AURA_RANGE = 8.0;

	public LampSnailEntity(EntityType<? extends LampSnailEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 12.0)
				.add(Attributes.MOVEMENT_SPEED, 0.08)
				.add(Attributes.ARMOR, 8.0);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 1.0));
		goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 6.0F));
	}

	@Override
	protected void customServerAiStep(ServerLevel serverWorld) {
		super.customServerAiStep(serverWorld);
		if (tickCount % AURA_INTERVAL != 0 || hurtTime > 0 || getLastHurtByMob() != null) {
			return;
		}
		for (Player player : level().players()) {
			if (distanceTo(player) <= AURA_RANGE) {
				player.removeEffect(MobEffects.DARKNESS);
				player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, LIGHT_TICKS, 0, true, false, true));
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.LAMP_SNAIL.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.LAMP_SNAIL.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.LAMP_SNAIL.death().get();
	}
}
