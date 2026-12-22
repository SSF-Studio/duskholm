package dev.santiagosantofimio.duskholm.client;

import dev.santiagosantofimio.duskholm.client.model.MistWeaverModel;
import dev.santiagosantofimio.duskholm.client.model.DuskPeddlerModel;
import dev.santiagosantofimio.duskholm.client.model.CryptCustodianModel;
import dev.santiagosantofimio.duskholm.client.model.LampSnailModel;
import dev.santiagosantofimio.duskholm.client.model.MarshWispModel;
import dev.santiagosantofimio.duskholm.client.model.PrismBeetleModel;
import dev.santiagosantofimio.duskholm.client.model.DuskRayModel;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.client.model.DuskSovereignModel;
import dev.santiagosantofimio.duskholm.client.model.GlimmerhenModel;
import dev.santiagosantofimio.duskholm.client.model.GloomhornModel;
import dev.santiagosantofimio.duskholm.client.model.MireLurkerModel;
import dev.santiagosantofimio.duskholm.client.model.MireMatriarchModel;
import dev.santiagosantofimio.duskholm.client.model.ShadeModel;
import dev.santiagosantofimio.duskholm.entity.MireLurkerEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import java.util.function.Supplier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

public final class ModRenderers {

	private static final ResourceLocation GLOOMHORN_SADDLE = DuskholmMod.id("textures/entity/gloomhorn_saddle.png");
	private static final float BURIED_DEPTH = 0.72F;

	private ModRenderers() {
	}

	public static void register(ClientRegistrar registrar) {
		creature(registrar, ModEntities.PRISM_BEETLE, "prism_beetle", PrismBeetleModel::new, 0.6F, 1.0F);
		creature(registrar, ModEntities.MARSH_WISP, "marsh_wisp", MarshWispModel::new, 0.0F, 1.0F);
		creature(registrar, ModEntities.LAMP_SNAIL, "lamp_snail", LampSnailModel::new, 0.5F, 1.0F);
		creature(registrar, ModEntities.DUSK_RAY, "dusk_ray", DuskRayModel::new, 0.9F, 1.4F);
		creature(registrar, ModEntities.GLIMMERHEN, "glimmerhen", GlimmerhenModel::new, 0.3F, 1.0F);
		registrar.renderer(ModEntities.GLOOMHORN, dispatcher -> {
			CreatureRenderer<dev.santiagosantofimio.duskholm.entity.GloomhornEntity, GloomhornModel> renderer =
					new CreatureRenderer<>(dispatcher, new GloomhornModel(), "gloomhorn", 0.8F, 1.0F);
			renderer.addSaddle(new SaddleLayer<>(renderer, new GloomhornModel(), GLOOMHORN_SADDLE));
			return renderer;
		});
		creature(registrar, ModEntities.SHADE, "shade", ShadeModel::new, 0.4F, 1.0F);
		creature(registrar, ModEntities.DUSK_PEDDLER, "dusk_peddler", DuskPeddlerModel::new, 0.5F, 1.0F);
		creature(registrar, ModEntities.DUSK_SOVEREIGN, "dusk_sovereign", DuskSovereignModel::new, 1.2F, 1.6F);
		creature(registrar, ModEntities.MIST_WEAVER, "mist_weaver", MistWeaverModel::new, 1.4F, 1.0F);
		creature(registrar, ModEntities.MIST_SPIDERLING, "mist_spiderling", MistWeaverModel::new, 0.4F, 0.36F);
		creature(registrar, ModEntities.CRYPT_CUSTODIAN, "crypt_custodian", CryptCustodianModel::new, 1.0F, 1.0F);
		creature(registrar, ModEntities.MIRE_MATRIARCH, "mire_matriarch", MireMatriarchModel::new, 1.4F, 1.15F);
		registrar.renderer(ModEntities.MIRE_LURKER, dispatcher -> new CreatureRenderer<MireLurkerEntity, MireLurkerModel>(
				dispatcher, new MireLurkerModel(), "mire_lurker", 0.6F, 1.0F) {
			@Override
			protected void scale(MireLurkerEntity entity, PoseStack poseStack, float partialTick) {
				super.scale(entity, poseStack, partialTick);
				if (entity.isBuried()) {
					poseStack.translate(0.0F, BURIED_DEPTH, 0.0F);
				}
			}
		});
	}

	private static <T extends Mob, M extends EntityModel<T>> void creature(ClientRegistrar registrar, Supplier<EntityType<T>> type,
			String name, Supplier<M> model, float shadow, float size) {
		registrar.renderer(type, dispatcher -> new CreatureRenderer<T, M>(dispatcher, model.get(), name, shadow, size));
	}

	private static class CreatureRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {

		private final ResourceLocation texture;
		private final float size;

		CreatureRenderer(EntityRenderDispatcher dispatcher, M model, String name, float shadow, float size) {
			super(dispatcher, model, shadow);
			this.texture = DuskholmMod.id("textures/entity/" + name + ".png");
			this.size = size;
			addLayer(new GlowLayer<>(this, DuskholmMod.id("textures/entity/" + name + "_glow.png")));
		}

		void addSaddle(net.minecraft.client.renderer.entity.layers.RenderLayer<T, M> layer) {
			addLayer(layer);
		}

		@Override
		protected void scale(T entity, PoseStack poseStack, float partialTick) {
			poseStack.scale(size, size, size);
		}

		@Override
		public ResourceLocation getTextureLocation(T entity) {
			return texture;
		}
	}
}
