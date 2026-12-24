package dev.santiagosantofimio.duskholm.entity;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

final class NearbyBossBar {

	private static final int INTERVAL_TICKS = 10;

	private final Mob boss;
	private final ServerBossEvent bar;
	private final BossBarRange range;
	private final Set<ServerPlayer> watchers = new HashSet<>();

	NearbyBossBar(Mob boss, ServerBossEvent bar, BossBarRange range) {
		this.boss = boss;
		this.bar = bar;
		this.range = range;
	}

	void watch(ServerPlayer player) {
		watchers.remove(player);
		watchers.add(player);
		refresh(player);
	}

	void unwatch(ServerPlayer player) {
		watchers.remove(player);
		bar.removePlayer(player);
	}

	void tick() {
		if (boss.tickCount % INTERVAL_TICKS == 0) {
			watchers.forEach(this::refresh);
		}
	}

	private void refresh(ServerPlayer player) {
		if (player.isAlive() && (isNear(player) || isFighting(player))) {
			bar.addPlayer(player);
		} else {
			bar.removePlayer(player);
		}
	}

	private boolean isNear(ServerPlayer player) {
		return range.covers(player.getX() - boss.getX(), player.getY() - boss.getY(), player.getZ() - boss.getZ());
	}

	private boolean isFighting(ServerPlayer player) {
		return boss.getTarget() == player || boss.getLastHurtByMob() == player;
	}
}
