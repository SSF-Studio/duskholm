package dev.santiagosantofimio.duskholm.fabric;

import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import dev.santiagosantofimio.duskholm.client.TwilightEffects;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.client.ClientRegistrar;
import dev.santiagosantofimio.duskholm.client.ModRenderers;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class DuskholmFabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKWOOD_LEAVES.get(), RenderType.cutoutMipped());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.GLOW_BLOOM.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STAR_LANTERN.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STARROOT_CROP.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKGRAIN_CROP.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.GLOAM_GRASS.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.LANTERN_VINE.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CRYSTAL_CLUSTER.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PRISM_GRASS.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.GHOST_REED.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SPECTRAL_LILY.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.GHOST_MOSS.get(), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOLLOW_FUNGUS.get(), RenderType.cutout());
		DimensionRenderingRegistry.registerDimensionEffects(DuskholmMod.id("twilight"), new TwilightEffects());
		ModRenderers.register(new ClientRegistrar() {
			@Override
			public <T extends Entity> void renderer(Supplier<EntityType<T>> type, EntityRendererProvider<T> provider) {
				EntityRendererRegistry.register(type.get(), provider);
			}
		});
	}
}
