package dev.santiagosantofimio.duskholm.block;

import com.mojang.serialization.MapCodec;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DuskgrainCropBlock extends CropBlock {

	public static final MapCodec<DuskgrainCropBlock> CODEC = simpleCodec(DuskgrainCropBlock::new);
	private static final int GROWTH_ODDS = 3;
	private static final int MIN_LIGHT = 6;

	public DuskgrainCropBlock(Properties properties) {
		super(properties);
	}

	@Override
	public MapCodec<DuskgrainCropBlock> codec() {
		return CODEC;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return ModItems.DUSKGRAIN_SEEDS.get();
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int age = getAge(state);
		boolean lit = level.canSeeSky(pos) || level.getRawBrightness(pos, 0) >= MIN_LIGHT;
		if (age < getMaxAge() && lit && random.nextInt(GROWTH_ODDS) == 0) {
			level.setBlock(pos, getStateForAge(age + 1), 2);
		}
	}
}
