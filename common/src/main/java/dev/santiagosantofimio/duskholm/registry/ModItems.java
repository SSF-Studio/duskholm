package dev.santiagosantofimio.duskholm.registry;

import net.minecraft.world.item.PlaceOnWaterBlockItem;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.item.DuskiteTier;
import dev.santiagosantofimio.duskholm.item.SovereignArmorItem;
import dev.santiagosantofimio.duskholm.item.GraveBellItem;
import dev.santiagosantofimio.duskholm.item.MistLureItem;
import dev.santiagosantofimio.duskholm.item.SilkHookItem;
import dev.santiagosantofimio.duskholm.item.VeilLanternItem;
import dev.santiagosantofimio.duskholm.item.WatcherFeatherItem;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.block.Block;

public final class ModItems {

	public static final List<Supplier<Item>> ALL = new ArrayList<>();

	public static Supplier<Item> DUSK_SHARD;
	public static Supplier<Item> STAR_ALTAR;
	public static Supplier<Item> CONSTELLATION_PILLAR;
	public static Supplier<Item> DUSK_STONE;
	public static Supplier<Item> DUSK_SOIL;
	public static Supplier<Item> DUSKWOOD_LOG;
	public static Supplier<Item> DUSKWOOD_PLANKS;
	public static Supplier<Item> DUSKWOOD_LEAVES;
	public static Supplier<Item> GLOW_BLOOM;
	public static Supplier<Item> DUSK_CRYSTAL_BLOCK;
	public static Supplier<Item> DUSKITE_ORE;
	public static Supplier<Item> DEEPSLATE_DUSKITE_ORE;
	public static Supplier<Item> DUSKITE_BLOCK;
	public static Supplier<Item> RAW_DUSKITE;
	public static Supplier<Item> DUSKITE_INGOT;
	public static Supplier<Item> DUSKITE_SWORD;
	public static Supplier<Item> DUSKITE_PICKAXE;
	public static Supplier<Item> DUSKITE_AXE;
	public static Supplier<Item> DUSKITE_SHOVEL;
	public static Supplier<Item> DUSKITE_HOE;
	public static Supplier<Item> DUSKITE_HELMET;
	public static Supplier<Item> DUSKITE_CHESTPLATE;
	public static Supplier<Item> DUSKITE_LEGGINGS;
	public static Supplier<Item> DUSKITE_BOOTS;
	public static Supplier<Item> HEART_OF_DUSK;
	public static Supplier<Item> SOVEREIGN_CORE;
	public static Supplier<Item> SOVEREIGN_HELMET;
	public static Supplier<Item> SOVEREIGN_CHESTPLATE;
	public static Supplier<Item> SOVEREIGN_LEGGINGS;
	public static Supplier<Item> SOVEREIGN_BOOTS;
	public static Supplier<Item> MIRE_PEARL;
	public static Supplier<Item> MIST_GEYSER;
	public static Supplier<Item> VEIL_LANTERN;
	public static Supplier<Item> MIST_LURE;
	public static Supplier<Item> MIST_WEAVER_SPAWN_EGG;
	public static Supplier<Item> STAR_FRAGMENT;
	public static Supplier<Item> MIST_SILK;
	public static Supplier<Item> SILK_HOOK;
	public static Supplier<Item> SILK_COCOON;
	public static Supplier<Item> MIST_SPIDERLING_SPAWN_EGG;
	public static Supplier<Item> CRYPT_SIGIL;
	public static Supplier<Item> CRYPT_PLATE;
	public static Supplier<Item> CRYPT_GATE;
	public static Supplier<Item> CRYPT_CUSTODIAN_SPAWN_EGG;
	public static Supplier<Item> MIRE_LURKER_SPAWN_EGG;
	public static Supplier<Item> MIRE_MATRIARCH_SPAWN_EGG;
	public static Supplier<Item> GLIMMERHEN_SPAWN_EGG;
	public static Supplier<Item> GLOOMHORN_SPAWN_EGG;
	public static Supplier<Item> SHADE_SPAWN_EGG;
	public static Supplier<Item> DUSK_SOVEREIGN_SPAWN_EGG;

	public static Supplier<Item> DUSK_RAY_SPAWN_EGG;
	public static Supplier<Item> GLOAM_TURF;
	public static Supplier<Item> GLOAM_GRASS;
	public static Supplier<Item> LANTERN_VINE;
	public static Supplier<Item> GLOWCAP_BLOCK;
	public static Supplier<Item> GLOWCAP_STEM;

	public static Supplier<Item> PRISM_SOIL;
	public static Supplier<Item> ROSE_CRYSTAL_BLOCK;
	public static Supplier<Item> CRYSTAL_CLUSTER;
	public static Supplier<Item> PRISM_GRASS;
	public static Supplier<Item> GHOST_REED;
	public static Supplier<Item> SPECTRAL_LILY;
	public static Supplier<Item> GHOST_MOSS;
	public static Supplier<Item> GHOSTWOOD_LOG;
	public static Supplier<Item> HOLLOW_MOSS;
	public static Supplier<Item> HOLLOW_FUNGUS;
	public static Supplier<Item> RUNE_STONE;
	public static Supplier<Item> PRISM_BEETLE_SPAWN_EGG;
	public static Supplier<Item> MARSH_WISP_SPAWN_EGG;
	public static Supplier<Item> LAMP_SNAIL_SPAWN_EGG;

	public static Supplier<Item> STAR_SEAL;
	public static Supplier<Item> WATCHER_FEATHER;
	public static Supplier<Item> GRAVE_BELL;
	public static Supplier<Item> STARROOT;
	public static Supplier<Item> DUSKGRAIN;
	public static Supplier<Item> DUSKGRAIN_SEEDS;
	public static Supplier<Item> STARROOT_SKEWER;
	public static Supplier<Item> DUSKGRAIN_LOAF;
	public static Supplier<Item> ROASTED_STARROOT;
	public static Supplier<Item> DUSK_PEDDLER_SPAWN_EGG;

	private ModItems() {
	}

	private static Supplier<Item> item(String name, Supplier<Item> factory) {
		Supplier<Item> registered = Platforms.get().registerItem(name, factory);
		ALL.add(registered);
		return registered;
	}

	private static void woodItems(WoodSet set) {
		set.parts().forEach((name, block) -> {
			if (name.endsWith("_door")) {
				item(name, () -> new DoubleHighBlockItem(block.get(), new Item.Properties()));
			} else {
				blockItem(name, block);
			}
		});
	}

	private static Supplier<Item> blockItem(String name, Supplier<Block> block) {
		return item(name, () -> new BlockItem(block.get(), new Item.Properties()));
	}

	private static Supplier<Item> armor(String name, ArmorItem.Type type) {
		return item(name, () -> new ArmorItem(ModArmorMaterials.DUSKITE.get(), type,
				new Item.Properties().durability(type.getDurability(35))));
	}

	private static Supplier<Item> sovereignArmor(String name, ArmorItem.Type type) {
		return item(name, () -> new SovereignArmorItem(ModArmorMaterials.SOVEREIGN_DUSKITE.get(), type,
				new Item.Properties().rarity(Rarity.RARE).fireResistant().durability(type.getDurability(40))));
	}

	private static FoodProperties pearlEffects() {
		return new FoodProperties.Builder().alwaysEdible()
				.effect(new MobEffectInstance(MobEffects.WATER_BREATHING, 3600), 1.0F)
				.effect(new MobEffectInstance(MobEffects.NIGHT_VISION, 3600), 1.0F)
				.build();
	}

	private static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	private static FoodProperties skewerEffects() {
		return new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F)
				.effect(new MobEffectInstance(MobEffects.NIGHT_VISION, DuskholmConfig.get().skewerNightVisionTicks()), 1.0F)
				.build();
	}

	public static void register() {
		DuskiteTier tier = DuskiteTier.INSTANCE;
		DUSK_SHARD = item("dusk_shard", () -> new Item(new Item.Properties().stacksTo(16)));
		STAR_ALTAR = blockItem("star_altar", ModBlocks.STAR_ALTAR);
		CONSTELLATION_PILLAR = blockItem("constellation_pillar", ModBlocks.CONSTELLATION_PILLAR);
		DUSK_STONE = blockItem("dusk_stone", ModBlocks.DUSK_STONE);
		DUSK_SOIL = blockItem("dusk_soil", ModBlocks.DUSK_SOIL);
		DUSKWOOD_LOG = blockItem("duskwood_log", ModBlocks.DUSKWOOD_LOG);
		DUSKWOOD_PLANKS = blockItem("duskwood_planks", ModBlocks.DUSKWOOD_PLANKS);
		DUSKWOOD_LEAVES = blockItem("duskwood_leaves", ModBlocks.DUSKWOOD_LEAVES);
		GLOW_BLOOM = blockItem("glow_bloom", ModBlocks.GLOW_BLOOM);
		DUSK_CRYSTAL_BLOCK = blockItem("dusk_crystal_block", ModBlocks.DUSK_CRYSTAL_BLOCK);
		DUSKITE_ORE = blockItem("duskite_ore", ModBlocks.DUSKITE_ORE);
		DEEPSLATE_DUSKITE_ORE = blockItem("deepslate_duskite_ore", ModBlocks.DEEPSLATE_DUSKITE_ORE);
		DUSKITE_BLOCK = blockItem("duskite_block", ModBlocks.DUSKITE_BLOCK);
		RAW_DUSKITE = item("raw_duskite", () -> new Item(new Item.Properties()));
		DUSKITE_INGOT = item("duskite_ingot", () -> new Item(new Item.Properties()));
		DUSKITE_SWORD = item("duskite_sword", () -> new SwordItem(tier,
				new Item.Properties().attributes(SwordItem.createAttributes(tier, 3, -2.4F))));
		DUSKITE_PICKAXE = item("duskite_pickaxe", () -> new PickaxeItem(tier,
				new Item.Properties().attributes(PickaxeItem.createAttributes(tier, 1.0F, -2.8F))));
		DUSKITE_AXE = item("duskite_axe", () -> new AxeItem(tier,
				new Item.Properties().attributes(AxeItem.createAttributes(tier, 5.0F, -3.0F))));
		DUSKITE_SHOVEL = item("duskite_shovel", () -> new ShovelItem(tier,
				new Item.Properties().attributes(ShovelItem.createAttributes(tier, 1.5F, -3.0F))));
		DUSKITE_HOE = item("duskite_hoe", () -> new HoeItem(tier,
				new Item.Properties().attributes(HoeItem.createAttributes(tier, -3.0F, 0.0F))));
		DUSKITE_HELMET = armor("duskite_helmet", ArmorItem.Type.HELMET);
		DUSKITE_CHESTPLATE = armor("duskite_chestplate", ArmorItem.Type.CHESTPLATE);
		DUSKITE_LEGGINGS = armor("duskite_leggings", ArmorItem.Type.LEGGINGS);
		DUSKITE_BOOTS = armor("duskite_boots", ArmorItem.Type.BOOTS);
		HEART_OF_DUSK = item("heart_of_dusk", () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
		SOVEREIGN_CORE = item("sovereign_core",
				() -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
		SOVEREIGN_HELMET = sovereignArmor("sovereign_helmet", ArmorItem.Type.HELMET);
		SOVEREIGN_CHESTPLATE = sovereignArmor("sovereign_chestplate", ArmorItem.Type.CHESTPLATE);
		SOVEREIGN_LEGGINGS = sovereignArmor("sovereign_leggings", ArmorItem.Type.LEGGINGS);
		SOVEREIGN_BOOTS = sovereignArmor("sovereign_boots", ArmorItem.Type.BOOTS);
		MIRE_PEARL = item("mire_pearl",
				() -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16).food(pearlEffects())));
		STAR_SEAL = item("star_seal", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
		WATCHER_FEATHER = item("watcher_feather",
				() -> new WatcherFeatherItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
		GRAVE_BELL = item("grave_bell",
				() -> new GraveBellItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
		VEIL_LANTERN = item("veil_lantern",
				() -> new VeilLanternItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
		STARROOT = item("starroot", () -> new ItemNameBlockItem(ModBlocks.STARROOT_CROP.get(), new Item.Properties().food(food(3, 0.4F))));
		DUSKGRAIN = item("duskgrain", () -> new Item(new Item.Properties()));
		DUSKGRAIN_SEEDS = item("duskgrain_seeds", () -> new ItemNameBlockItem(ModBlocks.DUSKGRAIN_CROP.get(), new Item.Properties()));
		STARROOT_SKEWER = item("starroot_skewer", () -> new Item(new Item.Properties().food(skewerEffects())));
		DUSKGRAIN_LOAF = item("duskgrain_loaf", () -> new Item(new Item.Properties().food(food(6, 0.6F))));
		ROASTED_STARROOT = item("roasted_starroot", () -> new Item(new Item.Properties().food(food(6, 0.8F))));
		DUSK_PEDDLER_SPAWN_EGG = item("dusk_peddler_spawn_egg",
				() -> new SpawnEggItem(ModEntities.DUSK_PEDDLER.get(), 0x3B2E6B, 0xE8B25A, new Item.Properties()));
		MIST_LURE = item("mist_lure", () -> new MistLureItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
		MIST_WEAVER_SPAWN_EGG = item("mist_weaver_spawn_egg",
				() -> new SpawnEggItem(ModEntities.MIST_WEAVER.get(), 0x3A4A5E, 0xDDE8F5, new Item.Properties()));
		MIST_SILK = item("mist_silk", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
		SILK_HOOK = item("silk_hook", () -> new SilkHookItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
		SILK_COCOON = blockItem("silk_cocoon", ModBlocks.SILK_COCOON);
		MIST_SPIDERLING_SPAWN_EGG = item("mist_spiderling_spawn_egg",
				() -> new SpawnEggItem(ModEntities.MIST_SPIDERLING.get(), 0x5A6E88, 0x96D2FF, new Item.Properties()));
		CRYPT_SIGIL = blockItem("crypt_sigil", ModBlocks.CRYPT_SIGIL);
		CRYPT_PLATE = blockItem("crypt_plate", ModBlocks.CRYPT_PLATE);
		CRYPT_GATE = blockItem("crypt_gate", ModBlocks.CRYPT_GATE);
		CRYPT_CUSTODIAN_SPAWN_EGG = item("crypt_custodian_spawn_egg",
				() -> new SpawnEggItem(ModEntities.CRYPT_CUSTODIAN.get(), 0x2B2F44, 0x8EA8FF, new Item.Properties()));
		MIST_GEYSER = blockItem("mist_geyser", ModBlocks.MIST_GEYSER);
		GLOAM_TURF = blockItem("gloam_turf", ModBlocks.GLOAM_TURF);
		GLOAM_GRASS = blockItem("gloam_grass", ModBlocks.GLOAM_GRASS);
		LANTERN_VINE = blockItem("lantern_vine", ModBlocks.LANTERN_VINE);
		GLOWCAP_BLOCK = blockItem("glowcap_block", ModBlocks.GLOWCAP_BLOCK);
		GLOWCAP_STEM = blockItem("glowcap_stem", ModBlocks.GLOWCAP_STEM);
		PRISM_SOIL = blockItem("prism_soil", ModBlocks.PRISM_SOIL);
		ROSE_CRYSTAL_BLOCK = blockItem("rose_crystal_block", ModBlocks.ROSE_CRYSTAL_BLOCK);
		CRYSTAL_CLUSTER = blockItem("crystal_cluster", ModBlocks.CRYSTAL_CLUSTER);
		PRISM_GRASS = blockItem("prism_grass", ModBlocks.PRISM_GRASS);
		GHOST_REED = blockItem("ghost_reed", ModBlocks.GHOST_REED);
		GHOST_MOSS = blockItem("ghost_moss", ModBlocks.GHOST_MOSS);
		GHOSTWOOD_LOG = blockItem("ghostwood_log", ModBlocks.GHOSTWOOD_LOG);
		blockItem("ghostwood_planks", ModBlocks.GHOSTWOOD_PLANKS);
		woodItems(ModBlocks.DUSKWOOD);
		woodItems(ModBlocks.GHOSTWOOD);
		STAR_FRAGMENT = item("star_fragment", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
		blockItem("star_lantern", ModBlocks.STAR_LANTERN);
		blockItem("telescope", ModBlocks.TELESCOPE);
		HOLLOW_MOSS = blockItem("hollow_moss", ModBlocks.HOLLOW_MOSS);
		HOLLOW_FUNGUS = blockItem("hollow_fungus", ModBlocks.HOLLOW_FUNGUS);
		RUNE_STONE = blockItem("rune_stone", ModBlocks.RUNE_STONE);
		SPECTRAL_LILY = item("spectral_lily", () -> new PlaceOnWaterBlockItem(ModBlocks.SPECTRAL_LILY.get(), new Item.Properties()));
		PRISM_BEETLE_SPAWN_EGG = item("prism_beetle_spawn_egg",
				() -> new SpawnEggItem(ModEntities.PRISM_BEETLE.get(), 0x5B6FD0, 0xC9B8FF, new Item.Properties()));
		MARSH_WISP_SPAWN_EGG = item("marsh_wisp_spawn_egg",
				() -> new SpawnEggItem(ModEntities.MARSH_WISP.get(), 0x1F4A52, 0xA8FFF0, new Item.Properties()));
		LAMP_SNAIL_SPAWN_EGG = item("lamp_snail_spawn_egg",
				() -> new SpawnEggItem(ModEntities.LAMP_SNAIL.get(), 0x3A4668, 0xCFB6C8, new Item.Properties()));
		MIRE_LURKER_SPAWN_EGG = item("mire_lurker_spawn_egg",
				() -> new SpawnEggItem(ModEntities.MIRE_LURKER.get(), 0x2F3B2A, 0x8FE0A8, new Item.Properties()));
		DUSK_RAY_SPAWN_EGG = item("dusk_ray_spawn_egg",
				() -> new SpawnEggItem(ModEntities.DUSK_RAY.get(), 0x2A2466, 0x7DE0FF, new Item.Properties()));
		MIRE_MATRIARCH_SPAWN_EGG = item("mire_matriarch_spawn_egg",
				() -> new SpawnEggItem(ModEntities.MIRE_MATRIARCH.get(), 0x1E2A1C, 0xD7F56A, new Item.Properties()));
		GLIMMERHEN_SPAWN_EGG = item("glimmerhen_spawn_egg",
				() -> new SpawnEggItem(ModEntities.GLIMMERHEN.get(), 0x6A3FA0, 0x7DE0FF, new Item.Properties()));
		GLOOMHORN_SPAWN_EGG = item("gloomhorn_spawn_egg",
				() -> new SpawnEggItem(ModEntities.GLOOMHORN.get(), 0x3A2A5E, 0xB59CF0, new Item.Properties()));
		SHADE_SPAWN_EGG = item("shade_spawn_egg",
				() -> new SpawnEggItem(ModEntities.SHADE.get(), 0x1B1440, 0x9F6AE0, new Item.Properties()));
		DUSK_SOVEREIGN_SPAWN_EGG = item("dusk_sovereign_spawn_egg",
				() -> new SpawnEggItem(ModEntities.DUSK_SOVEREIGN.get(), 0x0E0A24, 0xFF5CA8, new Item.Properties()));
	}
}
