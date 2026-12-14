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

public class PebbleModel_2_1<Type extends Pebble> extends EntityModel<Pebble>
		implements PebblePartPositionable, PebbleFusionGlowable {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(RPGworldMod.MOD_ID, "pebble_2_1"), "main");
	private static PebblePartPositions DEFAULT_POSITIONS;
	private final ModelPart body, gem1, gem2, left_leg, right_leg;
	private boolean merging, spawning;
	private float animationProgress;
	private PebbleMergeRenderContext context;

	public PebbleModel_2_1(ModelPart root) {
		this.body = root.getChild("body");
		this.gem1 = this.body.getChild("gem1");
		this.gem2 = this.body.getChild("gem2");
		this.left_leg = root.getChild("left_leg");
		this.right_leg = root.getChild("right_leg");
		if (DEFAULT_POSITIONS == null) {
			PebblePartPositions p = new PebblePartPositions();
			p.body = new Vec3(body.x, body.y, body.z);
			p.gems = List.of(
					new Vec3(body.x + gem1.x, body.y + gem1.y, body.z + gem1.z),
					new Vec3(body.x + gem2.x, body.y + gem2.y, body.z + gem2.z));
			p.legs = List.of(new Vec3(left_leg.x, left_leg.y, left_leg.z), new Vec3(right_leg.x, right_leg.y, right_leg.z));
			DEFAULT_POSITIONS = p;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition md = new MeshDefinition();
		PartDefinition root = md.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3.5F, -11.5F, -2.5F, 7.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 19.5F, 0.0F));
		body.addOrReplaceChild("gem1", CubeListBuilder.create()
						.texOffs(24, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(24, 44).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.0F, -11.0F, 0.0F));
		body.addOrReplaceChild("gem2", CubeListBuilder.create()
						.texOffs(24, 6).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(24, 44).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.0F, -5.0F, -2.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
						.texOffs(12, 18).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-3.0F, 21.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
						.texOffs(0, 18).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.0F, 21.0F, 0.0F));
		return LayerDefinition.create(md, 64, 64);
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
				body, new ModelPart[]{left_leg, right_leg}, new String[]{"gem1", "gem2"},
				merging, spawning, animationProgress, context, false);
	}

	@Override
	public void renderFusionGlow(PoseStack ps, VertexConsumer vc, int light, int overlay, float alpha) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, 1F, 1F, 1F, alpha,
				body, new ModelPart[]{left_leg, right_leg}, new String[]{"gem1", "gem2"},
				merging, spawning, animationProgress, context, true);
	}

	@Override
	public PebblePartPositions getDefaultPartPositions() {
		return DEFAULT_POSITIONS;
	}
}