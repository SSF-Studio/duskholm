package dev.santiagosantofimio.duskholm.fabric;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import dev.santiagosantofimio.duskholm.registry.ModBlocks;
import dev.santiagosantofimio.duskholm.client.ClientRegistrar;
import dev.santiagosantofimio.duskholm.client.ModRenderers;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class DuskholmFabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.putBlock(ModBlocks.GLOW_BLOOM.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.STAR_LANTERN.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.STARROOT_CROP.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.DUSKGRAIN_CROP.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.DUSKWOOD_LEAVES.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.GLOAM_GRASS.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.LANTERN_VINE.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.CRYSTAL_CLUSTER.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.PRISM_GRASS.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.GHOST_REED.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.SPECTRAL_LILY.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.GHOST_MOSS.get(), ChunkSectionLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.HOLLOW_FUNGUS.get(), ChunkSectionLayer.CUTOUT);
		ModRenderers.register(new ClientRegistrar() {
			@Override
			public <T extends Entity> void renderer(Supplier<EntityType<T>> type, EntityRendererProvider<T> provider) {
				EntityRendererRegistry.register(type.get(), provider);
			}
		});
	}
}
