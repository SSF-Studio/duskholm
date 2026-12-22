package dev.santiagosantofimio.duskholm.world;

import net.minecraft.network.chat.TranslatableComponent;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.monster.Monster;

public final class SkyShow {

	private static final Map<ServerLevel, SkyShow> SHOWS = new WeakHashMap<>();
	private static final int SAVE_INTERVAL = 100;
	private static final int FADE_TICKS = 100;
	private static final int FADE_STEP = 5;
	private static final int REFRESH_INTERVAL = 20;

	private final ServerBossEvent eclipseBar = new ServerBossEvent(new TranslatableComponent("event.duskholm.eclipse"),
			BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
	private final List<FallingStar> stars = new ArrayList<>();
	private final Set<UUID> witnesses = new HashSet<>();
	private final Set<Monster> touched = new HashSet<>();
	private SkyEvent current = SkyEvent.NONE;
	private int age;
	private int length;
	private float lastRain;
	private float lastThunder;

	private SkyShow() {
		eclipseBar.setDarkenScreen(true);
	}

	public static SkyShow of(ServerLevel level) {
		return SHOWS.computeIfAbsent(level, key -> new SkyShow());
	}

	public static void tick(ServerLevel level) {
		if (level.dimension().equals(DuskholmDimensions.DUSKHOLM)) {
			DuskholmSavedData data = DuskholmSavedData.get(level.getServer());
			of(level).advance(level, data.sky(), data);
		}
	}

	public static void force(ServerLevel level, SkyEvent event) {
		DuskholmSavedData data = DuskholmSavedData.get(level.getServer());
		if (event == SkyEvent.NONE) {
			data.sky().plan(DuskholmConfig.get(), level.getRandom()::nextInt);
		} else {
			data.sky().begin(event, DuskholmConfig.get());
		}
		data.setDirty();
	}

	public int starsInFlight() {
		return stars.size();
	}

	public void advance(ServerLevel level, SkyCalendar calendar, DuskholmSavedData data) {
		List<ServerPlayer> players = new ArrayList<>(level.players());
		if (players.isEmpty()) {
			eclipseBar.removeAllPlayers();
			stars.clear();
			witnesses.clear();
			touched.clear();
			return;
		}
		boolean changed = calendar.tick(DuskholmConfig.get(), level.getRandom()::nextInt);
		if (changed || level.getGameTime() % SAVE_INTERVAL == 0) {
			data.setDirty();
		}
		SkyEvent showing = calendar.isActive() ? calendar.event() : SkyEvent.NONE;
		if (showing != current) {
			finish(level, players);
			begin(level, players, showing, calendar.ticksLeft());
		}
		if (current == SkyEvent.STARFALL) {
			Starfall.tick(level, players, stars, age);
		} else if (current == SkyEvent.ECLIPSE) {
			darken(level, players, calendar.ticksLeft());
			EclipseBrood.tick(level, players, touched, age);
		}
		age++;
		flyStars(level);
	}

	private void begin(ServerLevel level, List<ServerPlayer> players, SkyEvent event, int ticks) {
		current = event;
		age = 0;
		length = Math.max(1, ticks);
		witnesses.clear();
		if (event == SkyEvent.NONE) {
			return;
		}
		for (ServerPlayer player : players) {
			witnesses.add(player.getUUID());
			player.displayClientMessage(new TranslatableComponent("message.duskholm." + event.key() + "_begins"), true);
			level.playSound(null, player.blockPosition(), event == SkyEvent.ECLIPSE ? ModSounds.ECLIPSE_RISE.get() : ModSounds.STAR_FALL.get(),
					SoundSource.AMBIENT, 1.0F, 1.0F);
		}
	}

	private void finish(ServerLevel level, List<ServerPlayer> players) {
		if (current != SkyEvent.ECLIPSE) {
			return;
		}
		touched.clear();
		eclipseBar.removeAllPlayers();
		for (ServerPlayer player : players) {
			sendSky(player, level.getRainLevel(1.0F), level.getThunderLevel(1.0F));
			if (age + 2 >= length && witnesses.contains(player.getUUID())) {
				SkyBridge.grant(player, "eclipse");
			}
		}
	}

	private void darken(ServerLevel level, List<ServerPlayer> players, int ticksLeft) {
		Set<UUID> present = new HashSet<>();
		for (ServerPlayer player : players) {
			if (player.isAlive()) {
				present.add(player.getUUID());
			}
			eclipseBar.addPlayer(player);
		}
		witnesses.retainAll(present);
		for (ServerPlayer watching : new ArrayList<>(eclipseBar.getPlayers())) {
			if (!players.contains(watching)) {
				eclipseBar.removePlayer(watching);
			}
		}
		eclipseBar.setProgress(Math.min(1.0F, ticksLeft / (float) length));
		float rain = level.getRainLevel(1.0F);
		float thunder = level.getThunderLevel(1.0F);
		boolean fading = age <= FADE_TICKS || ticksLeft <= FADE_TICKS;
		if (age % (fading ? FADE_STEP : REFRESH_INTERVAL) == 0 || rain != lastRain || thunder != lastThunder) {
			float depth = Math.min(1.0F, Math.min(age, ticksLeft) / (float) FADE_TICKS);
			for (ServerPlayer player : players) {
				sendSky(player, Math.max(rain, depth), Math.max(thunder, depth));
			}
		}
		lastRain = rain;
		lastThunder = thunder;
	}

	private static void sendSky(ServerPlayer player, float rain, float thunder) {
		player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, rain));
		player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, thunder));
	}

	private void flyStars(ServerLevel level) {
		Iterator<FallingStar> flying = stars.iterator();
		while (flying.hasNext()) {
			if (flying.next().fly(level)) {
				flying.remove();
			}
		}
	}
}
