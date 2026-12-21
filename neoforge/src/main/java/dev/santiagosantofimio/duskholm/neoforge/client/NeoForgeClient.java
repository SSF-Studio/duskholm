package dev.santiagosantofimio.duskholm.neoforge.client;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.client.ClientRegistrar;
import dev.santiagosantofimio.duskholm.client.ModRenderers;
import java.util.function.Supplier;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class NeoForgeClient {

	private NeoForgeClient() {
	}

	@SuppressWarnings("unchecked")
	public static void register(IEventBus modEventBus) {
		DependentDeferredRegister.EntityRenderers renderers = DependentDeferredRegister.createEntityRenderers(DuskholmMod.MOD_ID);
		ModRenderers.register(new ClientRegistrar() {
			@Override
			public <T extends Entity> void renderer(Supplier<EntityType<T>> type, EntityRendererProvider<T> provider) {
				renderers.registerRenderer((DeferredHolder<EntityType<?>, ? extends EntityType<? extends T>>) type, provider);
			}
		});
		renderers.register(modEventBus);
	}
}
