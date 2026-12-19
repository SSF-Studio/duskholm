package dev.santiagosantofimio.duskholm.registry;

import dev.santiagosantofimio.duskholm.world.feature.HollowCryptFeature;
import dev.santiagosantofimio.duskholm.world.feature.HollowObeliskFeature;
import dev.santiagosantofimio.duskholm.world.feature.BoneArchFeature;
import dev.santiagosantofimio.duskholm.world.feature.HollowPillarFeature;
import dev.santiagosantofimio.duskholm.world.feature.MarshPoolFeature;
import dev.santiagosantofimio.duskholm.world.feature.GhostTreeFeature;
import dev.santiagosantofimio.duskholm.world.feature.CrystalSpireFeature;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.world.feature.GiantGlowcapFeature;
import dev.santiagosantofimio.duskholm.world.feature.GloamWillowFeature;
import dev.santiagosantofimio.duskholm.world.feature.HangingVinesFeature;

public final class ModFeatures {

	private ModFeatures() {
	}

	public static void register() {
		Platforms.get().registerFeature("crystal_spire", () -> CrystalSpireFeature.CODEC);
		Platforms.get().registerFeature("ghost_tree", () -> GhostTreeFeature.CODEC);
		Platforms.get().registerFeature("marsh_pool", () -> MarshPoolFeature.CODEC);
		Platforms.get().registerFeature("hollow_pillar", () -> HollowPillarFeature.CODEC);
		Platforms.get().registerFeature("bone_arch", () -> BoneArchFeature.CODEC);
		Platforms.get().registerFeature("hollow_obelisk", () -> HollowObeliskFeature.CODEC);
		Platforms.get().registerFeature("hollow_crypt", () -> HollowCryptFeature.CODEC);
		Platforms.get().registerFeature("gloam_willow", () -> GloamWillowFeature.CODEC);
		Platforms.get().registerFeature("giant_glowcap", () -> GiantGlowcapFeature.CODEC);
		Platforms.get().registerFeature("hanging_vines", () -> HangingVinesFeature.CODEC);
	}
}
