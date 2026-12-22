package dev.santiagosantofimio.duskholm.test;

import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.world.damagesource.DamageSource;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import dev.santiagosantofimio.duskholm.world.EclipseBrood;
import dev.santiagosantofimio.duskholm.world.FallingStar;
import dev.santiagosantofimio.duskholm.world.StarMaps;
import dev.santiagosantofimio.duskholm.world.Starfall;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class SkyGameTests implements FabricGameTest {

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new GameTestAssertException(message);
		}
	}

	private static Player watcher(GameTestHelper helper) {
		Player player = helper.makeMockPlayer();
		Vec3 feet = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 2, 4)));
		player.moveTo(feet.x, feet.y, feet.z, 0.0F, 0.0F);
		return player;
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void aStarLeavesAFragment(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
		BlockPos landing = helper.absolutePos(new BlockPos(4, 2, 4));
		FallingStar star = Starfall.towards(level, landing);
		int ticks = 0;
		while (!star.fly(level)) {
			ticks++;
			check(ticks < 100, "the star should land");
		}
		int fragments = level.getEntitiesOfClass(ItemEntity.class, new AABB(landing).inflate(1.5),
				item -> item.getItem().getItem() == ModItems.STAR_FRAGMENT.get()).size();
		check(fragments == 1, "fragments " + fragments);
		check(level.getBlockState(landing.below()).getBlock() == Blocks.STONE, "stars never break blocks");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void eclipseCreaturesDropMore(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = watcher(helper);
		BlockPos spot = helper.absolutePos(new BlockPos(3, 2, 3));
		int kills = 30;
		Set<Monster> touched = new HashSet<>();
		for (int i = 0; i < kills; i++) {
			EclipseBrood.spawn(level, spot, player);
			for (Monster monster : level.getEntitiesOfClass(Monster.class, new AABB(spot).inflate(1.0))) {
				touched.add(monster);
				monster.hurt(DamageSource.playerAttack(player), 1000.0F);
			}
			EclipseBrood.reward(level, touched);
			for (Monster monster : level.getEntitiesOfClass(Monster.class, new AABB(spot).inflate(1.0))) {
				monster.discard();
			}
		}
		int fragments = 0;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(spot).inflate(3.0))) {
			if (item.getItem().getItem() == ModItems.STAR_FRAGMENT.get()) {
				fragments += item.getItem().getCount();
			}
			item.discard();
		}
		player.discard();
		check(touched.isEmpty(), "defeated creatures should be forgotten");
		check(fragments >= 2 && fragments <= kills, "fragments " + fragments);
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void theTelescopeKeepsFragmentsOutsideDuskholm(GameTestHelper helper) {
		Player player = watcher(helper);
		BlockPos spot = helper.absolutePos(new BlockPos(4, 2, 6));
		helper.getLevel().setBlock(spot, ModBlocks.TELESCOPE.get().defaultBlockState(), 3);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.STAR_FRAGMENT.get(), 5));
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(spot), Direction.NORTH, spot, false);
		helper.getLevel().getBlockState(spot).use(helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
		int left = player.getMainHandItem().getCount();
		player.discard();
		check(left == 5, "fragments left " + left);
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void aStarMapShowsTheSky(GameTestHelper helper) {
		ItemStack map = StarMaps.chart(helper.getLevel(), helper.absolutePos(BlockPos.ZERO), "fortress");
		MapItemSavedData chart = MapItem.getSavedData(map, helper.getLevel());
		int stars = 0;
		for (byte color : chart.colors) {
			check(color != 0, "every spot should be drawn");
			stars += color == chart.colors[0] ? 0 : 1;
		}
		check(stars > 100, "stars " + stars);
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void woodSetsBehaveLikeWood(GameTestHelper helper) {
		Block fence = ModBlocks.GHOSTWOOD.parts().get("ghostwood_fence").get();
		helper.setBlock(new BlockPos(3, 2, 3), fence);
		helper.setBlock(new BlockPos(4, 2, 3), fence);
		BlockPos first = helper.absolutePos(new BlockPos(3, 2, 3));
		BlockState joined = Block.updateFromNeighbourShapes(helper.getLevel().getBlockState(first), helper.getLevel(), first);
		check(joined.getValue(FenceBlock.EAST), "fences should join");
		Block duskDoor = ModBlocks.DUSKWOOD.parts().get("duskwood_door").get();
		check(DoorBlock.isWoodenDoor(duskDoor.defaultBlockState()), "doors should open by hand");
		helper.succeed();
	}
}
