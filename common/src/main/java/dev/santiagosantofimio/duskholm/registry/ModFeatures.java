package dev.santiagosantofimio.duskholm.registry;

import dev.santiagosantofimio.duskholm.world.feature.HollowCryptFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import dev.santiagosantofimio.duskholm.world.feature.HangingVinesFeature;
import dev.santiagosantofimio.duskholm.world.feature.GiantGlowcapFeature;
import dev.santiagosantofimio.duskholm.world.feature.GloamWillowFeature;
import dev.santiagosantofimio.duskholm.world.feature.HollowObeliskFeature;
import dev.santiagosantofimio.duskholm.world.feature.BoneArchFeature;
import dev.santiagosantofimio.duskholm.world.feature.HollowPillarFeature;
import dev.santiagosantofimio.duskholm.world.feature.MarshPoolFeature;
import dev.santiagosantofimio.duskholm.world.feature.GhostTreeFeature;
import dev.santiagosantofimio.duskholm.world.feature.CrystalSpireFeature;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.world.feature.StructureTemplateFeature;

public final class ModFeatures {

	private ModFeatures() {
	}

	public static void register() {
		Platforms.get().registerFeature("crystal_spire", () -> new CrystalSpireFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("ghost_tree", () -> new GhostTreeFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("marsh_pool", () -> new MarshPoolFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("hollow_pillar", () -> new HollowPillarFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("bone_arch", () -> new BoneArchFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("hollow_obelisk", () -> new HollowObeliskFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("hollow_crypt", () -> new HollowCryptFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("gloam_willow", () -> new GloamWillowFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("giant_glowcap", () -> new GiantGlowcapFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("hanging_vines", () -> new HangingVinesFeature(NoneFeatureConfiguration.CODEC));
		Platforms.get().registerFeature("template", StructureTemplateFeature::new);
	}
}
