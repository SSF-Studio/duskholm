package dev.santiagosantofimio.duskholm.config;

import dev.santiagosantofimio.duskholm.world.SkyCalendar;
import dev.santiagosantofimio.duskholm.world.SkyEvent;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DuskholmConfig implements SkyCalendar.Rules {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Map<String, Number> DEFAULTS = new LinkedHashMap<>();
	private static DuskholmConfig current;

	static {
		DEFAULTS.put("portalTransitionTicks", 40);
		DEFAULTS.put("portalLookupRadius", 16);
		DEFAULTS.put("portalSearchRadius", 32);
		DEFAULTS.put("shadeDamage", 4.0);
		DEFAULTS.put("gloomhornDamage", 4.0);
		DEFAULTS.put("bossHealth", 300.0);
		DEFAULTS.put("bossDamage", 10.0);
		DEFAULTS.put("bossShadeCap", 4);
		DEFAULTS.put("bossSummonIntervalTicks", 200);
		DEFAULTS.put("mireLurkerDamage", 4.0);
		DEFAULTS.put("matriarchHealth", 120.0);
		DEFAULTS.put("matriarchDamage", 7.0);
		DEFAULTS.put("relicCooldownSeconds", 45);
		DEFAULTS.put("watcherFeatherSeconds", 12);
		DEFAULTS.put("graveBellSeconds", 10);
		DEFAULTS.put("graveBellRange", 24.0);
		DEFAULTS.put("veilLanternSeconds", 30);
		DEFAULTS.put("custodianHealth", 160.0);
		DEFAULTS.put("custodianDamage", 8.0);
		DEFAULTS.put("cryptPlateDamage", 4.0);
		DEFAULTS.put("weaverHealth", 240.0);
		DEFAULTS.put("weaverDamage", 9.0);
		DEFAULTS.put("silkHookRange", 24.0);
		DEFAULTS.put("silkHookCooldownTicks", 40);
		DEFAULTS.put("cocoonHatchChance", 0.2);
		DEFAULTS.put("skyEventMinMinutes", 15.0);
		DEFAULTS.put("skyEventMaxMinutes", 30.0);
		DEFAULTS.put("starfallWeight", 3);
		DEFAULTS.put("eclipseWeight", 1);
		DEFAULTS.put("starfallSeconds", 75);
		DEFAULTS.put("starfallIntervalTicks", 60);
		DEFAULTS.put("eclipseSeconds", 180);
		DEFAULTS.put("eclipseSpawnIntervalTicks", 100);
		DEFAULTS.put("eclipseCreatureCap", 8);
		DEFAULTS.put("starMapCost", 3);
		DEFAULTS.put("starMapRadius", 32);
		DEFAULTS.put("peddlerMaxUses", 8);
		DEFAULTS.put("peddlerHealth", 24.0);
		DEFAULTS.put("skewerNightVisionSeconds", 30);
	}

	private final Map<String, Number> values;

	private DuskholmConfig(Map<String, Number> values) {
		this.values = values;
	}

	public static DuskholmConfig get() {
		if (current == null) {
			reload();
		}
		return current;
	}

	public static void reload() {
		Map<String, Number> merged = new LinkedHashMap<>(DEFAULTS);
		Path file = Platforms.get().configDirectory().resolve("duskholm.json");
		JsonObject root = new JsonObject();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file)) {
				JsonElement parsed = JsonParser.parseReader(reader);
				if (parsed.isJsonObject()) {
					root = parsed.getAsJsonObject();
				}
			} catch (IOException | RuntimeException ignored) {
				root = new JsonObject();
			}
		}
		boolean changed = false;
		for (Map.Entry<String, Number> entry : DEFAULTS.entrySet()) {
			JsonElement element = root.get(entry.getKey());
			if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
				merged.put(entry.getKey(), element.getAsNumber());
			} else {
				root.addProperty(entry.getKey(), entry.getValue());
				changed = true;
			}
		}
		if (changed || !Files.exists(file)) {
			try {
				Files.createDirectories(file.getParent());
				try (Writer writer = Files.newBufferedWriter(file)) {
					GSON.toJson(root, writer);
				}
			} catch (IOException ignored) {
				changed = false;
			}
		}
		current = new DuskholmConfig(merged);
	}

	public int portalTransitionTicks() {
		return Math.max(1, values.get("portalTransitionTicks").intValue());
	}

	public int portalLookupRadius() {
		return Math.max(1, values.get("portalLookupRadius").intValue());
	}

	public int portalSearchRadius() {
		return Math.max(4, values.get("portalSearchRadius").intValue());
	}

	public double shadeDamage() {
		return values.get("shadeDamage").doubleValue();
	}

	public double gloomhornDamage() {
		return values.get("gloomhornDamage").doubleValue();
	}

	public double bossHealth() {
		return Math.max(1.0, values.get("bossHealth").doubleValue());
	}

	public double bossDamage() {
		return values.get("bossDamage").doubleValue();
	}

	public int bossShadeCap() {
		return values.get("bossShadeCap").intValue();
	}

	public double mireLurkerDamage() {
		return values.get("mireLurkerDamage").doubleValue();
	}

	public double matriarchHealth() {
		return Math.max(1.0, values.get("matriarchHealth").doubleValue());
	}

	public double matriarchDamage() {
		return values.get("matriarchDamage").doubleValue();
	}

	public int relicCooldownTicks() {
		return Math.max(0, values.get("relicCooldownSeconds").intValue()) * 20;
	}

	public int watcherFeatherTicks() {
		return Math.max(1, values.get("watcherFeatherSeconds").intValue()) * 20;
	}

	public int graveBellTicks() {
		return Math.max(1, values.get("graveBellSeconds").intValue()) * 20;
	}

	public int veilLanternTicks() {
		return Math.max(1, values.get("veilLanternSeconds").intValue()) * 20;
	}

	public double custodianHealth() {
		return Math.max(1.0, values.get("custodianHealth").doubleValue());
	}

	public double custodianDamage() {
		return values.get("custodianDamage").doubleValue();
	}

	public double weaverHealth() {
		return Math.max(1.0, values.get("weaverHealth").doubleValue());
	}

	public double weaverDamage() {
		return values.get("weaverDamage").doubleValue();
	}

	public double silkHookRange() {
		return Math.min(48.0, Math.max(4.0, values.get("silkHookRange").doubleValue()));
	}

	public int silkHookCooldownTicks() {
		return Math.max(0, values.get("silkHookCooldownTicks").intValue());
	}

	public double cocoonHatchChance() {
		return Math.min(1.0, Math.max(0.0, values.get("cocoonHatchChance").doubleValue()));
	}

	@Override
	public int minWait() {
		return Math.max(20, (int) (values.get("skyEventMinMinutes").doubleValue() * 1200.0));
	}

	@Override
	public int maxWait() {
		return Math.max(minWait(), (int) (values.get("skyEventMaxMinutes").doubleValue() * 1200.0));
	}

	@Override
	public int weight(SkyEvent event) {
		if (event == SkyEvent.NONE) {
			return 0;
		}
		return Math.min(1000, Math.max(0, values.get(event == SkyEvent.STARFALL ? "starfallWeight" : "eclipseWeight").intValue()));
	}

	@Override
	public int duration(SkyEvent event) {
		return Math.max(5, values.get(event == SkyEvent.ECLIPSE ? "eclipseSeconds" : "starfallSeconds").intValue()) * 20;
	}

	public int starfallIntervalTicks() {
		return Math.max(5, values.get("starfallIntervalTicks").intValue());
	}

	public int eclipseSpawnIntervalTicks() {
		return Math.max(20, values.get("eclipseSpawnIntervalTicks").intValue());
	}

	public int eclipseCreatureCap() {
		return Math.min(64, Math.max(0, values.get("eclipseCreatureCap").intValue()));
	}

	public int starMapCost() {
		return Math.min(64, Math.max(1, values.get("starMapCost").intValue()));
	}

	public int starMapRadius() {
		return Math.min(100, Math.max(4, values.get("starMapRadius").intValue()));
	}

	public double cryptPlateDamage() {
		return Math.max(0.0, values.get("cryptPlateDamage").doubleValue());
	}

	public int peddlerMaxUses() {
		return Math.max(1, values.get("peddlerMaxUses").intValue());
	}

	public double peddlerHealth() {
		return Math.max(1.0, values.get("peddlerHealth").doubleValue());
	}

	public int skewerNightVisionTicks() {
		return Math.max(0, values.get("skewerNightVisionSeconds").intValue()) * 20;
	}

	public double graveBellRange() {
		return Math.min(64.0, Math.max(1.0, values.get("graveBellRange").doubleValue()));
	}

	public int bossSummonIntervalTicks() {
		return Math.max(20, values.get("bossSummonIntervalTicks").intValue());
	}
}
