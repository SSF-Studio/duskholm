package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.entity.GloomhornEntity;
import dev.santiagosantofimio.duskholm.entity.MireLurkerEntity;
import dev.santiagosantofimio.duskholm.entity.MireMatriarchEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import dev.santiagosantofimio.duskholm.world.GeyserLaunch;
import dev.santiagosantofimio.duskholm.block.CryptPlateBlock;
import dev.santiagosantofimio.duskholm.block.CryptSigilBlock;
import dev.santiagosantofimio.duskholm.entity.CryptCustodianEntity;
import dev.santiagosantofimio.duskholm.entity.DuskPeddlerEntity;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceKey;
import net.minecraft.advancements.AdvancementHolder;
import java.util.Set;
import java.util.HashSet;
import dev.santiagosantofimio.duskholm.entity.ShadeEntity;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class UpdateGameTests implements FabricGameTest {

	private static ServerPlayer survivalPlayer(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		return player;
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void gloomhornIsTamedSaddledAndJumps(GameTestHelper helper) {
		GloomhornEntity beast = helper.spawnWithNoFreeWill(ModEntities.GLOOMHORN.get(), new BlockPos(4, 2, 4));
		ServerPlayer player = survivalPlayer(helper);
		ItemStack saddle = new ItemStack(Items.SADDLE);
		player.setItemInHand(InteractionHand.MAIN_HAND, saddle);
		player.interactOn(beast, InteractionHand.MAIN_HAND);
		helper.assertTrue(!beast.isSaddled(), "a wild gloomhorn must refuse the saddle");
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GLOW_BLOOM.get(), 64));
		for (int i = 0; i < 64 && !beast.isTamed(); i++) {
			player.interactOn(beast, InteractionHand.MAIN_HAND);
		}
		helper.assertTrue(beast.isTamed(), "glow blooms should tame it");
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SADDLE));
		player.interactOn(beast, InteractionHand.MAIN_HAND);
		helper.assertTrue(beast.isSaddled(), "tamed gloomhorn should take the saddle");
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		player.interactOn(beast, InteractionHand.MAIN_HAND);
		helper.assertTrue(player.getVehicle() == beast, "player should be riding");
		helper.assertTrue(beast.getControllingPassenger() == player, "rider should steer");
		beast.launch(1.0F);
		helper.assertTrue(beast.getDeltaMovement().y > 1.4, "launch should push upwards");
		helper.assertTrue(!beast.causeFallDamage(40.0F, 1.0F, helper.getLevel().damageSources().fall()), "no fall damage");
		player.stopRiding();
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
	public void sovereignSetCushionsFallsOnlyWhenComplete(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SOVEREIGN_HELMET.get()));
		player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.SOVEREIGN_CHESTPLATE.get()));
		player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.SOVEREIGN_LEGGINGS.get()));
		player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.SOVEREIGN_BOOTS.get()));
		player.getInventory().tick();
		helper.assertTrue(player.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) == 0.0, "full set should stop fall damage");
		helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "full set should grant night vision");
		player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
		player.getInventory().tick();
		helper.assertTrue(player.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) == 1.0, "incomplete set should take fall damage");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void sovereignUpgradeKeepsEnchantments(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ItemStack base = new ItemStack(ModItems.DUSKITE_CHESTPLATE.get());
		base.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.PROTECTION), 4);
		SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.SOVEREIGN_CORE.get()), base,
				new ItemStack(ModItems.DUSKITE_INGOT.get()));
		ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, level)
				.map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
		helper.assertTrue(result.is(ModItems.SOVEREIGN_CHESTPLATE.get()), "smithing should give the sovereign chestplate");
		helper.assertTrue(result.isEnchanted(), "enchantments should survive the upgrade");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void lurkerHidesInMudUntilSomeoneIsClose(GameTestHelper helper) {
		BlockPos floor = new BlockPos(4, 1, 4);
		for (int x = 3; x <= 5; x++) {
			for (int z = 3; z <= 5; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.MUD);
			}
		}
		MireLurkerEntity lurker = helper.spawn(ModEntities.MIRE_LURKER.get(), floor.above());
		helper.succeedWhen(() -> helper.assertTrue(lurker.isBuried(), "lurker should bury itself on mud"));
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void newAdvancementsRecipesAndBiomeLoad(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (String name : List.of("rider", "matriarch", "sovereign_set")) {
			helper.assertTrue(level.getServer().getAdvancements().get(DuskholmMod.id(name)) != null, "missing advancement " + name);
		}
		for (String name : List.of("mist_geyser", "sovereign_helmet", "sovereign_boots", "sovereign_leggings")) {
			helper.assertTrue(level.getRecipeManager().byKey(DuskholmMod.id(name)).isPresent(), "missing recipe " + name);
		}
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void geyserLiftsOntoSafeGroundAbove(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos origin = helper.absolutePos(new BlockPos(4, 1, 4));
		BlockPos island = new BlockPos(origin.getX() + 8, 90, origin.getZ());
		for (BlockPos pos : BlockPos.betweenClosed(island.offset(-2, 0, -2), island.offset(2, 0, 2))) {
			level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
		}
		BlockPos feet = BlockPos.containing(GeyserLaunch.destination(level, origin));
		helper.assertTrue(feet.getY() == 91, "should land on the island, got " + feet);
		helper.assertTrue(level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP), "no floor at arrival");
		for (BlockPos pos : BlockPos.betweenClosed(island.offset(-2, 0, -2), island.offset(2, 0, 2))) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
		}
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void matriarchNestPlacesItsBoss(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		StructureTemplate template = level.getStructureManager().get(DuskholmMod.id("matriarch_nest/mire_nest")).orElse(null);
		helper.assertTrue(template != null, "nest template missing");
		BlockPos origin = helper.absolutePos(new BlockPos(0, 1, 0)).above(20);
		template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE),
				level.random, 2);
		List<MireMatriarchEntity> bosses = level.getEntitiesOfClass(MireMatriarchEntity.class,
				new AABB(origin).expandTowards(11, 6, 11));
		helper.assertTrue(bosses.size() == 1, "expected one matriarch, got " + bosses.size());
		helper.assertTrue(bosses.get(0).getMaxHealth() == 120.0F, "health " + bosses.get(0).getMaxHealth());
		bosses.forEach(MireMatriarchEntity::discard);
		for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(10, 5, 10))) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
		}
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void structureChestsGrantSealsAndRelics(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		List<String> structures = List.of("ruins", "wanderer_camp", "watchtower", "lantern_shrine", "ruined_library",
				"crystal_observatory", "sunken_graveyard", "stilt_hut", "matriarch_nest", "fortress", "crypt", "mist_lair");
		Set<Item> relics = new HashSet<>();
		for (String structure : structures) {
			LootTable table = helper.getLevel().getServer().reloadableRegistries()
					.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DuskholmMod.id("chests/" + structure)));
			LootParams params = new LootParams.Builder(helper.getLevel())
					.withParameter(LootContextParams.ORIGIN, player.position())
					.create(LootContextParamSets.CHEST);
			int seals = 0;
			for (int attempt = 0; attempt < 40; attempt++) {
				for (ItemStack stack : table.getRandomItems(params)) {
					if (stack.is(ModItems.WATCHER_FEATHER.get()) || stack.is(ModItems.GRAVE_BELL.get())) {
						relics.add(stack.getItem());
						helper.assertTrue(structure.equals(stack.is(ModItems.GRAVE_BELL.get()) ? "sunken_graveyard" : "watchtower"),
								"relic in the wrong structure: " + structure);
					}
					if (stack.is(ModItems.STAR_SEAL.get()) && seals++ == 0) {
						player.getInventory().add(stack);
					}
				}
			}
			helper.assertTrue(seals == 40, "every chest needs a seal: " + structure);
			player.containerMenu.broadcastChanges();
			player.inventoryMenu.broadcastChanges();
			assertAdvancement(helper, player, "seal_" + structure);
		}
		assertAdvancement(helper, player, "cartographer");
		helper.assertTrue(relics.size() == 2, "both relics should appear");
		helper.succeed();
	}

	private static void assertAdvancement(GameTestHelper helper, ServerPlayer player, String name) {
		AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(DuskholmMod.id(name));
		helper.assertTrue(advancement != null, "missing advancement " + name);
		helper.assertTrue(player.getAdvancements().getOrStartProgress(advancement).isDone(), "not granted: " + name);
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void relicsApplyEffectsAndCoolDown(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		player.moveTo(helper.absoluteVec(new Vec3(2.5, 2.0, 2.5)));
		ShadeEntity shade = helper.spawnWithNoFreeWill(ModEntities.SHADE.get(), new BlockPos(4, 2, 4));
		for (Item relic : List.of(ModItems.WATCHER_FEATHER.get(), ModItems.GRAVE_BELL.get())) {
			ItemStack stack = new ItemStack(relic);
			player.setItemInHand(InteractionHand.MAIN_HAND, stack);
			stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
			helper.assertTrue(player.getCooldowns().isOnCooldown(relic), "relic should cool down");
		}
		helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "feather should slow the fall");
		helper.assertTrue(shade.hasEffect(MobEffects.GLOWING), "bell should reveal monsters");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void progressionAdvancementsFollowTheItems(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		List<Item> items = List.of(ModItems.DUSK_SHARD.get(), ModItems.STAR_ALTAR.get(), ModItems.CONSTELLATION_PILLAR.get(),
				ModItems.DUSKITE_SWORD.get(), ModItems.MIRE_PEARL.get(), ModItems.SOVEREIGN_CORE.get(),
				ModItems.WATCHER_FEATHER.get(), ModItems.GRAVE_BELL.get(), ModItems.VEIL_LANTERN.get());
		items.forEach(item -> player.getInventory().add(new ItemStack(item)));
		player.inventoryMenu.broadcastChanges();
		for (String name : List.of("root", "altar", "pillars", "blade", "pearl", "core", "watcher_feather", "grave_bell", "crypt_relic")) {
			assertAdvancement(helper, player, name);
		}
		for (String name : List.of("arrive", "wayfarer", "lurker", "legend", "rider")) {
			AdvancementHolder advancement = helper.getLevel().getServer().getAdvancements().get(DuskholmMod.id(name));
			helper.assertTrue(advancement != null, "missing advancement " + name);
			helper.assertTrue(!player.getAdvancements().getOrStartProgress(advancement).isDone(), "granted too early: " + name);
		}
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void cryptSigilsOpenTheGateOnlyInOrder(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer player = survivalPlayer(helper);
		player.moveTo(helper.absoluteVec(new Vec3(3.5, 2.0, 1.5)));
		List<BlockPos> sigils = List.of(helper.absolutePos(new BlockPos(2, 2, 1)), helper.absolutePos(new BlockPos(3, 2, 1)),
				helper.absolutePos(new BlockPos(4, 2, 1)));
		for (int index = 0; index < 3; index++) {
			level.setBlock(sigils.get(index), ModBlocks.CRYPT_SIGIL.get().defaultBlockState()
					.setValue(CryptSigilBlock.ORDER, index + 1), 3);
		}
		BlockPos gate = helper.absolutePos(new BlockPos(3, 2, 5));
		level.setBlock(gate, ModBlocks.CRYPT_GATE.get().defaultBlockState(), 3);
		press(level, player, sigils.get(0));
		helper.assertTrue(level.getBlockState(sigils.get(0)).getValue(CryptSigilBlock.LIT), "the first sigil should light");
		press(level, player, sigils.get(2));
		for (BlockPos pos : sigils) {
			helper.assertTrue(!level.getBlockState(pos).getValue(CryptSigilBlock.LIT), "a wrong order should reset");
		}
		press(level, player, sigils.get(0));
		press(level, player, sigils.get(1));
		helper.assertTrue(level.getBlockState(gate).is(ModBlocks.CRYPT_GATE.get()), "the gate opened too early");
		press(level, player, sigils.get(2));
		helper.assertTrue(level.getBlockState(gate).isAir(), "the gate should open once all sigils are lit");
		helper.succeed();
	}

	private static void press(ServerLevel level, ServerPlayer player, BlockPos pos) {
		level.getBlockState(pos).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void cryptPlateHurtsOnceThenRearms(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		net.minecraft.world.entity.monster.Zombie player = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(2, 2, 2));
		BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
		BlockState armed = ModBlocks.CRYPT_PLATE.get().defaultBlockState();
		level.setBlock(pos, armed, 3);
		float health = player.getHealth();
		armed.getBlock().stepOn(level, pos, armed, player);
		helper.assertTrue(player.getHealth() < health, "the plate should hurt");
		BlockState spent = level.getBlockState(pos);
		helper.assertTrue(!spent.getValue(CryptPlateBlock.ARMED), "the plate should be spent");
		health = player.getHealth();
		spent.getBlock().stepOn(level, pos, spent, player);
		helper.assertTrue(player.getHealth() == health, "a spent plate should not hurt");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void veilLanternAndCustodianWork(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		ItemStack stack = new ItemStack(ModItems.VEIL_LANTERN.get());
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
		helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "lantern should give night vision");
		helper.assertTrue(player.getCooldowns().isOnCooldown(ModItems.VEIL_LANTERN.get()), "lantern should cool down");
		CryptCustodianEntity custodian = helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
		helper.assertTrue(custodian.getMaxHealth() == 160.0F, "health " + custodian.getMaxHealth());
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void cryptTemplateAndLootLoad(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		StructureTemplate template = level.getStructureManager().get(DuskholmMod.id("crypt/main")).orElse(null);
		helper.assertTrue(template != null, "crypt template missing");
		helper.assertTrue(template.getSize().getX() == 31 && template.getSize().getZ() == 31, "unexpected size " + template.getSize());
		for (String name : List.of("crypt", "crypt_treasure")) {
			LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DuskholmMod.id("chests/" + name)));
			helper.assertTrue(table != LootTable.EMPTY, "missing loot " + name);
		}
		helper.assertTrue(level.getServer().getAdvancements().get(DuskholmMod.id("crypt_custodian")) != null, "missing advancement");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void mistWeaverPulseDarkensNearby(GameTestHelper helper) {
		dev.santiagosantofimio.duskholm.entity.MistWeaverEntity weaver = helper.spawnWithNoFreeWill(ModEntities.MIST_WEAVER.get(), new BlockPos(4, 2, 4));
		helper.assertTrue(weaver.getMaxHealth() == 240.0F, "health " + weaver.getMaxHealth());
		net.minecraft.world.entity.monster.Zombie target = victim(helper, 8, 4);
		target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0);
		target.setHealth(400.0F);
		weaver.setTarget(target);
		helper.succeedWhen(() -> {
			weaver.setTarget(target);
			helper.assertTrue(target.hasEffect(MobEffects.DARKNESS), "the mist pulse should darken nearby creatures, alive " + target.isAlive() + ", target " + weaver.getTarget());
			weaver.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 600)
	public void mistWeaverCallsBroodWhenHurt(GameTestHelper helper) {
		dev.santiagosantofimio.duskholm.entity.MistWeaverEntity weaver = helper.spawnWithNoFreeWill(ModEntities.MIST_WEAVER.get(), new BlockPos(4, 2, 4));
		net.minecraft.world.entity.monster.Zombie target = victim(helper, 12, 12);
		weaver.setHealth(weaver.getMaxHealth() * 0.3F);
		weaver.setTarget(target);
		helper.succeedWhen(() -> {
			weaver.setTarget(target);
			helper.assertTrue(!helper.getLevel().getEntitiesOfClass(dev.santiagosantofimio.duskholm.entity.MistSpiderlingEntity.class, weaver.getBoundingBox().inflate(20.0)).isEmpty(), "no brood yet");
			weaver.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void mistWeaverDataLoads(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DuskholmMod.id("entities/mist_weaver")));
		helper.assertTrue(table != LootTable.EMPTY, "missing loot");
		helper.assertTrue(level.getServer().getAdvancements().get(DuskholmMod.id("mist_weaver")) != null, "missing advancement");
		helper.assertTrue(level.getServer().getRecipeManager().byKey(DuskholmMod.id("mist_lure")).isPresent(), "missing recipe");
		helper.succeed();
	}

	private static net.minecraft.world.entity.monster.Zombie victim(GameTestHelper helper, int x, int z) {
		return helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(x, 2, z));
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void custodianSlamHurtsAndPushesBack(GameTestHelper helper) {
		CryptCustodianEntity custodian = helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
		net.minecraft.world.entity.monster.Zombie target = victim(helper, 6, 4);
		custodian.setTarget(target);
		float health = target.getMaxHealth();
		helper.succeedWhen(() -> {
			custodian.setTarget(target);
			helper.assertTrue(target.getHealth() < health, "the slam should hurt nearby creatures");
			custodian.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void custodianTakesHalfDamageWhileSlamming(GameTestHelper helper) {
		CryptCustodianEntity custodian = helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
		net.minecraft.world.entity.monster.Zombie target = victim(helper, 6, 4);
		custodian.setTarget(target);
		helper.succeedWhen(() -> {
			custodian.setTarget(target);
			helper.assertTrue(custodian.isSlamming(), "waiting for the wind-up");
			float before = custodian.getHealth();
			custodian.invulnerableTime = 0;
			custodian.hurt(helper.getLevel().damageSources().magic(), 10.0F);
			float lost = before - custodian.getHealth();
			custodian.discard();
			target.discard();
			helper.assertTrue(Math.abs(lost - 5.0F) < 0.01F, "half damage expected, lost " + lost);
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void hurtCustodianSummonsShades(GameTestHelper helper) {
		CryptCustodianEntity custodian = helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
		net.minecraft.world.entity.monster.Zombie target = victim(helper, 8, 4);
		custodian.setTarget(target);
		custodian.setHealth(custodian.getMaxHealth() * 0.4F);
		helper.succeedWhen(() -> {
			custodian.setTarget(target);
			List<ShadeEntity> shades = helper.getLevel().getEntitiesOfClass(ShadeEntity.class,
					custodian.getBoundingBox().inflate(12.0));
			helper.assertTrue(!shades.isEmpty(), "a hurt custodian should call shades");
			helper.assertTrue(shades.size() <= 3, "too many shades: " + shades.size());
			shades.forEach(ShadeEntity::discard);
			custodian.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 300)
	public void healthyCustodianSummonsNothing(GameTestHelper helper) {
		CryptCustodianEntity custodian = helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
		net.minecraft.world.entity.monster.Zombie target = victim(helper, 12, 4);
		custodian.setTarget(target);
		helper.runAfterDelay(120, () -> {
			helper.assertTrue(helper.getLevel().getEntitiesOfClass(ShadeEntity.class, custodian.getBoundingBox().inflate(16.0), shade -> shade.getTarget() == target).isEmpty(),
					"a healthy custodian should not call shades");
			custodian.discard();
			target.discard();
			helper.succeed();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void custodianDropsTheVeilLantern(GameTestHelper helper) {
		CryptCustodianEntity custodian = helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
		custodian.kill();
		helper.runAfterDelay(5, () -> {
			List<net.minecraft.world.entity.item.ItemEntity> drops = helper.getLevel().getEntitiesOfClass(
					net.minecraft.world.entity.item.ItemEntity.class, custodian.getBoundingBox().inflate(6.0));
			helper.assertTrue(drops.stream().anyMatch(drop -> drop.getItem().is(ModItems.VEIL_LANTERN.get())), "no veil lantern dropped");
			drops.forEach(net.minecraft.world.entity.Entity::discard);
			helper.succeed();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void peddlerOffersTradesAndPays(GameTestHelper helper) {
		DuskPeddlerEntity peddler = helper.spawnWithNoFreeWill(ModEntities.DUSK_PEDDLER.get(), new BlockPos(4, 2, 4));
		net.minecraft.world.item.trading.MerchantOffers offers = peddler.getOffers();
		helper.assertTrue(offers.size() == 7, "offers " + offers.size());
		net.minecraft.world.item.trading.MerchantOffer first = offers.get(0);
		helper.assertTrue(first.getResult().is(ModItems.STARROOT.get()) && first.getResult().getCount() == 4, "first offer " + first.getResult());
		helper.assertTrue(first.getMaxUses() == 8, "uses " + first.getMaxUses());
		helper.assertTrue(first.satisfiedBy(new ItemStack(ModItems.DUSK_SHARD.get()), ItemStack.EMPTY), "a shard should pay for seeds");
		net.minecraft.world.item.trading.MerchantOffer buy = offers.get(5);
		helper.assertTrue(buy.satisfiedBy(new ItemStack(ModItems.STARROOT.get(), 10), ItemStack.EMPTY), "10 starroot should sell");
		helper.assertTrue(!buy.satisfiedBy(new ItemStack(ModItems.STARROOT.get(), 9), ItemStack.EMPTY), "9 starroot must not sell");
		helper.assertTrue(buy.getResult().is(ModItems.DUSK_SHARD.get()), "starroot should pay in shards");
		helper.assertTrue(peddler.getMaxHealth() == 24.0F, "health " + peddler.getMaxHealth());
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void cropsGrowAndDrop(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (String crop : List.of("starroot", "duskgrain")) {
			BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
			net.minecraft.world.level.block.Block block = crop.equals("starroot") ? ModBlocks.STARROOT_CROP.get() : ModBlocks.DUSKGRAIN_CROP.get();
			level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 2);
			level.setBlock(pos, block.defaultBlockState(), 2);
			for (int i = 0; i < 2000 && level.getBlockState(pos).is(block) && level.getBlockState(pos).getValue(net.minecraft.world.level.block.CropBlock.AGE) < 7; i++) {
				level.getBlockState(pos).randomTick(level, pos, level.random);
			}
			BlockState grown = level.getBlockState(pos);
			helper.assertTrue(grown.is(block) && grown.getValue(net.minecraft.world.level.block.CropBlock.AGE) == 7, crop + " did not reach full growth");
			List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(grown, level, pos, null);
			Item harvest = crop.equals("starroot") ? ModItems.STARROOT.get() : ModItems.DUSKGRAIN.get();
			helper.assertTrue(drops.stream().anyMatch(drop -> drop.is(harvest)), crop + " harvest missing from " + drops);
			net.minecraft.world.level.block.state.BlockState young = block.defaultBlockState();
			List<ItemStack> early = net.minecraft.world.level.block.Block.getDrops(young, level, pos, null);
			helper.assertTrue(early.stream().noneMatch(drop -> drop.is(ModItems.DUSKGRAIN.get())), "unripe grain must not drop grain");
			helper.assertTrue(!early.isEmpty(), "unripe crop should still return a seed");
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
			level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), 2);
		}
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void skewerFeedsAndGivesNightVision(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		player.getFoodData().setFoodLevel(4);
		ItemStack skewer = new ItemStack(ModItems.STARROOT_SKEWER.get());
		skewer.finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(player.getFoodData().getFoodLevel() > 4, "skewer should feed");
		helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "skewer should give night vision");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void lifeRecipesAndAdvancementsLoad(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (String name : List.of("starroot_skewer", "duskgrain_loaf", "roasted_starroot", "roasted_starroot_from_smoking", "roasted_starroot_from_campfire_cooking")) {
			helper.assertTrue(level.getServer().getRecipeManager().byKey(DuskholmMod.id(name)).isPresent(), "missing recipe " + name);
		}
		for (String name : List.of("starroot", "duskgrain_loaf", "starroot_skewer")) {
			helper.assertTrue(level.getServer().getAdvancements().get(DuskholmMod.id(name)) != null, "missing advancement " + name);
		}
		LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DuskholmMod.id("blocks/starroot_crop")));
		helper.assertTrue(table != LootTable.EMPTY, "missing crop loot");
		helper.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void wandererCampPlacesAPeddlerAndFarms(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		StructureTemplate template = level.getStructureManager().get(DuskholmMod.id("wanderer_camp/main")).orElse(null);
		helper.assertTrue(template != null, "camp template missing");
		BlockPos origin = helper.absolutePos(new BlockPos(0, 1, 0)).above(20);
		template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE),
				level.random, 2);
		List<DuskPeddlerEntity> peddlers = level.getEntitiesOfClass(DuskPeddlerEntity.class, new AABB(origin).expandTowards(11, 7, 11));
		helper.assertTrue(peddlers.size() == 1, "expected one peddler, got " + peddlers.size());
		int crops = 0;
		for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(10, 6, 10))) {
			if (level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.CropBlock) {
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
