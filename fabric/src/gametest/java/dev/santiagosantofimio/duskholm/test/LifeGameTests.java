package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.entity.DuskPeddlerEntity;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;

public class LifeGameTests {

	private static List<ItemStack> drops(BlockState state, ServerLevel level, BlockPos pos) {
		return state.getDrops(new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(pos))
				.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY));
	}

	@GameTest
	public void peddlerOffersTradesAndPays(GameTestHelper helper) {
		DuskPeddlerEntity peddler = helper.spawnWithNoFreeWill(ModEntities.DUSK_PEDDLER.get(), new BlockPos(4, 2, 4));
		MerchantOffers offers = peddler.getOffers();
		helper.assertTrue(offers.size() == 7, "offers " + offers.size());
		MerchantOffer first = offers.get(0);
		helper.assertTrue(first.getResult().is(ModItems.STARROOT.get()) && first.getResult().getCount() == 4, "first offer " + first.getResult());
		helper.assertTrue(first.getMaxUses() == 8, "uses " + first.getMaxUses());
		helper.assertTrue(first.satisfiedBy(new ItemStack(ModItems.DUSK_SHARD.get()), ItemStack.EMPTY), "a shard should pay for seeds");
		MerchantOffer buy = offers.get(5);
		helper.assertTrue(buy.satisfiedBy(new ItemStack(ModItems.STARROOT.get(), 10), ItemStack.EMPTY), "10 starroot should sell");
		helper.assertTrue(!buy.satisfiedBy(new ItemStack(ModItems.STARROOT.get(), 9), ItemStack.EMPTY), "9 starroot must not sell");
		helper.assertTrue(buy.getResult().is(ModItems.DUSK_SHARD.get()), "starroot should pay in shards");
		helper.assertTrue(peddler.getMaxHealth() == 24.0F, "health " + peddler.getMaxHealth());
		helper.succeed();
	}

	@GameTest
	public void cropsGrowAndDrop(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (String crop : List.of("starroot", "duskgrain")) {
			BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
			Block block = crop.equals("starroot") ? ModBlocks.STARROOT_CROP.get() : ModBlocks.DUSKGRAIN_CROP.get();
			level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 2);
			level.setBlock(pos, block.defaultBlockState(), 2);
			for (int i = 0; i < 2000 && level.getBlockState(pos).is(block) && level.getBlockState(pos).getValue(CropBlock.AGE) < 7; i++) {
				level.getBlockState(pos).randomTick(level, pos, level.getRandom());
			}
			BlockState grown = level.getBlockState(pos);
			helper.assertTrue(grown.is(block) && grown.getValue(CropBlock.AGE) == 7, crop + " did not reach full growth");
			List<ItemStack> drops = drops(grown, level, pos);
			Item harvest = crop.equals("starroot") ? ModItems.STARROOT.get() : ModItems.DUSKGRAIN.get();
			helper.assertTrue(drops.stream().anyMatch(drop -> drop.is(harvest)), crop + " harvest missing from " + drops);
			List<ItemStack> early = drops(block.defaultBlockState(), level, pos);
			helper.assertTrue(early.stream().noneMatch(drop -> drop.is(ModItems.DUSKGRAIN.get())), "unripe grain must not drop grain");
			helper.assertTrue(!early.isEmpty(), "unripe crop should still return a seed");
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
			level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), 2);
		}
		helper.succeed();
	}

	@GameTest
	public void skewerFeedsAndGivesNightVision(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.getFoodData().setFoodLevel(4);
		ItemStack skewer = new ItemStack(ModItems.STARROOT_SKEWER.get());
		skewer.finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(player.getFoodData().getFoodLevel() > 4, "skewer should feed");
		helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "skewer should give night vision");
		helper.succeed();
	}

	@GameTest
	public void lifeRecipesAndAdvancementsLoad(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (String name : List.of("starroot_skewer", "duskgrain_loaf", "roasted_starroot", "roasted_starroot_from_smoking", "roasted_starroot_from_campfire_cooking")) {
			helper.assertTrue(level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, DuskholmMod.id(name))).isPresent(), "missing recipe " + name);
		}
		for (String name : List.of("starroot", "duskgrain_loaf", "starroot_skewer")) {
			helper.assertTrue(level.getServer().getAdvancements().get(DuskholmMod.id(name)) != null, "missing advancement " + name);
		}
		LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DuskholmMod.id("blocks/starroot_crop")));
		helper.assertTrue(table != LootTable.EMPTY, "missing crop loot");
		helper.succeed();
	}

	@GameTest
	public void wandererCampPlacesAPeddlerAndFarms(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		StructureTemplate template = level.getStructureTemplateManager().get(DuskholmMod.id("wanderer_camp/main")).orElse(null);
		helper.assertTrue(template != null, "camp template missing");
		BlockPos origin = helper.absolutePos(new BlockPos(0, 1, 0)).above(20);
		template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE),
				level.getRandom(), 2);
		List<DuskPeddlerEntity> peddlers = level.getEntitiesOfClass(DuskPeddlerEntity.class, new AABB(origin).expandTowards(11, 7, 11));
		helper.assertTrue(peddlers.size() == 1, "expected one peddler, got " + peddlers.size());
		int crops = 0;
		for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(10, 6, 10))) {
			if (level.getBlockState(pos).getBlock() instanceof CropBlock) {
				crops++;
			}
		}
		helper.assertTrue(crops == 10, "expected 10 crops, got " + crops);
		peddlers.forEach(DuskPeddlerEntity::discard);
		for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(10, 6, 10))) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
		}
		helper.succeed();
	}
}
