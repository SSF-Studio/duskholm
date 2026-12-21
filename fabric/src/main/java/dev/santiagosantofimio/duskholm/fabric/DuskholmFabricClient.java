package dev.santiagosantofimio.duskholm.fabric;

import dev.santiagosantofimio.duskholm.client.ClientRegistrar;
import dev.santiagosantofimio.duskholm.client.ModRenderers;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class DuskholmFabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ModRenderers.register(new ClientRegistrar() {
			@Override
			public <T extends Entity> void renderer(Supplier<EntityType<T>> type, EntityRendererProvider<T> provider) {
				ResourceKey<EntityRendererProvider<?>> key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER,
						BuiltInRegistries.ENTITY_TYPE.getKey(type.get()));
				Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
			}
		});
	}
}
