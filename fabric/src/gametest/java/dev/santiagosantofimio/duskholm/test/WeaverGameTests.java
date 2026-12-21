package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.entity.MistWeaverEntity;
import net.minecraft.world.effect.MobEffects;
import dev.santiagosantofimio.duskholm.entity.ShadeEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.world.damagesource.DamageSource;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;

public class WeaverGameTests implements FabricGameTest {

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new GameTestAssertException(message);
		}
	}

	private static Zombie victim(GameTestHelper helper, int x, int z) {
		return helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(x, 2, z));
	}

	private static MistWeaverEntity weaver(GameTestHelper helper) {
		return helper.spawnWithNoFreeWill(ModEntities.MIST_WEAVER.get(), new BlockPos(4, 2, 4));
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void mistWeaverPulseDarkensNearby(GameTestHelper helper) {
		MistWeaverEntity weaver = weaver(helper);
		check(weaver.getMaxHealth() == 240.0F, "health " + weaver.getMaxHealth());
		Zombie target = victim(helper, 8, 4);
		weaver.setTarget(target);
		helper.succeedWhen(() -> {
			check(target.hasEffect(MobEffects.BLINDNESS), "the mist pulse should affect nearby creatures");
			weaver.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void mistWeaverCallsBroodWhenHurt(GameTestHelper helper) {
		MistWeaverEntity weaver = weaver(helper);
		Zombie target = victim(helper, 12, 12);
		weaver.setHealth(weaver.getMaxHealth() * 0.3F);
		weaver.setTarget(target);
		helper.succeedWhen(() -> {
			check(!helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.CaveSpider.class, weaver.getBoundingBox().inflate(20.0)).isEmpty(), "no brood yet");
			weaver.discard();
			target.discard();
		});
	}
}
