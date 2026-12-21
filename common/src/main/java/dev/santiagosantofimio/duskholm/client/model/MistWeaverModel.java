package dev.santiagosantofimio.duskholm.client.model;

import dev.santiagosantofimio.duskholm.client.CreatureState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public final class MistWeaverModel extends EntityModel<CreatureState> {

	private static final int LEGS = 8;

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart abdomen;
	private final ModelPart[] legs = new ModelPart[LEGS];

	public MistWeaverModel() {
		super(createLayer().bakeRoot());
		ModelPart root = root();
		this.body = root.getChild("body");
		this.head = body.getChild("head");
		this.abdomen = body.getChild("abdomen");
		for (int i = 0; i < LEGS; i++) {
			legs[i] = body.getChild("leg" + i);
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
	public void setupAnim(CreatureState state) {
		super.setupAnim(state);
		float limbSwing = state.walkAnimationPos;
		float limbAmount = state.walkAnimationSpeed;
		float age = state.ageInTicks;
		float headYaw = state.yRot;
		float headPitch = state.xRot;
		head.yRot = headYaw * Mth.DEG_TO_RAD * 0.6F;
		head.xRot = headPitch * Mth.DEG_TO_RAD * 0.6F;
		body.y = 12.0F + Mth.sin(age * 0.08F) * 0.6F - (state.pulsing ? 3.0F : 0.0F);
		abdomen.xRot = state.pulsing ? -0.5F : Mth.sin(age * 0.05F) * 0.04F;
		for (int i = 0; i < LEGS; i++) {
			boolean left = i % 2 == 0;
			float side = left ? 1.0F : -1.0F;
			int row = i / 2;
			float spread = (row - 1.5F) * 0.45F;
			float phase = (row % 2 == 0 ^ left) ? 0.0F : 3.14F;
			float lift = Mth.abs(Mth.cos(limbSwing * 0.6662F + phase)) * limbAmount * 0.7F;
			float sweep = Mth.cos(limbSwing * 0.6662F * 2.0F + phase) * limbAmount * 0.4F;
			legs[i].zRot = side * (0.55F - lift + (state.pulsing ? 0.5F : 0.0F));
			legs[i].yRot = sweep * side - spread;
		}
	}
}
