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

public class PebbleModel_3<Type extends Pebble> extends EntityModel<Pebble>
		implements PebblePartPositionable, PebbleFusionGlowable {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(RPGworldMod.MOD_ID, "pebble_3"), "main");
	private static PebblePartPositions DEFAULT_POSITIONS;
	private final ModelPart body, gem1, gem2, gem3, gem4, left_leg, right_leg;
	private boolean merging, spawning;
	private float animationProgress;
	private PebbleMergeRenderContext context;

	public PebbleModel_3(ModelPart root) {
		this.body = root.getChild("body");
		this.gem1 = this.body.getChild("gem1");
		this.gem2 = this.body.getChild("gem2");
		this.gem3 = this.body.getChild("gem3");
		this.gem4 = this.body.getChild("gem4");
		this.left_leg = root.getChild("left_leg");
		this.right_leg = root.getChild("right_leg");
		if (DEFAULT_POSITIONS == null) {
			PebblePartPositions p = new PebblePartPositions();
			p.body = new Vec3(body.x, body.y, body.z);
			p.gems = List.of(
					new Vec3(body.x + gem1.x, body.y + gem1.y, body.z + gem1.z),
					new Vec3(body.x + gem2.x, body.y + gem2.y, body.z + gem2.z),
					new Vec3(body.x + gem3.x, body.y + gem3.y, body.z + gem3.z),
					new Vec3(body.x + gem4.x, body.y + gem4.y, body.z + gem4.z));
			p.legs = List.of(new Vec3(left_leg.x, left_leg.y, left_leg.z), new Vec3(right_leg.x, right_leg.y, right_leg.z));
			DEFAULT_POSITIONS = p;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition md = new MeshDefinition();
		PartDefinition root = md.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-6.0F, -1.5F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
						.texOffs(0, 33).addBox(-6.0F, -14.5F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
						.texOffs(0, 16).addBox(-5.0F, -8.5F, -3.0F, 12.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 13.5F, 0.0F));
		body.addOrReplaceChild("gem1", CubeListBuilder.create()
						.texOffs(40, 20).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(24, 58).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-4.5F, -4.0F, -2.5F));
		body.addOrReplaceChild("gem2", CubeListBuilder.create()
						.texOffs(40, 32).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(24, 58).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(5.5F, -14.0F, -3.5F));
		body.addOrReplaceChild("gem3", CubeListBuilder.create()
						.texOffs(40, 26).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(24, 58).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.5F, 2.0F, -3.5F));
		body.addOrReplaceChild("gem4", CubeListBuilder.create()
						.texOffs(40, 38).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(24, 58).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(6.5F, -5.0F, 4.5F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
						.texOffs(40, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-6.0F, 19.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
						.texOffs(40, 10).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(6.0F, 19.0F, 0.0F));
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

		float walkAmount = Math.min(0.5F, 3.0F * limbSwingAmount);
		float walkPhase = limbSwing * 0.8662F;
		float cosPhase = Mth.cos(walkPhase);
		float sinPhase = Mth.sin(walkPhase);
		float rockAmount = Math.min(0.35F, walkAmount);

		this.body.zRot = 0.1F * sinPhase * walkAmount;
		this.body.xRot += 1.0F * cosPhase * rockAmount;

		this.left_leg.xRot = 1.0F * cosPhase * walkAmount;
		this.right_leg.xRot = -1.0F * cosPhase * walkAmount;

		this.left_leg.zRot = 0.17453292F * Mth.cos(limbSwing * 1.5F * 0.5F) * limbSwingAmount;
		this.right_leg.zRot = 0.17453292F * Mth.cos(limbSwing * 1.5F * 0.5F + (float) Math.PI) * limbSwingAmount;

		float idleTime = ageInTicks * 0.1F;
		this.body.xRot += 0.025F * Mth.sin(idleTime);
		this.body.zRot += 0.025F * Mth.cos(idleTime);
	}

	@Override
	public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, r, g, b, a,
				body, new ModelPart[]{left_leg, right_leg}, new String[]{"gem1", "gem2", "gem3", "gem4"},
				merging, spawning, animationProgress, context, false);
	}

	@Override
	public void renderFusionGlow(PoseStack ps, VertexConsumer vc, int light, int overlay, float alpha) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, 1F, 1F, 1F, alpha,
				body, new ModelPart[]{left_leg, right_leg}, new String[]{"gem1", "gem2", "gem3", "gem4"},
				merging, spawning, animationProgress, context, true);
	}

	@Override
	public PebblePartPositions getDefaultPartPositions() {
		return DEFAULT_POSITIONS;
	}
}