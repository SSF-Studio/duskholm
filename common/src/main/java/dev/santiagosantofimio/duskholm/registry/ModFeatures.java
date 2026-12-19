package dev.santiagosantofimio.duskholm.registry;

import dev.santiagosantofimio.duskholm.world.feature.HollowCryptFeature;
import dev.santiagosantofimio.duskholm.world.feature.MarshPoolFeature;
import dev.santiagosantofimio.duskholm.world.feature.HangingVinesFeature;
import dev.santiagosantofimio.duskholm.world.feature.GloamWillowFeature;
import dev.santiagosantofimio.duskholm.world.feature.GiantGlowcapFeature;
import dev.santiagosantofimio.duskholm.world.feature.GhostTreeFeature;
import dev.santiagosantofimio.duskholm.world.feature.CrystalSpireFeature;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.world.DuskwoodTreeFeature;
import dev.santiagosantofimio.duskholm.world.TemplateFeature;

public final class ModFeatures {

	private ModFeatures() {
	}

	public static void register() {
		Platforms.get().registerFeature("crystal_spire", CrystalSpireFeature::new);
		Platforms.get().registerFeature("ghost_tree", GhostTreeFeature::new);
		Platforms.get().registerFeature("marsh_pool", MarshPoolFeature::new);
		Platforms.get().registerFeature("hollow_crypt", HollowCryptFeature::new);
		Platforms.get().registerFeature("gloam_willow", GloamWillowFeature::new);
		Platforms.get().registerFeature("giant_glowcap", GiantGlowcapFeature::new);
		Platforms.get().registerFeature("hanging_vines", HangingVinesFeature::new);
		Platforms.get().registerFeature("duskwood_tree", DuskwoodTreeFeature::new);
		Platforms.get().registerFeature("template", TemplateFeature::new);
	}
}
