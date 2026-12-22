package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.entity.MistWeaverEntity;
import net.minecraft.world.effect.MobEffects;
import dev.santiagosantofimio.duskholm.entity.ShadeEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;

public class WeaverGameTests implements FabricGameTest {

	private static Zombie victim(GameTestHelper helper, int x, int z) {
		return helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(x, 2, z));
	}

	private static MistWeaverEntity weaver(GameTestHelper helper) {
		return helper.spawnWithNoFreeWill(ModEntities.MIST_WEAVER.get(), new BlockPos(4, 2, 4));
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void mistWeaverPulseDarkensNearby(GameTestHelper helper) {
		MistWeaverEntity weaver = weaver(helper);
		helper.assertTrue(weaver.getMaxHealth() == 240.0F, "health " + weaver.getMaxHealth());
		Zombie target = victim(helper, 8, 4);
		target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0);
		target.setHealth(400.0F);
		weaver.setTarget(target);
		helper.succeedWhen(() -> {
			weaver.setTarget(target);
			helper.assertTrue(target.hasEffect(MobEffects.DARKNESS), "the mist pulse should affect nearby creatures, alive " + target.isAlive() + ", target " + weaver.getTarget());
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
			weaver.setTarget(target);
			helper.assertTrue(!helper.getLevel().getEntitiesOfClass(dev.santiagosantofimio.duskholm.entity.MistSpiderlingEntity.class, weaver.getBoundingBox().inflate(20.0)).isEmpty(), "no brood yet");
			weaver.discard();
			target.discard();
		});
	}
}
