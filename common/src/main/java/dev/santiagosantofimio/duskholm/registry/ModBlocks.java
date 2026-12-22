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
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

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

	static Properties props(String name) {
		return Properties.of().setId(ResourceKey.create(Registries.BLOCK, DuskholmMod.id(name)));
	}

	private static Supplier<Block> block(String name, Function<Properties, Block> factory) {
		return Platforms.get().registerBlock(name, () -> factory.apply(props(name)));
	}

	public static void register() {
		STAR_ALTAR = block("star_altar", properties -> new StarAltarBlock(properties
				.mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 30.0F).sound(BlockSoundSets.AMETHYST_BLOCK)
				.lightLevel(state -> 8).requiresCorrectToolForDrops()));
		CONSTELLATION_PILLAR = block("constellation_pillar", properties -> new ConstellationPillarBlock(properties
				.mapColor(MapColor.COLOR_BLUE).strength(3.0F, 30.0F).sound(BlockSoundSets.DEEPSLATE_BRICKS)
				.lightLevel(state -> state.getValue(ConstellationPillarBlock.CHARGED) ? 10 : 0)
				.requiresCorrectToolForDrops()));
		DUSK_STONE = block("dusk_stone", properties -> new Block(properties
				.mapColor(MapColor.COLOR_BLUE).strength(1.5F, 6.0F).sound(BlockSoundSets.TUFF).requiresCorrectToolForDrops()));
		DUSK_SOIL = block("dusk_soil", properties -> new Block(properties
				.mapColor(MapColor.COLOR_PURPLE).strength(0.5F).sound(BlockSoundSets.MOSS)));
		DUSKWOOD_LOG = block("duskwood_log", properties -> new RotatedPillarBlock(properties
				.mapColor(MapColor.COLOR_BLUE).strength(2.0F).sound(BlockSoundSets.WOOD)));
		DUSKWOOD_PLANKS = block("duskwood_planks", properties -> new Block(properties
				.mapColor(MapColor.COLOR_BLUE).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD)));
		DUSKWOOD_LEAVES = block("duskwood_leaves", properties -> new UntintedParticleLeavesBlock(0.01F, ParticleTypes.CHERRY_LEAVES, Optional.empty(), properties
				.mapColor(MapColor.COLOR_PURPLE).strength(0.2F).sound(BlockSoundSets.AZALEA_LEAVES).noOcclusion()
				.isValidSpawn((state, level, pos, type) -> false).isSuffocating((state, level, pos) -> false)
				.isViewBlocking((state, level, pos, box) -> false)));
		GLOW_BLOOM = block("glow_bloom", properties -> new GlowBloomBlock(properties
				.mapColor(MapColor.COLOR_LIGHT_BLUE).noCollision().instabreak().sound(BlockSoundSets.GRASS)
				.lightLevel(state -> 10).pushReaction(PushReaction.POPPED)));
		DUSK_CRYSTAL_BLOCK = block("dusk_crystal_block", properties -> new Block(properties
				.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5F).sound(BlockSoundSets.AMETHYST_BLOCK).lightLevel(state -> 12)
				.requiresCorrectToolForDrops()));
		DUSKITE_ORE = block("duskite_ore", properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties
				.mapColor(MapColor.COLOR_BLUE).strength(3.0F, 3.0F).requiresCorrectToolForDrops()));
		DEEPSLATE_DUSKITE_ORE = block("deepslate_duskite_ore", properties -> new DropExperienceBlock(UniformInt.of(2, 5),
				properties.mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).sound(BlockSoundSets.DEEPSLATE)
						.requiresCorrectToolForDrops()));
		GLOAM_TURF = block("gloam_turf", properties -> new Block(properties.mapColor(MapColor.COLOR_CYAN).strength(0.6F).sound(BlockSoundSets.GRASS)));
		GLOAM_GRASS = block("gloam_grass", properties -> new GloamGrassBlock(properties.mapColor(MapColor.COLOR_CYAN).noCollision()
				.instabreak().replaceable().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
		LANTERN_VINE = block("lantern_vine", properties -> new LanternVineBlock(properties.mapColor(MapColor.COLOR_YELLOW).noCollision()
				.instabreak().sound(BlockSoundSets.CAVE_VINES).lightLevel(state -> 12)));
		GLOWCAP_BLOCK = block("glowcap_block", properties -> new Block(properties.mapColor(MapColor.COLOR_PURPLE).strength(0.4F)
				.sound(BlockSoundSets.WART_BLOCK).lightLevel(state -> 9)));
		GLOWCAP_STEM = block("glowcap_stem", properties -> new RotatedPillarBlock(properties.mapColor(MapColor.TERRACOTTA_WHITE)
				.strength(0.8F).sound(BlockSoundSets.STEM)));
		PRISM_SOIL = block("prism_soil", properties -> new Block(properties.mapColor(MapColor.ICE).strength(0.6F).sound(BlockSoundSets.CALCITE)));
		ROSE_CRYSTAL_BLOCK = block("rose_crystal_block", properties -> new Block(properties.mapColor(MapColor.COLOR_PINK).strength(0.8F)
				.sound(BlockSoundSets.AMETHYST_BLOCK).lightLevel(state -> 7)));
		CRYSTAL_CLUSTER = block("crystal_cluster", properties -> new GloamGrassBlock(properties.mapColor(MapColor.DIAMOND).noCollision()
				.instabreak().sound(BlockSoundSets.AMETHYST_CLUSTER).lightLevel(state -> 9)));
		PRISM_GRASS = block("prism_grass", properties -> new GloamGrassBlock(properties.mapColor(MapColor.ICE).noCollision().instabreak()
				.replaceable().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
		GHOST_REED = block("ghost_reed", properties -> new GloamGrassBlock(properties.mapColor(MapColor.COLOR_LIGHT_GRAY).noCollision()
				.instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 4)));
		SPECTRAL_LILY = block("spectral_lily", properties -> new SpectralLilyBlock(properties.mapColor(MapColor.PLANT).instabreak()
				.sound(BlockSoundSets.LILY_PAD).noOcclusion().lightLevel(state -> 6)));
		GHOST_MOSS = block("ghost_moss", properties -> new LanternVineBlock(properties.mapColor(MapColor.COLOR_LIGHT_GREEN).noCollision()
				.instabreak().sound(BlockSoundSets.CAVE_VINES)));
		GHOSTWOOD_LOG = block("ghostwood_log", properties -> new RotatedPillarBlock(properties.mapColor(MapColor.COLOR_LIGHT_GRAY)
				.strength(2.0F).sound(BlockSoundSets.WOOD)));
		GHOSTWOOD_PLANKS = block("ghostwood_planks", properties -> new Block(properties.mapColor(MapColor.COLOR_LIGHT_GRAY)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD)));
		TELESCOPE = block("telescope", properties -> new TelescopeBlock(properties.mapColor(MapColor.COLOR_PURPLE)
				.strength(3.0F, 6.0F).sound(BlockSoundSets.METAL).noOcclusion()));
		STAR_LANTERN = block("star_lantern", properties -> new LanternBlock(properties.mapColor(MapColor.COLOR_LIGHT_BLUE)
				.strength(3.5F).sound(BlockSoundSets.LANTERN).noOcclusion().lightLevel(state -> 15)));
		DUSKWOOD = WoodSet.register("duskwood", MapColor.COLOR_BLUE, DUSKWOOD_PLANKS);
		GHOSTWOOD = WoodSet.register("ghostwood", MapColor.COLOR_LIGHT_GRAY, GHOSTWOOD_PLANKS);
		HOLLOW_MOSS = block("hollow_moss", properties -> new Block(properties.mapColor(MapColor.COLOR_BLUE).strength(0.6F).sound(BlockSoundSets.MOSS)));
		HOLLOW_FUNGUS = block("hollow_fungus", properties -> new GloamGrassBlock(properties.mapColor(MapColor.COLOR_CYAN).noCollision()
				.instabreak().sound(BlockSoundSets.FUNGUS).offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 9)));
		RUNE_STONE = block("rune_stone", properties -> new Block(properties.mapColor(MapColor.DEEPSLATE).strength(3.0F, 6.0F)
				.requiresCorrectToolForDrops().sound(BlockSoundSets.DEEPSLATE).lightLevel(state -> 10)));
		MIST_GEYSER = block("mist_geyser", properties -> new MistGeyserBlock(properties
				.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0F, 6.0F).sound(BlockSoundSets.TUFF).lightLevel(state -> 9)
				.requiresCorrectToolForDrops()));
		CRYPT_SIGIL = block("crypt_sigil", properties -> new CryptSigilBlock(properties.mapColor(MapColor.DEEPSLATE)
				.strength(-1.0F, 3600000.0F).sound(BlockSoundSets.DEEPSLATE_BRICKS).lightLevel(state -> state.getValue(CryptSigilBlock.LIT) ? 12 : 3)));
		CRYPT_PLATE = block("crypt_plate", properties -> new CryptPlateBlock(properties.mapColor(MapColor.DEEPSLATE)
				.strength(3.0F, 6.0F).sound(BlockSoundSets.DEEPSLATE_TILES).requiresCorrectToolForDrops()));
		CRYPT_GATE = block("crypt_gate", properties -> new Block(properties.mapColor(MapColor.DEEPSLATE)
				.strength(-1.0F, 3600000.0F).sound(BlockSoundSets.DEEPSLATE_BRICKS).lightLevel(state -> 5)));
		SILK_COCOON = block("silk_cocoon", properties -> new SilkCocoonBlock(properties.mapColor(MapColor.WOOL)
				.strength(0.8F).sound(BlockSoundSets.WOOL).noOcclusion()));
		STARROOT_CROP = block("starroot_crop", properties -> new StarrootCropBlock(properties.mapColor(MapColor.COLOR_LIGHT_BLUE)
				.noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED).lightLevel(state -> 4)));
		DUSKGRAIN_CROP = block("duskgrain_crop", properties -> new DuskgrainCropBlock(properties.mapColor(MapColor.COLOR_PURPLE)
				.noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED)));
		DUSKITE_BLOCK = block("duskite_block", properties -> new Block(properties
				.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5.0F, 6.0F).sound(BlockSoundSets.METAL)
				.requiresCorrectToolForDrops()));
	}
}
