package dev.santiagosantofimio.duskholm.neoforge;

import dev.santiagosantofimio.duskholm.world.SkyShow;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.command.DuskholmCommands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.Mod;

@Mod(DuskholmMod.MOD_ID)
public final class DuskholmNeoForge {

	public DuskholmNeoForge(IEventBus modEventBus) {
		Platforms.set(new NeoForgePlatform(modEventBus));
		DuskholmMod.init();
		NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
			if (event.getLevel() instanceof ServerLevel level) {
				SkyShow.tick(level);
			}
		});
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> DuskholmCommands.register(event.getDispatcher()));
	}
}
