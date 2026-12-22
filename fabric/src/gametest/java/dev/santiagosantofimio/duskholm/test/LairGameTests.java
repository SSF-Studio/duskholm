package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.entity.MistSpiderlingEntity;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import dev.santiagosantofimio.duskholm.world.SilkHook;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LairGameTests implements FabricGameTest {

	private static ServerPlayer hookHolder(GameTestHelper helper, float pitch) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		Vec3 feet = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 2, 4)));
		player.moveTo(feet.x, feet.y, feet.z, 0.0F, pitch);
		player.setYHeadRot(0.0F);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SILK_HOOK.get()));
		return player;
	}

	private static void useHook(ServerPlayer player) {
		player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
	}

	private static boolean cooling(ServerPlayer player) {
		return player.getCooldowns().isOnCooldown(ModItems.SILK_HOOK.get());
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void silkHookPullsTowardsTheBlock(GameTestHelper helper) {
		ServerPlayer player = hookHolder(helper, -90.0F);
		helper.setBlock(new BlockPos(4, 8, 4), Blocks.STONE);
		useHook(player);
		helper.assertTrue(SilkHook.isFlying(player), "the hook should grab the stone");
		helper.assertTrue(player.getDeltaMovement().y > 1.0, "motion " + player.getDeltaMovement());
		helper.assertTrue(cooling(player), "the hook should cool down");
		player.setShiftKeyDown(true);
		SilkHook.tick(helper.getLevel(), player);
		helper.assertTrue(!SilkHook.isFlying(player), "sneaking should let go");
		player.discard();
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void silkHookReleasesNextToTheBlock(GameTestHelper helper) {
		ServerPlayer player = hookHolder(helper, -90.0F);
		helper.setBlock(new BlockPos(4, 8, 4), Blocks.STONE);
		useHook(player);
		Vec3 below = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 5, 4)));
		player.moveTo(below.x, below.y, below.z, 0.0F, -90.0F);
		player.fallDistance = 20.0F;
		SilkHook.tick(helper.getLevel(), player);
		helper.assertTrue(!SilkHook.isFlying(player), "arriving should end the pull");
		helper.assertTrue(player.fallDistance == 0.0F, "the pull should clear the fall");
		player.discard();
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void silkHookAimsAboveTheLedge(GameTestHelper helper) {
		ServerPlayer player = hookHolder(helper, 0.0F);
		for (int height = 2; height <= 4; height++) {
			helper.setBlock(new BlockPos(4, height, 7), Blocks.STONE);
		}
		useHook(player);
		helper.assertTrue(SilkHook.isFlying(player), "the hook should grab the wall");
		helper.assertTrue(player.getDeltaMovement().y > 0.3, "motion " + player.getDeltaMovement());
		helper.assertTrue(player.getDeltaMovement().z > 0.1, "motion " + player.getDeltaMovement());
		SilkHook.tick(helper.getLevel(), player);
		helper.assertTrue(SilkHook.isFlying(player), "a slow client should keep the hook");
		player.discard();
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void silkHookMissesOpenAir(GameTestHelper helper) {
		ServerPlayer player = hookHolder(helper, -90.0F);
		player.moveTo(player.getX(), 220.0, player.getZ(), 0.0F, -90.0F);
		useHook(player);
		helper.assertTrue(!SilkHook.isFlying(player), "there is nothing to grab");
		helper.assertTrue(!cooling(player), "a miss should not cool down");
		player.discard();
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void spiderlingBiteSlows(GameTestHelper helper) {
		MistSpiderlingEntity spiderling = helper.spawnWithNoFreeWill(ModEntities.MIST_SPIDERLING.get(), new BlockPos(4, 2, 4));
		Zombie target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 2, 4));
		spiderling.doHurtTarget(target);
		helper.assertTrue(target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "the bite should slow");
		spiderling.discard();
		target.discard();
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void someCocoonsHatch(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
		AABB area = new AABB(pos).inflate(3.0);
		int hatched = 0;
		for (int i = 0; i < 200; i++) {
			ModBlocks.SILK_COCOON.get().defaultBlockState().spawnAfterBreak(level, pos, ItemStack.EMPTY, true);
		}
		for (MistSpiderlingEntity spiderling : level.getEntitiesOfClass(MistSpiderlingEntity.class, area)) {
			spiderling.discard();
			hatched++;
		}
		helper.assertTrue(hatched > 10 && hatched < 90, "hatched " + hatched);
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void lairTemplateLoads(GameTestHelper helper) {
		StructureTemplate template = helper.getLevel().getStructureManager().get(DuskholmMod.id("mist_lair/main")).orElse(null);
		helper.assertTrue(template != null && template.getSize().getX() == 21, "missing lair template");
		helper.succeed();
	}
}
