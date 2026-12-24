package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.entity.CryptCustodianEntity;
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

public class CustodianGameTests implements FabricGameTest {

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new GameTestAssertException(message);
		}
	}

	private static Zombie victim(GameTestHelper helper, int x, int z) {
		return helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(x, 2, z));
	}

	private static CryptCustodianEntity custodian(GameTestHelper helper) {
		return helper.spawnWithNoFreeWill(ModEntities.CRYPT_CUSTODIAN.get(), new BlockPos(4, 2, 4));
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void custodianSlamHurtsAndPushesBack(GameTestHelper helper) {
		CryptCustodianEntity custodian = custodian(helper);
		Zombie target = victim(helper, 6, 4);
		custodian.setTarget(target);
		float health = target.getMaxHealth();
		helper.succeedWhen(() -> {
			custodian.setTarget(target);
			check(target.getHealth() < health, "the slam should hurt nearby creatures");
			custodian.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void custodianTakesHalfDamageWhileSlamming(GameTestHelper helper) {
		CryptCustodianEntity custodian = custodian(helper);
		Zombie target = victim(helper, 6, 4);
		custodian.setTarget(target);
		helper.succeedWhen(() -> {
			custodian.setTarget(target);
			check(custodian.isSlamming(), "waiting for the wind-up");
			float before = custodian.getHealth();
			custodian.invulnerableTime = 0;
			custodian.hurt(DamageSource.MAGIC, 10.0F);
			float lost = before - custodian.getHealth();
			custodian.discard();
			target.discard();
			check(Math.abs(lost - 5.0F) < 0.01F, "half damage expected, lost " + lost);
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 400)
	public void hurtCustodianSummonsShades(GameTestHelper helper) {
		CryptCustodianEntity custodian = custodian(helper);
		Zombie target = victim(helper, 8, 4);
		custodian.setTarget(target);
		custodian.setHealth(custodian.getMaxHealth() * 0.4F);
		helper.succeedWhen(() -> {
			custodian.setTarget(target);
			List<ShadeEntity> shades = helper.getLevel().getEntitiesOfClass(ShadeEntity.class,
					custodian.getBoundingBox().inflate(12.0));
			check(!shades.isEmpty(), "a hurt custodian should call shades");
			check(shades.size() <= 3, "too many shades: " + shades.size());
			shades.forEach(ShadeEntity::discard);
			custodian.discard();
			target.discard();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 300)
	public void healthyCustodianSummonsNothing(GameTestHelper helper) {
		CryptCustodianEntity custodian = custodian(helper);
		Zombie target = victim(helper, 12, 4);
		custodian.setTarget(target);
		helper.runAfterDelay(120, () -> {
			check(helper.getLevel().getEntitiesOfClass(ShadeEntity.class, custodian.getBoundingBox().inflate(16.0), shade -> shade.getTarget() == target).isEmpty(),
					"a healthy custodian should not call shades");
			custodian.discard();
			target.discard();
			helper.succeed();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 100)
	public void custodianDropsTheVeilLantern(GameTestHelper helper) {
		CryptCustodianEntity custodian = custodian(helper);
		custodian.kill();
		helper.runAfterDelay(5, () -> {
			List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, custodian.getBoundingBox().inflate(6.0));
			check(drops.stream().anyMatch(drop -> drop.getItem().is(ModItems.VEIL_LANTERN.get())), "no veil lantern dropped");
			drops.forEach(Entity::discard);
			helper.succeed();
		});
	}
}
