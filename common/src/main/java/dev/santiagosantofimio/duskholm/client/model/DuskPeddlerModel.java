package dev.santiagosantofimio.duskholm.client.model;

import dev.santiagosantofimio.duskholm.entity.DuskPeddlerEntity;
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

public final class DuskPeddlerModel extends EntityModel<DuskPeddlerEntity> {

	private final ModelPart root;
	private final ModelPart torso;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart head;
	private final ModelPart pack;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public DuskPeddlerModel() {
		Map<String, ModelPart> parts = new HashMap<>();
		this.root = createLayer().bake(this, parts);
		this.torso = parts.get("torso");
		this.leftArm = parts.get("leftArm");
		this.rightArm = parts.get("rightArm");
		this.head = parts.get("head");
		this.pack = parts.get("pack");
		this.leftLeg = parts.get("leftLeg");
		this.rightLeg = parts.get("rightLeg");
	}

	private static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition torsoDefinition = root.addOrReplaceChild("torso", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -12.0F, -3.0F, 8.0F, 12.0F, 6.0F)
				.texOffs(0, 32).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 2.0F, 8.0F)
				.texOffs(68, 18).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 5.0F, 8.0F),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("leftArm", CubeListBuilder.create()
				.texOffs(0, 18).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 10.0F, 4.0F)
				.texOffs(96, 32).addBox(-1.0F, 8.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offset(5.0F, -10.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("rightArm", CubeListBuilder.create()
				.texOffs(14, 18).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 10.0F, 4.0F)
				.texOffs(110, 32).addBox(-2.0F, 8.0F, -2.0F, 3.0F, 2.0F, 4.0F),
				PartPose.offset(-5.0F, -10.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(28, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
				.texOffs(28, 18).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 4.0F, 10.0F)
				.texOffs(36, 32).addBox(-5.0F, -5.0F, 3.0F, 10.0F, 7.0F, 2.0F)
				.texOffs(0, 42).addBox(-1.0F, -4.0F, -6.0F, 2.0F, 4.0F, 2.0F),
				PartPose.offset(0.0F, -12.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("pack", CubeListBuilder.create()
				.texOffs(92, 0).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 10.0F, 5.0F)
				.texOffs(8, 42).addBox(-4.0F, 10.0F, 1.0F, 8.0F, 2.0F, 3.0F)
				.texOffs(30, 42).addBox(-1.0F, 3.0F, 5.0F, 2.0F, 3.0F, 2.0F),
				PartPose.offset(0.0F, -11.0F, 3.0F));
		root.addOrReplaceChild("leftLeg", CubeListBuilder.create()
				.texOffs(60, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
				.texOffs(60, 32).addBox(-2.0F, 10.0F, -3.0F, 4.0F, 2.0F, 5.0F),
				PartPose.offset(2.0F, 12.0F, 0.0F));
		root.addOrReplaceChild("rightLeg", CubeListBuilder.create()
				.texOffs(76, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
				.texOffs(78, 32).addBox(-2.0F, 10.0F, -3.0F, 4.0F, 2.0F, 5.0F),
				PartPose.offset(-2.0F, 12.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red,
			float green, float blue, float alpha) {
		root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
	}

	@Override
	public void setupAnim(DuskPeddlerEntity entity, float limbSwing, float limbAmount, float age, float headYaw, float headPitch) {
		float look = headYaw * ((float) Math.PI / 180.0F);
		float tilt = headPitch * ((float) Math.PI / 180.0F);
		torso.y = 12.0F + Mth.sin(age * 0.08F) * 0.2F;
		leftArm.xRot = Mth.cos(limbSwing * 0.6F + 3.14F) * 0.7F * limbAmount;
		leftArm.zRot = 0.05F + Mth.sin(age * 0.06F + 1) * 0.03F;
		rightArm.xRot = Mth.cos(limbSwing * 0.6F + 0.0F) * 0.7F * limbAmount;
		rightArm.zRot = -0.05F + Mth.sin(age * 0.06F + -1) * 0.03F;
		head.yRot = look;
		head.xRot = tilt;
		pack.xRot = limbAmount * 0.1F;
		leftLeg.xRot = Mth.cos(limbSwing * 0.6F + 0.0F) * 1.0F * limbAmount;
		rightLeg.xRot = Mth.cos(limbSwing * 0.6F + 3.14F) * 1.0F * limbAmount;
	}
}
