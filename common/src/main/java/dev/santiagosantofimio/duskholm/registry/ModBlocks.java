package dev.santiagosantofimio.duskholm.registry;

import net.minecraft.world.level.block.LanternBlock;
import dev.santiagosantofimio.duskholm.block.TelescopeBlock;
import dev.santiagosantofimio.duskholm.block.SilkCocoonBlock;
import dev.santiagosantofimio.duskholm.block.DuskgrainCropBlock;
import dev.santiagosantofimio.duskholm.block.StarrootCropBlock;
import dev.santiagosantofimio.duskholm.block.CryptSigilBlock;
import dev.santiagosantofimio.duskholm.block.CryptPlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import dev.santiagosantofimio.duskholm.block.SpectralLilyBlock;
import dev.santiagosantofimio.duskholm.block.LanternVineBlock;
import dev.santiagosantofimio.duskholm.block.GloamGrassBlock;
import dev.santiagosantofimio.duskholm.block.ConstellationPillarBlock;
import dev.santiagosantofimio.duskholm.block.StarAltarBlock;
import dev.santiagosantofimio.duskholm.block.GlowBloomBlock;
import dev.santiagosantofimio.duskholm.block.MistGeyserBlock;
import java.util.function.Supplier;
import net.minecraft.util.valueproviders.UniformInt;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.OreBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;

public final class ModBlocks {

	public static Supplier<Block> STAR_ALTAR;
	public static Supplier<Block> CONSTELLATION_PILLAR;
	public static Supplier<Block> DUSK_STONE;
	public static Supplier<Block> DUSK_SOIL;
	public static Supplier<Block> DUSKWOOD_LOG;
	public static Supplier<Block> DUSKWOOD_PLANKS;
	public static Supplier<Block> DUSKWOOD_LEAVES;
	public static Supplier<Block> GLOW_BLOOM;
	public static Supplier<Block> DUSK_CRYSTAL_BLOCK;
	public static Supplier<Block> DUSKITE_ORE;
	public static Supplier<Block> DEEPSLATE_DUSKITE_ORE;
	public static Supplier<Block> DUSKITE_BLOCK;

	public static Supplier<Block> MIST_GEYSER;
	public static Supplier<Block> CRYPT_SIGIL;
	public static Supplier<Block> CRYPT_PLATE;
	public static Supplier<Block> CRYPT_GATE;
	public static Supplier<Block> SILK_COCOON;
	public static Supplier<Block> STARROOT_CROP;
	public static Supplier<Block> DUSKGRAIN_CROP;

	public static Supplier<Block> GLOAM_TURF;
	public static Supplier<Block> GLOAM_GRASS;
	public static Supplier<Block> LANTERN_VINE;
	public static Supplier<Block> GLOWCAP_BLOCK;
	public static Supplier<Block> GLOWCAP_STEM;
	public static Supplier<Block> PRISM_SOIL;
	public static Supplier<Block> ROSE_CRYSTAL_BLOCK;
	public static Supplier<Block> CRYSTAL_CLUSTER;
	public static Supplier<Block> PRISM_GRASS;
	public static Supplier<Block> GHOST_REED;
	public static Supplier<Block> SPECTRAL_LILY;
	public static Supplier<Block> GHOST_MOSS;
	public static Supplier<Block> GHOSTWOOD_LOG;
	public static Supplier<Block> GHOSTWOOD_PLANKS;
	public static Supplier<Block> TELESCOPE;
	public static Supplier<Block> STAR_LANTERN;
	public static WoodSet DUSKWOOD;
	public static WoodSet GHOSTWOOD;
	public static Supplier<Block> HOLLOW_MOSS;
	public static Supplier<Block> HOLLOW_FUNGUS;
	public static Supplier<Block> RUNE_STONE;

	private ModBlocks() {
	}

	private static Supplier<Block> block(String name, Supplier<Block> factory) {
		return Platforms.get().registerBlock(name, factory);
	}

	public static void register() {
		STAR_ALTAR = block("star_altar", () -> new StarAltarBlock(Properties.of(Material.STONE, MaterialColor.COLOR_PURPLE)
				.strength(3.5F, 30.0F).sound(SoundType.AMETHYST).lightLevel(state -> 8).requiresCorrectToolForDrops()));
		CONSTELLATION_PILLAR = block("constellation_pillar", () -> new ConstellationPillarBlock(
				Properties.of(Material.STONE, MaterialColor.COLOR_BLUE).strength(3.0F, 30.0F).sound(SoundType.DEEPSLATE_BRICKS)
						.lightLevel(state -> state.getValue(ConstellationPillarBlock.CHARGED) ? 10 : 0)
						.requiresCorrectToolForDrops()));
		DUSK_STONE = block("dusk_stone", () -> new Block(Properties.of(Material.STONE, MaterialColor.COLOR_BLUE).strength(1.5F, 6.0F).sound(SoundType.TUFF).requiresCorrectToolForDrops()));
		DUSK_SOIL = block("dusk_soil", () -> new Block(Properties.of(Material.DIRT, MaterialColor.COLOR_PURPLE).strength(0.5F).sound(SoundType.MOSS)));
		DUSKWOOD_LOG = block("duskwood_log", () -> new RotatedPillarBlock(Properties.of(Material.WOOD, MaterialColor.COLOR_BLUE).strength(2.0F).sound(SoundType.WOOD)));
		DUSKWOOD_PLANKS = block("duskwood_planks", () -> new Block(Properties.of(Material.WOOD, MaterialColor.COLOR_BLUE).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
		DUSKWOOD_LEAVES = block("duskwood_leaves", () -> new LeavesBlock(Properties.of(Material.LEAVES, MaterialColor.COLOR_PURPLE).strength(0.2F).sound(SoundType.AZALEA_LEAVES).noOcclusion()
				.isValidSpawn((state, level, pos, type) -> false).isSuffocating((state, level, pos) -> false)
				.isViewBlocking((state, level, pos) -> false)));
		GLOW_BLOOM = block("glow_bloom", () -> new GlowBloomBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_LIGHT_BLUE).noCollission().instabreak().sound(SoundType.GRASS)
				.lightLevel(state -> 10)));
		DUSK_CRYSTAL_BLOCK = block("dusk_crystal_block", () -> new Block(Properties.of(Material.AMETHYST, MaterialColor.COLOR_LIGHT_BLUE).strength(1.5F).sound(SoundType.AMETHYST).lightLevel(state -> 12)
				.requiresCorrectToolForDrops()));
		DUSKITE_ORE = block("duskite_ore", () -> new OreBlock(
				Properties.of(Material.STONE, MaterialColor.COLOR_BLUE).strength(3.0F, 3.0F).requiresCorrectToolForDrops(),
				UniformInt.of(2, 5)));
		DEEPSLATE_DUSKITE_ORE = block("deepslate_duskite_ore", () -> new OreBlock(
				Properties.of(Material.STONE, MaterialColor.DEEPSLATE).strength(4.5F, 3.0F).sound(SoundType.DEEPSLATE)
						.requiresCorrectToolForDrops(),
				UniformInt.of(2, 5)));
		GLOAM_TURF = block("gloam_turf", () -> new Block(Properties.of(Material.GRASS, MaterialColor.COLOR_CYAN).strength(0.6F).sound(SoundType.GRASS)));
		GLOAM_GRASS = block("gloam_grass", () -> new GloamGrassBlock(Properties.of(Material.REPLACEABLE_PLANT, MaterialColor.COLOR_CYAN).noCollission()
				.instabreak().sound(SoundType.GRASS)));
		LANTERN_VINE = block("lantern_vine", () -> new LanternVineBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_YELLOW).noCollission()
				.instabreak().sound(SoundType.CAVE_VINES).lightLevel(state -> 12)));
		GLOWCAP_BLOCK = block("glowcap_block", () -> new Block(Properties.of(Material.WOOD, MaterialColor.COLOR_PURPLE).strength(0.4F)
				.sound(SoundType.WART_BLOCK).lightLevel(state -> 9)));
		GLOWCAP_STEM = block("glowcap_stem", () -> new RotatedPillarBlock(Properties.of(Material.WOOD, MaterialColor.TERRACOTTA_WHITE)
				.strength(0.8F).sound(SoundType.STEM)));
		PRISM_SOIL = block("prism_soil", () -> new Block(Properties.of(Material.DIRT, MaterialColor.ICE).strength(0.6F).sound(SoundType.CALCITE)));
		ROSE_CRYSTAL_BLOCK = block("rose_crystal_block", () -> new Block(Properties.of(Material.AMETHYST, MaterialColor.COLOR_PINK).strength(0.8F)
				.sound(SoundType.AMETHYST).lightLevel(state -> 7)));
		CRYSTAL_CLUSTER = block("crystal_cluster", () -> new GloamGrassBlock(Properties.of(Material.AMETHYST, MaterialColor.DIAMOND).noCollission()
				.instabreak().sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> 9)));
		PRISM_GRASS = block("prism_grass", () -> new GloamGrassBlock(Properties.of(Material.REPLACEABLE_PLANT, MaterialColor.ICE).noCollission().instabreak()
				.sound(SoundType.GRASS)));
		GHOST_REED = block("ghost_reed", () -> new GloamGrassBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_LIGHT_GRAY).noCollission()
				.instabreak().sound(SoundType.GRASS).lightLevel(state -> 4)));
		SPECTRAL_LILY = block("spectral_lily", () -> new SpectralLilyBlock(Properties.of(Material.PLANT, MaterialColor.PLANT).instabreak()
				.sound(SoundType.LILY_PAD).noOcclusion().lightLevel(state -> 6)));
		GHOST_MOSS = block("ghost_moss", () -> new LanternVineBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_LIGHT_GREEN).noCollission()
				.instabreak().sound(SoundType.CAVE_VINES)));
		GHOSTWOOD_LOG = block("ghostwood_log", () -> new RotatedPillarBlock(Properties.of(Material.WOOD, MaterialColor.COLOR_LIGHT_GRAY)
				.strength(2.0F).sound(SoundType.WOOD)));
		GHOSTWOOD_PLANKS = block("ghostwood_planks", () -> new Block(Properties.of(Material.WOOD, MaterialColor.COLOR_LIGHT_GRAY)
				.strength(2.0F, 3.0F).sound(SoundType.WOOD)));
		TELESCOPE = block("telescope", () -> new TelescopeBlock(Properties.of(Material.METAL, MaterialColor.COLOR_PURPLE)
				.strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
		STAR_LANTERN = block("star_lantern", () -> new LanternBlock(Properties.of(Material.METAL, MaterialColor.COLOR_LIGHT_BLUE)
				.strength(3.5F).sound(SoundType.LANTERN).noOcclusion().lightLevel(state -> 15)));
		DUSKWOOD = WoodSet.register("duskwood", MaterialColor.COLOR_BLUE, DUSKWOOD_PLANKS);
		GHOSTWOOD = WoodSet.register("ghostwood", MaterialColor.COLOR_LIGHT_GRAY, GHOSTWOOD_PLANKS);
		HOLLOW_MOSS = block("hollow_moss", () -> new Block(Properties.of(Material.MOSS, MaterialColor.COLOR_BLUE).strength(0.6F).sound(SoundType.MOSS)));
		HOLLOW_FUNGUS = block("hollow_fungus", () -> new GloamGrassBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_CYAN).noCollission()
				.instabreak().sound(SoundType.FUNGUS).lightLevel(state -> 9)));
		RUNE_STONE = block("rune_stone", () -> new Block(Properties.of(Material.STONE, MaterialColor.DEEPSLATE).strength(3.0F, 6.0F)
				.requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(state -> 10)));
		MIST_GEYSER = block("mist_geyser", () -> new MistGeyserBlock(
				Properties.of(Material.STONE, MaterialColor.COLOR_LIGHT_BLUE).strength(2.0F, 6.0F).sound(SoundType.TUFF)
						.lightLevel(state -> 9).requiresCorrectToolForDrops()));
		CRYPT_SIGIL = block("crypt_sigil", () -> new CryptSigilBlock(Properties.of(Material.STONE, MaterialColor.DEEPSLATE)
				.strength(-1.0F, 3600000.0F).sound(SoundType.DEEPSLATE_BRICKS).lightLevel(state -> state.getValue(CryptSigilBlock.LIT) ? 12 : 3)));
		CRYPT_PLATE = block("crypt_plate", () -> new CryptPlateBlock(Properties.of(Material.STONE, MaterialColor.DEEPSLATE)
				.strength(3.0F, 6.0F).sound(SoundType.DEEPSLATE_TILES).requiresCorrectToolForDrops()));
		CRYPT_GATE = block("crypt_gate", () -> new Block(Properties.of(Material.STONE, MaterialColor.DEEPSLATE)
				.strength(-1.0F, 3600000.0F).sound(SoundType.DEEPSLATE_BRICKS).lightLevel(state -> 5)));
		SILK_COCOON = block("silk_cocoon", () -> new SilkCocoonBlock(Properties.of(Material.WOOL, MaterialColor.WOOL)
				.strength(0.8F).sound(SoundType.WOOL).noOcclusion()));
		STARROOT_CROP = block("starroot_crop", () -> new StarrootCropBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_LIGHT_BLUE)
				.noCollission().randomTicks().instabreak().sound(SoundType.CROP).lightLevel(state -> 4)));
		DUSKGRAIN_CROP = block("duskgrain_crop", () -> new DuskgrainCropBlock(Properties.of(Material.PLANT, MaterialColor.COLOR_PURPLE)
				.noCollission().randomTicks().instabreak().sound(SoundType.CROP)));
		DUSKITE_BLOCK = block("duskite_block", () -> new Block(Properties.of(Material.METAL, MaterialColor.COLOR_LIGHT_BLUE).strength(5.0F, 6.0F).sound(SoundType.METAL)
				.requiresCorrectToolForDrops()));
	}
}
