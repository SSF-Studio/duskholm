package dev.santiagosantofimio.duskholm.forge;

import dev.santiagosantofimio.duskholm.client.ClientRegistrar;
import dev.santiagosantofimio.duskholm.client.ModRenderers;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import java.util.function.Supplier;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

final class ForgeClient {

	private ForgeClient() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener(ForgeClient::onClientSetup);
		modBus.addListener(ForgeClient::onRegisterRenderers);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.DUSKWOOD_LEAVES.get(), RenderType.cutoutMipped());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.GLOW_BLOOM.get(), RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.STAR_LANTERN.get(), RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.STARROOT_CROP.get(), RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.DUSKGRAIN_CROP.get(), RenderType.cutout());
		});
	}

	private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		ModRenderers.register(new ClientRegistrar() {
			@Override
			public <T extends Entity> void renderer(Supplier<EntityType<T>> type, EntityRendererProvider<T> provider) {
				event.registerEntityRenderer(type.get(), provider);
			}
		});
	}
}
