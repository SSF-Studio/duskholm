package dev.santiagosantofimio.duskholm.test;

import dev.santiagosantofimio.duskholm.entity.CryptCustodianEntity;
import dev.santiagosantofimio.duskholm.entity.DuskSovereignEntity;
import dev.santiagosantofimio.duskholm.entity.MireMatriarchEntity;
import dev.santiagosantofimio.duskholm.entity.MistWeaverEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import java.util.function.BiPredicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameType;

public class BossBarGameTests implements FabricGameTest {

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new GameTestAssertException(message);
		}
	}

	private static ServerPlayer joinedPlayer(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		ServerPlayer player = new ServerPlayer(server, helper.getLevel(), new GameProfile(UUID.randomUUID(), "bar-watcher"));
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		new ServerGamePacketListenerImpl(server, connection, player);
		helper.getLevel().addNewPlayer(player);
		return player;
	}

	private static <T extends Monster> void showsTheBarOnlyNearby(GameTestHelper helper, EntityType<T> type,
			BiPredicate<T, ServerPlayer> showsBar, double tooFar, double tooHigh) {
		T boss = helper.spawnWithNoFreeWill(type, new BlockPos(4, 2, 4));
		ServerPlayer player = joinedPlayer(helper);
		player.setGameMode(GameType.SPECTATOR);
		boss.setNoGravity(true);
		player.setPos(boss.getX() + tooFar, boss.getY(), boss.getZ());
		boss.startSeenByPlayer(player);
		check(!showsBar.test(boss, player), "no bar when a far boss comes into view");
		helper.runAfterDelay(25, () -> {
			check(!showsBar.test(boss, player), "no bar while the boss is far");
			player.setPos(boss.getX() + 2.0, boss.getY(), boss.getZ());
		});
		helper.runAfterDelay(50, () -> {
			check(showsBar.test(boss, player), "the bar should appear next to the boss");
			player.setPos(boss.getX() + 2.0, boss.getY() + tooHigh, boss.getZ());
		});
		helper.runAfterDelay(75, () -> {
			check(!showsBar.test(boss, player), "no bar for a player far above the boss");
			player.setPos(boss.getX() + 2.0, boss.getY(), boss.getZ());
		});
		helper.runAfterDelay(100, () -> {
			check(showsBar.test(boss, player), "the bar should come back");
			player.setPos(boss.getX() + tooFar, boss.getY(), boss.getZ());
		});
		helper.runAfterDelay(110, () -> {
			boss.setLastHurtByMob(player);
			boss.startSeenByPlayer(player);
		});
		helper.runAfterDelay(125, () -> {
			check(showsBar.test(boss, player), "whoever hurts the boss from afar keeps the bar");
			player.setHealth(0.0F);
		});
		helper.runAfterDelay(140, () -> {
			check(!showsBar.test(boss, player), "a dead player keeps no bar");
			player.setHealth(player.getMaxHealth());
			player.setPos(boss.getX() + 2.0, boss.getY(), boss.getZ());
			boss.startSeenByPlayer(player);
			check(showsBar.test(boss, player), "the bar should come back after a respawn");
			boss.stopSeenByPlayer(player);
			check(!showsBar.test(boss, player), "no bar once the boss is out of view");
			boss.discard();
			helper.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
			helper.succeed();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void custodianBarNeedsProximity(GameTestHelper helper) {
		showsTheBarOnlyNearby(helper, ModEntities.CRYPT_CUSTODIAN.get(), CryptCustodianEntity::showsBossBarTo, 25.0, 7.0);
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void matriarchBarNeedsProximity(GameTestHelper helper) {
		showsTheBarOnlyNearby(helper, ModEntities.MIRE_MATRIARCH.get(), MireMatriarchEntity::showsBossBarTo, 33.0, 13.0);
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void sovereignBarNeedsProximity(GameTestHelper helper) {
		showsTheBarOnlyNearby(helper, ModEntities.DUSK_SOVEREIGN.get(), DuskSovereignEntity::showsBossBarTo, 41.0, 21.0);
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void weaverBarNeedsProximity(GameTestHelper helper) {
		showsTheBarOnlyNearby(helper, ModEntities.MIST_WEAVER.get(), MistWeaverEntity::showsBossBarTo, 41.0, 21.0);
	}
}
