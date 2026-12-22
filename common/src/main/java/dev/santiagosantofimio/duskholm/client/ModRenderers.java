package dev.santiagosantofimio.duskholm.client;

import dev.santiagosantofimio.duskholm.client.model.MistWeaverModel;
import dev.santiagosantofimio.duskholm.client.model.DuskPeddlerModel;
import dev.santiagosantofimio.duskholm.client.model.CryptCustodianModel;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.santiagosantofimio.duskholm.DuskholmMod;
import dev.santiagosantofimio.duskholm.client.model.PrismBeetleModel;
import dev.santiagosantofimio.duskholm.client.model.MarshWispModel;
import dev.santiagosantofimio.duskholm.client.model.LampSnailModel;
import dev.santiagosantofimio.duskholm.client.model.DuskRayModel;
import dev.santiagosantofimio.duskholm.client.model.GlimmerhenModel;
import dev.santiagosantofimio.duskholm.client.model.ShadeModel;
import dev.santiagosantofimio.duskholm.client.model.DuskSovereignModel;
import dev.santiagosantofimio.duskholm.client.model.MireMatriarchModel;
import dev.santiagosantofimio.duskholm.client.model.GloomhornModel;
import dev.santiagosantofimio.duskholm.client.model.MireLurkerModel;
import dev.santiagosantofimio.duskholm.entity.GloomhornEntity;
import dev.santiagosantofimio.duskholm.entity.MireLurkerEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import java.util.function.Supplier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

public final class ModRenderers {

	private static final Identifier GLOOMHORN_SADDLE = DuskholmMod.id("textures/entity/gloomhorn_saddle.png");
	private static final float BURIED_DEPTH = 0.72F;

	private ModRenderers() {
	}

	public static void register(ClientRegistrar registrar) {
		creature(registrar, ModEntities.PRISM_BEETLE, "prism_beetle", PrismBeetleModel::new, 0.6F, 1.0F);
		creature(registrar, ModEntities.MARSH_WISP, "marsh_wisp", MarshWispModel::new, 0.0F, 1.0F);
		creature(registrar, ModEntities.LAMP_SNAIL, "lamp_snail", LampSnailModel::new, 0.5F, 1.0F);
		creature(registrar, ModEntities.DUSK_RAY, "dusk_ray", DuskRayModel::new, 0.9F, 1.4F);
		creature(registrar, ModEntities.GLIMMERHEN, "glimmerhen", GlimmerhenModel::new, 0.3F, 1.0F);
		creature(registrar, ModEntities.SHADE, "shade", ShadeModel::new, 0.4F, 1.0F);
		creature(registrar, ModEntities.DUSK_PEDDLER, "dusk_peddler", DuskPeddlerModel::new, 0.5F, 1.0F);
		creature(registrar, ModEntities.DUSK_SOVEREIGN, "dusk_sovereign", DuskSovereignModel::new, 1.2F, 1.6F);
		creature(registrar, ModEntities.MIST_WEAVER, "mist_weaver", MistWeaverModel::new, 1.4F, 1.0F);
		creature(registrar, ModEntities.MIST_SPIDERLING, "mist_spiderling", MistWeaverModel::new, 0.4F, 0.36F);
		creature(registrar, ModEntities.CRYPT_CUSTODIAN, "crypt_custodian", CryptCustodianModel::new, 1.0F, 1.0F);
		creature(registrar, ModEntities.MIRE_MATRIARCH, "mire_matriarch", MireMatriarchModel::new, 1.4F, 1.15F);
		creature(registrar, ModEntities.GLOOMHORN, "gloomhorn", GloomhornModel::new, 0.8F, 1.0F);
		creature(registrar, ModEntities.MIRE_LURKER, "mire_lurker", MireLurkerModel::new, 0.5F, 1.0F);
	}

	private static <T extends Mob> void creature(ClientRegistrar registrar, Supplier<EntityType<T>> type, String name,
			Supplier<EntityModel<CreatureState>> model, float shadow, float size) {
		registrar.renderer(type, context -> new CreatureRenderer<T>(context, model.get(), name, shadow, size));
	}

	private static final class SaddleLayer extends RenderLayer<CreatureState, EntityModel<CreatureState>> {

		private final EntityModel<CreatureState> saddle = new GloomhornModel();

		private SaddleLayer(RenderLayerParent<CreatureState, EntityModel<CreatureState>> parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CreatureState state, float yRot, float xRot) {
			if (state.saddled && !state.isInvisible) {
				renderColoredCutoutModel(saddle, GLOOMHORN_SADDLE, poseStack, collector, light, state, -1, 1);
			}
		}
	}

	private static final class CreatureRenderer<T extends Mob> extends MobRenderer<T, CreatureState, EntityModel<CreatureState>> {

		private final Identifier texture;
		private final float size;

		private CreatureRenderer(EntityRendererProvider.Context context, EntityModel<CreatureState> model, String name, float shadow,
				float size) {
			super(context, model, shadow);
			this.texture = DuskholmMod.id("textures/entity/" + name + ".png");
			this.size = size;
			addLayer(new GlowLayer(this, DuskholmMod.id("textures/entity/" + name + "_glow.png")));
			if (name.equals("gloomhorn")) {
				addLayer(new SaddleLayer(this));
			}
		}

		@Override
		public CreatureState createRenderState() {
			return new CreatureState();
		}

		@Override
		public void extractRenderState(T entity, CreatureState state, float partialTick) {
			super.extractRenderState(entity, state, partialTick);
			state.attackTime = entity.getSwingAnimation(partialTick);
			state.saddled = entity instanceof GloomhornEntity gloomhorn && gloomhorn.isSaddled();
			state.buried = entity instanceof MireLurkerEntity lurker && lurker.isBuried();
			state.slamming = entity instanceof dev.santiagosantofimio.duskholm.entity.CryptCustodianEntity custodian && custodian.isSlamming();
			state.pulsing = entity instanceof dev.santiagosantofimio.duskholm.entity.MistWeaverEntity weaver && weaver.isPulsing();
		}

		@Override
		protected void scale(CreatureState state, PoseStack poseStack) {
			poseStack.scale(size, size, size);
			if (state.buried) {
				poseStack.translate(0.0F, BURIED_DEPTH, 0.0F);
			}
		}

		@Override
		public Identifier getTextureLocation(CreatureState state) {
			return texture;
		}
	}
}
