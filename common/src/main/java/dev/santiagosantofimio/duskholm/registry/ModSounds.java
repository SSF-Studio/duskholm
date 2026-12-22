package dev.santiagosantofimio.duskholm.registry;

import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {

	public static Supplier<SoundEvent> PILLAR_CHARGE;
	public static Supplier<SoundEvent> ALTAR_TRAVEL;
	public static Supplier<SoundEvent> GEYSER_BURST;
	public static Supplier<SoundEvent> SILK_HOOK;
	public static Supplier<SoundEvent> WEAVER_PULSE;
	public static Supplier<SoundEvent> STAR_FALL;
	public static Supplier<SoundEvent> STAR_IMPACT;
	public static Supplier<SoundEvent> ECLIPSE_RISE;
	public static Supplier<SoundEvent> TELESCOPE;
	public static Voice GLOOMHORN;
	public static Voice GLIMMERHEN;
	public static Voice SHADE;
	public static Voice SOVEREIGN;
	public static Voice MIRE_LURKER;
	public static Voice MIRE_MATRIARCH;
	public static Voice CRYPT_CUSTODIAN;
	public static Voice MIST_WEAVER;
	public static Voice MIST_SPIDERLING;
	public static Voice DUSK_RAY;
	public static Voice PRISM_BEETLE;
	public static Voice MARSH_WISP;
	public static Voice LAMP_SNAIL;
	public static Voice DUSK_PEDDLER;

	private ModSounds() {
	}

	public record Voice(Supplier<SoundEvent> ambient, Supplier<SoundEvent> hurt, Supplier<SoundEvent> death) {
	}

	private static Supplier<SoundEvent> sound(String name) {
		return Platforms.get().registerSound(name);
	}

	private static Voice voice(String name) {
		return new Voice(sound(name + "_ambient"), sound(name + "_hurt"), sound(name + "_death"));
	}

	public static void register() {
		PILLAR_CHARGE = sound("pillar_charge");
		ALTAR_TRAVEL = sound("altar_travel");
		GEYSER_BURST = sound("geyser_burst");
		SILK_HOOK = sound("silk_hook");
		WEAVER_PULSE = sound("weaver_pulse");
		STAR_FALL = sound("star_fall");
		STAR_IMPACT = sound("star_impact");
		ECLIPSE_RISE = sound("eclipse_rise");
		TELESCOPE = sound("telescope");
		GLOOMHORN = voice("gloomhorn");
		GLIMMERHEN = voice("glimmerhen");
		SHADE = voice("shade");
		SOVEREIGN = voice("sovereign");
		MIRE_LURKER = voice("mire_lurker");
		MIRE_MATRIARCH = voice("mire_matriarch");
		CRYPT_CUSTODIAN = voice("crypt_custodian");
		MIST_WEAVER = voice("mist_weaver");
		MIST_SPIDERLING = voice("mist_spiderling");
		DUSK_RAY = voice("dusk_ray");
		PRISM_BEETLE = voice("prism_beetle");
		MARSH_WISP = voice("marsh_wisp");
		LAMP_SNAIL = voice("lamp_snail");
		DUSK_PEDDLER = voice("dusk_peddler");
	}
}
