package dev.santiagosantofimio.duskholm.block;

import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import java.util.ArrayList;
import java.util.List;

public class CryptSigilBlock extends Block {

	public static final IntegerProperty ORDER = IntegerProperty.create("order", 1, 3);
	public static final BooleanProperty LIT = BooleanProperty.create("lit");
	public static final int RANGE = 20;

	public CryptSigilBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(ORDER, 1).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ORDER, LIT);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (state.getValue(LIT)) {
			return InteractionResult.CONSUME;
		}
		ServerLevel serverLevel = (ServerLevel) level;
		List<BlockPos> sigils = nearbySigils(serverLevel, pos);
		int order = state.getValue(ORDER);
		for (BlockPos other : sigils) {
			BlockState otherState = serverLevel.getBlockState(other);
			if (otherState.getValue(ORDER) < order && !otherState.getValue(LIT)) {
				fail(serverLevel, pos, sigils, player);
				return InteractionResult.CONSUME;
			}
		}
		serverLevel.setBlock(pos, state.setValue(LIT, true), 3);
		serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.8F + 0.25F * order);
		serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 8, 0.25, 0.2, 0.25, 0.02);
		boolean complete = true;
		for (BlockPos other : sigils) {
			if (!serverLevel.getBlockState(other).getValue(LIT)) {
				complete = false;
			}
		}
		if (complete) {
			openGates(serverLevel, pos);
		}
		return InteractionResult.CONSUME;
	}

	private static void fail(ServerLevel level, BlockPos pos, List<BlockPos> sigils, Player player) {
		for (BlockPos other : sigils) {
			BlockState otherState = level.getBlockState(other);
			if (otherState.getValue(LIT)) {
				level.setBlock(other, otherState.setValue(LIT, false), 3);
			}
		}
		level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 0.7F);
		level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.03);
		player.hurt(DamageSource.MAGIC, 2.0F);
	}

	private static void openGates(ServerLevel level, BlockPos origin) {
		int opened = 0;
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-RANGE, -RANGE, -RANGE), origin.offset(RANGE, RANGE, RANGE))) {
			if (level.getBlockState(pos).is(ModBlocks.CRYPT_GATE.get())) {
				level.destroyBlock(pos, false);
				opened++;
			}
		}
		if (opened > 0) {
			level.playSound(null, origin, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.BLOCKS, 0.8F, 0.6F);
		}
	}

	private static List<BlockPos> nearbySigils(ServerLevel level, BlockPos origin) {
		List<BlockPos> sigils = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-RANGE, -RANGE, -RANGE), origin.offset(RANGE, RANGE, RANGE))) {
			if (level.getBlockState(pos).is(ModBlocks.CRYPT_SIGIL.get())) {
				sigils.add(pos.immutable());
			}
		}
		return sigils;
	}
}
