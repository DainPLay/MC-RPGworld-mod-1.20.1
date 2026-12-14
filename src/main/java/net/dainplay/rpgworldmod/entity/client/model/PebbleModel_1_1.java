package net.dainplay.rpgworldmod.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.entity.custom.Pebble;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PebbleModel_1_1<Type extends Pebble> extends EntityModel<Pebble>
		implements PebblePartPositionable, PebbleFusionGlowable {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(RPGworldMod.MOD_ID, "pebble_1_1"), "main");
	private static PebblePartPositions DEFAULT_POSITIONS;
	private final ModelPart body;
	private final ModelPart gem;
	private final ModelPart left_leg;
	private final ModelPart right_leg;
	private boolean merging, spawning;
	private float animationProgress;
	private PebbleMergeRenderContext context;

	public PebbleModel_1_1(ModelPart root) {
		this.body = root.getChild("body");
		this.gem = this.body.getChild("gem");
		this.left_leg = root.getChild("left_leg");
		this.right_leg = root.getChild("right_leg");

		if (DEFAULT_POSITIONS == null) {
			PebblePartPositions p = new PebblePartPositions();
			p.body = new Vec3(body.x, body.y, body.z);
			p.gems = List.of(new Vec3(body.x + gem.x, body.y + gem.y, body.z + gem.z));
			p.legs = List.of(
					new Vec3(left_leg.x, left_leg.y, left_leg.z),
					new Vec3(right_leg.x, right_leg.y, right_leg.z));
			DEFAULT_POSITIONS = p;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition md = new MeshDefinition();
		PartDefinition root = md.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3.5F, -1.5F, -3.0F, 7.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 18.5F, 0.0F));
		body.addOrReplaceChild("gem", CubeListBuilder.create()
						.texOffs(0, 11).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(18, 28).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.0F, -1.0F, 0.5F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
						.texOffs(12, 11).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-1.5F, 21.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
						.texOffs(20, 11).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(1.5F, 21.0F, 0.0F));
		return LayerDefinition.create(md, 32, 32);
	}

	@Override
	public void setupAnim(Pebble pebble, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.merging = pebble.isMerging();
		this.spawning = pebble.isSpawning();
		this.animationProgress = merging ? pebble.getMergeProgress() : (spawning ? pebble.getSpawnProgress() : 0F);
		this.context = PebbleMergeContexts.get(pebble.getId());

		body.resetPose();
		left_leg.resetPose();
		right_leg.resetPose();

		if (merging || spawning) return;

		limbSwingAmount = Math.min(0.25F, limbSwingAmount);
		this.body.xRot = headPitch * ((float) Math.PI / 180F);
		this.left_leg.xRot = Mth.sin(limbSwing * 1.5F * 0.5F) * 2.0F * limbSwingAmount;
		this.right_leg.xRot = Mth.sin(limbSwing * 1.5F * 0.5F + (float) Math.PI) * 2.0F * limbSwingAmount;
		this.left_leg.zRot = 0.17453292F * Mth.cos(limbSwing * 1.5F * 0.5F) * limbSwingAmount;
		this.right_leg.zRot = 0.17453292F * Mth.cos(limbSwing * 1.5F * 0.5F + (float) Math.PI) * limbSwingAmount;
	}

	@Override
	public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, r, g, b, a,
				body, new ModelPart[]{left_leg, right_leg}, new String[]{"gem"},
				merging, spawning, animationProgress, context, false);
	}

	@Override
	public void renderFusionGlow(PoseStack ps, VertexConsumer vc, int light, int overlay, float alpha) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, 1F, 1F, 1F, alpha,
				body, new ModelPart[]{left_leg, right_leg}, new String[]{"gem"},
				merging, spawning, animationProgress, context, true);
	}

	@Override
	public PebblePartPositions getDefaultPartPositions() {
		return DEFAULT_POSITIONS;
	}
}