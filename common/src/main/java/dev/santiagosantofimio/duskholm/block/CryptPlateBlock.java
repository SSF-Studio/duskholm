package dev.santiagosantofimio.duskholm.block;

import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.Random;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class CryptPlateBlock extends Block {

	public static final BooleanProperty ARMED = BooleanProperty.create("armed");
	private static final int REARM_TICKS = 80;

	public CryptPlateBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(ARMED, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ARMED);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, Entity entity) {
		BlockState state = level.getBlockState(pos);
		if (!(level instanceof ServerLevel serverLevel) || !state.is(this) || !state.getValue(ARMED) || !(entity instanceof LivingEntity living)) {
			return;
		}
		if (entity instanceof Player player && (player.isSpectator() || player.isCreative())) {
			return;
		}
		serverLevel.setBlock(pos, state.setValue(ARMED, false), 3);
		serverLevel.getBlockTicks().scheduleTick(pos, this, REARM_TICKS);
		living.hurt(DamageSource.MAGIC, (float) DuskholmConfig.get().cryptPlateDamage());
		living.setDeltaMovement(living.getDeltaMovement().add(0.0, 0.45, 0.0));
		living.hurtMarked = true;
		serverLevel.playSound(null, pos, SoundEvents.SOUL_ESCAPE, SoundSource.BLOCKS, 1.0F, 0.6F);
		serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 14, 0.25, 0.4, 0.25, 0.05);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, Random random) {
		if (!state.getValue(ARMED)) {
			level.setBlock(pos, state.setValue(ARMED, true), 3);
		}
	}
}
