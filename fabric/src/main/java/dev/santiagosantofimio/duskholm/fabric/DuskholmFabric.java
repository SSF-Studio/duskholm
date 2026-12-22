package dev.santiagosantofimio.duskholm.fabric;

import dev.santiagosantofimio.duskholm.world.SkyShow;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.command.DuskholmCommands;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;

public final class DuskholmFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		Platforms.set(new FabricPlatform());
		DuskholmMod.init();
		ModEntities.registerSpawnPlacements();
		ServerTickEvents.END_WORLD_TICK.register(SkyShow::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> DuskholmCommands.register(dispatcher));
	}
}
