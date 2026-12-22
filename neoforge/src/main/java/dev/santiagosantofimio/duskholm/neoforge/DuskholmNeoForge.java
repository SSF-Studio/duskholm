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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import dev.santiagosantofimio.duskholm.neoforge.client.NeoForgeClient;

@Mod(DuskholmMod.MOD_ID)
public final class DuskholmNeoForge {

	public DuskholmNeoForge(IEventBus modEventBus) {
		Platforms.set(new NeoForgePlatform(modEventBus));
		DuskholmMod.init();
		if (FMLEnvironment.getDist() == Dist.CLIENT) {
			NeoForgeClient.register(modEventBus);
		}
		NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
			if (event.getLevel() instanceof ServerLevel level) {
				SkyShow.tick(level);
			}
		});
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> DuskholmCommands.register(event.getDispatcher()));
	}
}
