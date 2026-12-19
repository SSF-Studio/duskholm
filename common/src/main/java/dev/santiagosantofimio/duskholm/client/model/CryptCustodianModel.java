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

public final class CryptCustodianModel extends EntityModel<CreatureState> {

	private final ModelPart torso;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart head;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public CryptCustodianModel() {
		super(createLayer().bakeRoot());
		ModelPart root = root();
		this.torso = root.getChild("torso");
		this.leftArm = torso.getChild("leftArm");
		this.rightArm = torso.getChild("rightArm");
		this.head = torso.getChild("head");
		this.leftLeg = root.getChild("leftLeg");
		this.rightLeg = root.getChild("rightLeg");
	}

	private static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition torsoDefinition = root.addOrReplaceChild("torso", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-8.0F, -20.0F, -5.0F, 16.0F, 20.0F, 10.0F)
				.texOffs(40, 30).addBox(-6.0F, -18.0F, 5.0F, 12.0F, 16.0F, 2.0F),
				PartPose.offset(0.0F, 10.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("leftArm", CubeListBuilder.create()
				.texOffs(52, 0).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 14.0F, 8.0F)
				.texOffs(80, 50).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 4.0F, 10.0F)
				.texOffs(68, 30).addBox(-4.0F, 12.0F, -4.0F, 8.0F, 10.0F, 8.0F),
				PartPose.offset(12.0F, -18.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("rightArm", CubeListBuilder.create()
				.texOffs(84, 0).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 14.0F, 8.0F)
				.texOffs(0, 68).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 4.0F, 10.0F)
				.texOffs(0, 50).addBox(-4.0F, 12.0F, -4.0F, 8.0F, 10.0F, 8.0F),
				PartPose.offset(-12.0F, -18.0F, 0.0F));
		torsoDefinition.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 30).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F)
				.texOffs(40, 68).addBox(-5.0F, -12.0F, -5.0F, 10.0F, 2.0F, 10.0F)
				.texOffs(32, 82).addBox(-8.0F, -14.0F, -1.0F, 2.0F, 7.0F, 2.0F)
				.texOffs(40, 82).addBox(6.0F, -14.0F, -1.0F, 2.0F, 7.0F, 2.0F)
				.texOffs(48, 82).addBox(-1.0F, -16.0F, -2.0F, 2.0F, 5.0F, 4.0F),
				PartPose.offset(0.0F, -20.0F, 0.0F));
		root.addOrReplaceChild("leftLeg", CubeListBuilder.create()
				.texOffs(32, 50).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F)
				.texOffs(80, 68).addBox(-4.0F, 11.0F, -4.0F, 8.0F, 3.0F, 8.0F),
				PartPose.offset(4.0F, 10.0F, 0.0F));
		root.addOrReplaceChild("rightLeg", CubeListBuilder.create()
				.texOffs(56, 50).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F)
				.texOffs(0, 82).addBox(-4.0F, 11.0F, -4.0F, 8.0F, 3.0F, 8.0F),
				PartPose.offset(-4.0F, 10.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CreatureState state) {
		super.setupAnim(state);
		float limbSwing = state.walkAnimationPos;
		float limbAmount = state.walkAnimationSpeed;
		float age = state.ageInTicks;
		float attackTime = state.attackTime;
		float headYaw = state.yRot;
		float headPitch = state.xRot;
		float look = headYaw * Mth.DEG_TO_RAD;
		float tilt = headPitch * Mth.DEG_TO_RAD;
		torso.y = 10.0F + Mth.sin(age * 0.06F) * 0.5F;
		leftArm.xRot = state.slamming ? -2.7F : Mth.cos(limbSwing * 0.6F + 3.14F) * 0.8F * limbAmount - attackTime * 1.6F;
		leftArm.zRot = 0.08F + Mth.sin(age * 0.05F) * 0.04F;
		rightArm.xRot = state.slamming ? -2.7F : Mth.cos(limbSwing * 0.6F + 0.0F) * 0.8F * limbAmount - attackTime * 1.6F;
		rightArm.zRot = -0.08F + Mth.sin(age * 0.05F) * 0.04F;
		head.yRot = look * 0.6F;
		head.xRot = tilt * 0.6F;
		leftLeg.xRot = Mth.cos(limbSwing * 0.6F + 0.0F) * 1.0F * limbAmount;
		rightLeg.xRot = Mth.cos(limbSwing * 0.6F + 3.14F) * 1.0F * limbAmount;
	}
}
