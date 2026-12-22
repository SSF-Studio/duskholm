package dev.santiagosantofimio.duskholm.fabric;

import dev.santiagosantofimio.duskholm.world.SkyShow;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.DamageTypeTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import dev.santiagosantofimio.duskholm.item.SovereignArmorItem;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import dev.santiagosantofimio.duskholm.command.DuskholmCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public final class DuskholmFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		Platforms.set(new FabricPlatform());
		DuskholmMod.init();
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof Player player
				&& source.is(DamageTypeTags.IS_FALL) && SovereignArmorItem.wearsFullSet(player)));
		ServerTickEvents.END_WORLD_TICK.register(SkyShow::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> DuskholmCommands.register(dispatcher));
	}
}
