package dev.santiagosantofimio.duskholm.block;

import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.InteractionHand;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.world.DuskholmDimensions;
import dev.santiagosantofimio.duskholm.world.DuskholmSavedData;
import dev.santiagosantofimio.duskholm.world.SkyBridge;
import dev.santiagosantofimio.duskholm.world.SkyCalendar;
import dev.santiagosantofimio.duskholm.world.SkyEvent;
import dev.santiagosantofimio.duskholm.world.StarMaps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TelescopeBlock extends Block {

	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

	public TelescopeBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BlockStateProperties.HORIZONTAL_FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection());
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		ServerLevel serverLevel = (ServerLevel) level;
		ItemStack held = player.getMainHandItem();
		if (held.getItem() == ModItems.STAR_FRAGMENT.get()) {
			readStars(serverLevel, pos, player, held);
		} else {
			player.displayClientMessage(forecast(DuskholmSavedData.get(serverLevel.getServer()).sky()), true);
			serverLevel.playSound(null, pos, ModSounds.TELESCOPE.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
		}
		return InteractionResult.CONSUME;
	}

	public static Component forecast(SkyCalendar sky) {
		if (sky.event() == SkyEvent.NONE) {
			return new TranslatableComponent("message.duskholm.forecast_quiet");
		}
		if (sky.isActive()) {
			return new TranslatableComponent("message.duskholm.now_" + sky.event().key());
		}
		return new TranslatableComponent("message.duskholm.forecast_" + sky.event().key(), Math.max(1, sky.minutesLeft()));
	}

	private static void readStars(ServerLevel level, BlockPos pos, Player player, ItemStack fragments) {
		if (!level.dimension().equals(DuskholmDimensions.DUSKHOLM)) {
			player.displayClientMessage(new TranslatableComponent("message.duskholm.telescope_elsewhere"), true);
			return;
		}
		int cost = DuskholmConfig.get().starMapCost();
		if (fragments.getCount() < cost && !player.getAbilities().instabuild) {
			player.displayClientMessage(new TranslatableComponent("message.duskholm.telescope_cost", cost), true);
			return;
		}
		List<String> targets = new ArrayList<>(StarMaps.TARGETS);
		Collections.shuffle(targets, new Random(level.getRandom().nextLong()));
		for (String target : targets) {
			BlockPos place = StarMaps.find(level, pos, target, DuskholmConfig.get().starMapRadius(), true);
			if (place != null) {
				ItemStack map = StarMaps.chart(level, place, target);
				if (!player.getAbilities().instabuild) {
					fragments.shrink(cost);
				}
				if (!player.addItem(map)) {
					level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY(), player.getZ(), map));
				}
				level.playSound(null, pos, ModSounds.TELESCOPE.get(), SoundSource.BLOCKS, 1.0F, 1.2F);
				player.displayClientMessage(new TranslatableComponent("message.duskholm.telescope_map"), true);
				if (player instanceof ServerPlayer reader) {
					SkyBridge.grant(reader, "star_map");
				}
				return;
			}
		}
		player.displayClientMessage(new TranslatableComponent("message.duskholm.telescope_nothing"), true);
	}
}
