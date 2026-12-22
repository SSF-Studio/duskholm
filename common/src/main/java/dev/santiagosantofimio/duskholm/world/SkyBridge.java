package dev.santiagosantofimio.duskholm.world;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;

public final class SkyBridge {

	private SkyBridge() {
	}

	public static void farParticles(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread, double speed) {
		for (ServerPlayer player : level.players()) {
			level.sendParticles(player, particle, true, at.x, at.y, at.z, count, spread, spread, spread, speed);
		}
	}

	public static boolean mobsMaySpawn(ServerLevel level) {
		return level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
	}

	public static void grant(ServerPlayer player, String name) {
		AdvancementHolder advancement = level(player).getServer().getAdvancements().get(DuskholmMod.id(name));
		if (advancement != null) {
			player.getAdvancements().award(advancement, "done");
		}
	}

	private static ServerLevel level(ServerPlayer player) {
		return player.serverLevel();
	}
}
