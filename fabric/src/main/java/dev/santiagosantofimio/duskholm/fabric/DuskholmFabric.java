package dev.santiagosantofimio.duskholm.fabric;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.command.DuskholmCommands;
import dev.santiagosantofimio.duskholm.world.SkyShow;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public final class DuskholmFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		Platforms.set(new FabricPlatform());
		DuskholmMod.init();
		ServerTickEvents.END_WORLD_TICK.register(SkyShow::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> DuskholmCommands.register(dispatcher));
	}
}
