package dev.santiagosantofimio.duskholm.client.model;

import net.minecraft.world.entity.Mob;
import dev.santiagosantofimio.duskholm.entity.MistWeaverEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import dev.santiagosantofimio.duskholm.client.model.Geometry.PartPose;
import dev.santiagosantofimio.duskholm.client.model.Geometry.CubeListBuilder;
import dev.santiagosantofimio.duskholm.client.model.Geometry.LayerDefinition;
import dev.santiagosantofimio.duskholm.client.model.Geometry.MeshDefinition;
import dev.santiagosantofimio.duskholm.client.model.Geometry.PartDefinition;
import net.minecraft.util.Mth;

public final class MistWeaverModel<T extends Mob> extends EntityModel<T> {

	private static final int LEGS = 8;

	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart abdomen;
	private final ModelPart[] legs = new ModelPart[LEGS];

	public MistWeaverModel() {
		Map<String, ModelPart> parts = new HashMap<>();
		this.root = createLayer().bake(this, parts);
		this.body = parts.get("body");
		this.head = parts.get("head");
		this.abdomen = parts.get("abdomen");
		for (int i = 0; i < LEGS; i++) {
			legs[i] = parts.get("leg" + i);
		}
	}

	private static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 10.0F, 12.0F),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 22).addBox(-5.0F, -4.0F, -9.0F, 10.0F, 8.0F, 9.0F)
				.texOffs(38, 22).addBox(-6.0F, 1.0F, -11.0F, 3.0F, 3.0F, 4.0F)
				.texOffs(52, 22).addBox(3.0F, 1.0F, -11.0F, 3.0F, 3.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, -6.0F));
		body.addOrReplaceChild("abdomen", CubeListBuilder.create()
				.texOffs(0, 40).addBox(-8.0F, -7.0F, 0.0F, 16.0F, 14.0F, 18.0F)
				.texOffs(68, 40).addBox(-2.0F, -9.0F, 4.0F, 4.0F, 2.0F, 10.0F),
				PartPose.offset(0.0F, -1.0F, 6.0F));
		for (int i = 0; i < LEGS; i++) {
			boolean left = i % 2 == 0;
			int row = i / 2;
			float x = left ? 5.0F : -5.0F;
			float z = -4.0F + row * 3.0F;
			CubeListBuilder cube = CubeListBuilder.create()
					.texOffs(60, 0).addBox(left ? 0.0F : -18.0F, -1.5F, -1.5F, 18.0F, 3.0F, 3.0F);
			body.addOrReplaceChild("leg" + i, cube, PartPose.offset(x, 0.0F, z));
		}
		return LayerDefinition.create(mesh, 128, 80);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red,
			float green, float blue, float alpha) {
		root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
		boolean pulsing = entity instanceof MistWeaverEntity && ((MistWeaverEntity) entity).isPulsing();
		head.yRot = headYaw * ((float) Math.PI / 180.0F) * 0.6F;
		head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.6F;
		body.y = 12.0F + Mth.sin(age * 0.08F) * 0.6F - (pulsing ? 3.0F : 0.0F);
		abdomen.xRot = pulsing ? -0.5F : Mth.sin(age * 0.05F) * 0.04F;
		for (int i = 0; i < LEGS; i++) {
			boolean left = i % 2 == 0;
			float side = left ? 1.0F : -1.0F;
			int row = i / 2;
			float spread = (row - 1.5F) * 0.45F;
			float phase = (row % 2 == 0 ^ left) ? 0.0F : 3.14F;
			float lift = Mth.abs(Mth.cos(limbSwing * 0.6662F + phase)) * limbAmount * 0.7F;
			float sweep = Mth.cos(limbSwing * 0.6662F * 2.0F + phase) * limbAmount * 0.4F;
			legs[i].zRot = side * (0.55F - lift + (pulsing ? 0.5F : 0.0F));
			legs[i].yRot = sweep * side - spread;
		}
	}
}
