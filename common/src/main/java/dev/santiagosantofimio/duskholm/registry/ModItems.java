package dev.santiagosantofimio.duskholm.registry;

import net.minecraft.world.item.DoubleHighBlockItem;
import dev.santiagosantofimio.duskholm.item.SilkHookItem;
import dev.santiagosantofimio.duskholm.item.MistLureItem;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.item.VeilLanternItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import dev.santiagosantofimio.duskholm.item.SovereignArmorItem;
import dev.santiagosantofimio.duskholm.item.GraveBellItem;
import dev.santiagosantofimio.duskholm.item.WatcherFeatherItem;
import dev.santiagosantofimio.duskholm.item.DuskiteTier;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.ArmorType;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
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
	public static Supplier<Item> GLIMMERHEN_SPAWN_EGG;
	public static Supplier<Item> GLOOMHORN_SPAWN_EGG;
	public static Supplier<Item> SHADE_SPAWN_EGG;
	public static Supplier<Item> DUSK_SOVEREIGN_SPAWN_EGG;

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
	public static Supplier<Item> DUSK_RAY_SPAWN_EGG;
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

	private static Item.Properties props(String name) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, DuskholmMod.id(name)));
	}

	private static Supplier<Item> item(String name, Function<Item.Properties, Item> factory) {
		Supplier<Item> registered = Platforms.get().registerItem(name, () -> factory.apply(props(name)));
		ALL.add(registered);
		return registered;
	}

	private static void woodItems(WoodSet set) {
		set.parts().forEach((name, block) -> {
			if (name.endsWith("_door")) {
				item(name, properties -> new DoubleHighBlockItem(block.get(), properties.useBlockDescriptionPrefix()));
			} else {
				blockItem(name, block);
			}
		});
	}

	private static Supplier<Item> blockItem(String name, Supplier<Block> block) {
		return item(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
	}

	private static Supplier<Item> armor(String name, ArmorType type) {
		return item(name, properties -> new Item(properties.humanoidArmor(ModArmorMaterials.DUSKITE, type)));
	}

	private static Supplier<Item> sovereignArmor(String name, ArmorType type) {
		return item(name, properties -> new SovereignArmorItem(properties.rarity(Rarity.RARE).fireResistant()
				.humanoidArmor(ModArmorMaterials.SOVEREIGN_DUSKITE, type)));
	}

	private static Consumable pearlEffects() {
		return Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
				new MobEffectInstance(MobEffects.WATER_BREATHING, 3600), new MobEffectInstance(MobEffects.NIGHT_VISION, 3600)))).build();
	}

	private static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	private static Consumable skewerEffects() {
		return Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(
				new MobEffectInstance(MobEffects.NIGHT_VISION, DuskholmConfig.get().skewerNightVisionTicks()))).build();
	}

	public static void register() {
		ToolMaterial tier = DuskiteTier.MATERIAL;
		DUSK_SHARD = item("dusk_shard", properties -> new Item(properties.stacksTo(16)));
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
		RAW_DUSKITE = item("raw_duskite", Item::new);
		DUSKITE_INGOT = item("duskite_ingot", Item::new);
		DUSKITE_SWORD = item("duskite_sword", properties -> new Item(properties.sword(tier, 3.0F, -2.4F)));
		DUSKITE_PICKAXE = item("duskite_pickaxe", properties -> new Item(properties.pickaxe(tier, 1.0F, -2.8F)));
		DUSKITE_AXE = item("duskite_axe", properties -> new AxeItem(tier, 5.0F, -3.0F, properties));
		DUSKITE_SHOVEL = item("duskite_shovel", properties -> new ShovelItem(tier, 1.5F, -3.0F, properties));
		DUSKITE_HOE = item("duskite_hoe", properties -> new HoeItem(tier, -3.0F, 0.0F, properties));
		DUSKITE_HELMET = armor("duskite_helmet", ArmorType.HELMET);
		DUSKITE_CHESTPLATE = armor("duskite_chestplate", ArmorType.CHESTPLATE);
		DUSKITE_LEGGINGS = armor("duskite_leggings", ArmorType.LEGGINGS);
		DUSKITE_BOOTS = armor("duskite_boots", ArmorType.BOOTS);
		HEART_OF_DUSK = item("heart_of_dusk", properties -> new Item(properties.rarity(Rarity.EPIC).fireResistant().stacksTo(1)));
		SOVEREIGN_CORE = item("sovereign_core", properties -> new Item(properties.rarity(Rarity.RARE).fireResistant()));
		SOVEREIGN_HELMET = sovereignArmor("sovereign_helmet", ArmorType.HELMET);
		SOVEREIGN_CHESTPLATE = sovereignArmor("sovereign_chestplate", ArmorType.CHESTPLATE);
		SOVEREIGN_LEGGINGS = sovereignArmor("sovereign_leggings", ArmorType.LEGGINGS);
		SOVEREIGN_BOOTS = sovereignArmor("sovereign_boots", ArmorType.BOOTS);
		STAR_SEAL = item("star_seal", properties -> new Item(properties.rarity(Rarity.UNCOMMON)));
		WATCHER_FEATHER = item("watcher_feather",
				properties -> new WatcherFeatherItem(properties.rarity(Rarity.RARE).stacksTo(1)));
		GRAVE_BELL = item("grave_bell",
				properties -> new GraveBellItem(properties.rarity(Rarity.RARE).stacksTo(1)));
		MIRE_PEARL = item("mire_pearl", properties -> new Item(properties.rarity(Rarity.UNCOMMON).stacksTo(16)
				.food(new FoodProperties.Builder().alwaysEdible().build(), pearlEffects())));
		VEIL_LANTERN = item("veil_lantern",
				properties -> new VeilLanternItem(properties.rarity(Rarity.RARE).stacksTo(1)));
		MIST_LURE = item("mist_lure",
				properties -> new MistLureItem(properties.rarity(Rarity.RARE).stacksTo(1)));
		STARROOT = item("starroot", properties -> new BlockItem(ModBlocks.STARROOT_CROP.get(), properties.useItemDescriptionPrefix().food(food(3, 0.4F))));
		DUSKGRAIN = item("duskgrain", properties -> new Item(properties));
		DUSKGRAIN_SEEDS = item("duskgrain_seeds", properties -> new BlockItem(ModBlocks.DUSKGRAIN_CROP.get(), properties.useItemDescriptionPrefix()));
		STARROOT_SKEWER = item("starroot_skewer", properties -> new Item(properties.food(food(7, 0.8F), skewerEffects())));
		DUSKGRAIN_LOAF = item("duskgrain_loaf", properties -> new Item(properties.food(food(6, 0.6F))));
		ROASTED_STARROOT = item("roasted_starroot", properties -> new Item(properties.food(food(6, 0.8F))));
		DUSK_PEDDLER_SPAWN_EGG = item("dusk_peddler_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.DUSK_PEDDLER.get())));
		CRYPT_SIGIL = blockItem("crypt_sigil", ModBlocks.CRYPT_SIGIL);
		CRYPT_PLATE = blockItem("crypt_plate", ModBlocks.CRYPT_PLATE);
		CRYPT_GATE = blockItem("crypt_gate", ModBlocks.CRYPT_GATE);
		CRYPT_CUSTODIAN_SPAWN_EGG = item("crypt_custodian_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.CRYPT_CUSTODIAN.get())));
		MIST_WEAVER_SPAWN_EGG = item("mist_weaver_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MIST_WEAVER.get())));
		MIST_SILK = item("mist_silk",
				properties -> new Item(properties.rarity(Rarity.UNCOMMON)));
		SILK_HOOK = item("silk_hook",
				properties -> new SilkHookItem(properties.rarity(Rarity.RARE).stacksTo(1)));
		SILK_COCOON = blockItem("silk_cocoon", ModBlocks.SILK_COCOON);
		MIST_SPIDERLING_SPAWN_EGG = item("mist_spiderling_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MIST_SPIDERLING.get())));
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
		STAR_FRAGMENT = item("star_fragment", properties -> new Item(properties.rarity(Rarity.UNCOMMON)));
		blockItem("star_lantern", ModBlocks.STAR_LANTERN);
		blockItem("telescope", ModBlocks.TELESCOPE);
		HOLLOW_MOSS = blockItem("hollow_moss", ModBlocks.HOLLOW_MOSS);
		HOLLOW_FUNGUS = blockItem("hollow_fungus", ModBlocks.HOLLOW_FUNGUS);
		RUNE_STONE = blockItem("rune_stone", ModBlocks.RUNE_STONE);
		SPECTRAL_LILY = item("spectral_lily",
				properties -> new PlaceOnWaterBlockItem(ModBlocks.SPECTRAL_LILY.get(), properties.useBlockDescriptionPrefix()));
		DUSK_RAY_SPAWN_EGG = item("dusk_ray_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.DUSK_RAY.get())));
		PRISM_BEETLE_SPAWN_EGG = item("prism_beetle_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.PRISM_BEETLE.get())));
		MARSH_WISP_SPAWN_EGG = item("marsh_wisp_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MARSH_WISP.get())));
		LAMP_SNAIL_SPAWN_EGG = item("lamp_snail_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.LAMP_SNAIL.get())));
		MIRE_LURKER_SPAWN_EGG = item("mire_lurker_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MIRE_LURKER.get())));
		MIRE_MATRIARCH_SPAWN_EGG = item("mire_matriarch_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MIRE_MATRIARCH.get())));
		GLIMMERHEN_SPAWN_EGG = item("glimmerhen_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.GLIMMERHEN.get())));
		GLOOMHORN_SPAWN_EGG = item("gloomhorn_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.GLOOMHORN.get())));
		SHADE_SPAWN_EGG = item("shade_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.SHADE.get())));
		DUSK_SOVEREIGN_SPAWN_EGG = item("dusk_sovereign_spawn_egg",
				properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.DUSK_SOVEREIGN.get())));
	}
}
