package dev.santiagosantofimio.duskholm.registry;

import dev.santiagosantofimio.duskholm.entity.MistSpiderlingEntity;
import dev.santiagosantofimio.duskholm.entity.MistWeaverEntity;
import dev.santiagosantofimio.duskholm.entity.DuskPeddlerEntity;
import dev.santiagosantofimio.duskholm.entity.CryptCustodianEntity;
import dev.santiagosantofimio.duskholm.entity.LampSnailEntity;
import dev.santiagosantofimio.duskholm.entity.MarshWispEntity;
import dev.santiagosantofimio.duskholm.entity.PrismBeetleEntity;
import dev.santiagosantofimio.duskholm.entity.DuskRayEntity;
import net.minecraft.world.entity.monster.Monster;
import dev.santiagosantofimio.duskholm.entity.MireMatriarchEntity;
import dev.santiagosantofimio.duskholm.entity.MireLurkerEntity;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.entity.DuskSovereignEntity;
import dev.santiagosantofimio.duskholm.entity.GlimmerhenEntity;
import dev.santiagosantofimio.duskholm.entity.GloomhornEntity;
import dev.santiagosantofimio.duskholm.entity.ShadeEntity;
import dev.santiagosantofimio.duskholm.platform.Platform;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {

	public static Supplier<EntityType<GlimmerhenEntity>> GLIMMERHEN;
	public static Supplier<EntityType<GloomhornEntity>> GLOOMHORN;
	public static Supplier<EntityType<ShadeEntity>> SHADE;
	public static Supplier<EntityType<DuskSovereignEntity>> DUSK_SOVEREIGN;

	public static Supplier<EntityType<MireLurkerEntity>> MIRE_LURKER;
	public static Supplier<EntityType<MireMatriarchEntity>> MIRE_MATRIARCH;

	public static Supplier<EntityType<DuskRayEntity>> DUSK_RAY;
	public static Supplier<EntityType<CryptCustodianEntity>> CRYPT_CUSTODIAN;
	public static Supplier<EntityType<MistWeaverEntity>> MIST_WEAVER;
	public static Supplier<EntityType<MistSpiderlingEntity>> MIST_SPIDERLING;
	public static Supplier<EntityType<DuskPeddlerEntity>> DUSK_PEDDLER;
	public static Supplier<EntityType<PrismBeetleEntity>> PRISM_BEETLE;
	public static Supplier<EntityType<MarshWispEntity>> MARSH_WISP;
	public static Supplier<EntityType<LampSnailEntity>> LAMP_SNAIL;

	private ModEntities() {
	}

	public static void register() {
		Platform platform = Platforms.get();
		GLIMMERHEN = platform.registerEntityType("glimmerhen", () -> EntityType.Builder
				.of(GlimmerhenEntity::new, MobCategory.CREATURE).sized(0.4F, 0.7F).clientTrackingRange(8)
				.build(DuskholmMod.id("glimmerhen").toString()));
		GLOOMHORN = platform.registerEntityType("gloomhorn", () -> EntityType.Builder
				.of(GloomhornEntity::new, MobCategory.CREATURE).sized(0.9F, 1.4F).clientTrackingRange(10)
				.build(DuskholmMod.id("gloomhorn").toString()));
		SHADE = platform.registerEntityType("shade", () -> EntityType.Builder
				.of(ShadeEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8)
				.build(DuskholmMod.id("shade").toString()));
		DUSK_SOVEREIGN = platform.registerEntityType("dusk_sovereign", () -> EntityType.Builder
				.of(DuskSovereignEntity::new, MobCategory.MONSTER).sized(1.2F, 3.6F).clientTrackingRange(12)
				.fireImmune().build(DuskholmMod.id("dusk_sovereign").toString()));
		MIRE_LURKER = platform.registerEntityType("mire_lurker", () -> EntityType.Builder
				.of(MireLurkerEntity::new, MobCategory.MONSTER).sized(1.0F, 0.7F).clientTrackingRange(8)
				.build(DuskholmMod.id("mire_lurker").toString()));
		MIRE_MATRIARCH = platform.registerEntityType("mire_matriarch", () -> EntityType.Builder
				.of(MireMatriarchEntity::new, MobCategory.MONSTER).sized(2.4F, 1.5F).clientTrackingRange(10)
				.build(DuskholmMod.id("mire_matriarch").toString()));

		CRYPT_CUSTODIAN = platform.registerEntityType("crypt_custodian", () -> EntityType.Builder
				.of(CryptCustodianEntity::new, MobCategory.MONSTER).sized(1.3F, 2.9F).clientTrackingRange(10)
				.build(DuskholmMod.id("crypt_custodian").toString()));
		MIST_WEAVER = platform.registerEntityType("mist_weaver", () -> EntityType.Builder
				.of(MistWeaverEntity::new, MobCategory.MONSTER).sized(2.2F, 1.4F).clientTrackingRange(12)
				.build(DuskholmMod.id("mist_weaver").toString()));
		MIST_SPIDERLING = platform.registerEntityType("mist_spiderling", () -> EntityType.Builder
				.of(MistSpiderlingEntity::new, MobCategory.MONSTER).sized(0.8F, 0.55F).clientTrackingRange(8)
				.build(DuskholmMod.id("mist_spiderling").toString()));
		DUSK_PEDDLER = platform.registerEntityType("dusk_peddler", () -> EntityType.Builder
				.of(DuskPeddlerEntity::new, MobCategory.CREATURE).sized(0.6F, 1.95F).clientTrackingRange(10)
				.build(DuskholmMod.id("dusk_peddler").toString()));
		platform.registerAttributes(DUSK_PEDDLER, DuskPeddlerEntity::createAttributes);
		platform.registerAttributes(CRYPT_CUSTODIAN, CryptCustodianEntity::createAttributes);
		platform.registerAttributes(MIST_WEAVER, MistWeaverEntity::createAttributes);
		platform.registerAttributes(MIST_SPIDERLING, MistSpiderlingEntity::createAttributes);
		platform.registerAttributes(MIRE_LURKER, MireLurkerEntity::createAttributes);
		platform.registerAttributes(MIRE_MATRIARCH, MireMatriarchEntity::createAttributes);
		platform.registerSpawnPlacement(MIRE_LURKER, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Monster::checkMonsterSpawnRules);
		DUSK_RAY = platform.registerEntityType("dusk_ray", () -> EntityType.Builder
				.of(DuskRayEntity::new, MobCategory.CREATURE).sized(1.8F, 0.6F).clientTrackingRange(8)
				.build(DuskholmMod.id("dusk_ray").toString()));
		platform.registerAttributes(DUSK_RAY, DuskRayEntity::createAttributes);
		platform.registerSpawnPlacement(DUSK_RAY, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
		PRISM_BEETLE = platform.registerEntityType("prism_beetle", () -> EntityType.Builder
				.of(PrismBeetleEntity::new, MobCategory.CREATURE).sized(0.9F, 0.8F).clientTrackingRange(8)
				.build(DuskholmMod.id("prism_beetle").toString()));
		platform.registerAttributes(PRISM_BEETLE, PrismBeetleEntity::createAttributes);
		platform.registerSpawnPlacement(PRISM_BEETLE, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
		MARSH_WISP = platform.registerEntityType("marsh_wisp", () -> EntityType.Builder
				.of(MarshWispEntity::new, MobCategory.CREATURE).sized(0.6F, 0.8F).clientTrackingRange(8)
				.build(DuskholmMod.id("marsh_wisp").toString()));
		platform.registerAttributes(MARSH_WISP, MarshWispEntity::createAttributes);
		platform.registerSpawnPlacement(MARSH_WISP, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
		LAMP_SNAIL = platform.registerEntityType("lamp_snail", () -> EntityType.Builder
				.of(LampSnailEntity::new, MobCategory.CREATURE).sized(0.8F, 0.9F).clientTrackingRange(8)
				.build(DuskholmMod.id("lamp_snail").toString()));
		platform.registerAttributes(LAMP_SNAIL, LampSnailEntity::createAttributes);
		platform.registerSpawnPlacement(LAMP_SNAIL, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
		platform.registerAttributes(GLIMMERHEN, GlimmerhenEntity::createAttributes);
		platform.registerAttributes(GLOOMHORN, GloomhornEntity::createAttributes);
		platform.registerAttributes(SHADE, ShadeEntity::createAttributes);
		platform.registerAttributes(DUSK_SOVEREIGN, DuskSovereignEntity::createAttributes);

		platform.registerSpawnPlacement(GLIMMERHEN, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
		platform.registerSpawnPlacement(GLOOMHORN, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP));
		platform.registerSpawnPlacement(SHADE, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				ShadeEntity::checkSpawn);
	}
}
