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

public class PebbleModel_4<Type extends Pebble> extends EntityModel<Pebble>
		implements PebblePartPositionable, PebbleFusionGlowable {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(RPGworldMod.MOD_ID, "pebble_4"), "main");
	private static PebblePartPositions DEFAULT_POSITIONS;
	private final ModelPart body;
	private final ModelPart gem1, gem2, gem3, gem4, gem5, gem6, gem7, gem8;
	private final ModelPart leg1, leg2, leg3, leg4;
	private boolean merging, spawning;
	private float animationProgress;
	private PebbleMergeRenderContext context;

	public PebbleModel_4(ModelPart root) {
		this.body = root.getChild("body");
		this.gem1 = this.body.getChild("gem1");
		this.gem2 = this.body.getChild("gem2");
		this.gem3 = this.body.getChild("gem3");
		this.gem4 = this.body.getChild("gem4");
		this.gem5 = this.body.getChild("gem5");
		this.gem6 = this.body.getChild("gem6");
		this.gem7 = this.body.getChild("gem7");
		this.gem8 = this.body.getChild("gem8");
		this.leg1 = root.getChild("leg1");
		this.leg2 = root.getChild("leg2");
		this.leg3 = root.getChild("leg3");
		this.leg4 = root.getChild("leg4");

		if (DEFAULT_POSITIONS == null) {
			PebblePartPositions p = new PebblePartPositions();
			p.body = new Vec3(body.x, body.y, body.z);
			p.gems = List.of(
					new Vec3(body.x + gem1.x, body.y + gem1.y, body.z + gem1.z),
					new Vec3(body.x + gem2.x, body.y + gem2.y, body.z + gem2.z),
					new Vec3(body.x + gem3.x, body.y + gem3.y, body.z + gem3.z),
					new Vec3(body.x + gem4.x, body.y + gem4.y, body.z + gem4.z),
					new Vec3(body.x + gem5.x, body.y + gem5.y, body.z + gem5.z),
					new Vec3(body.x + gem6.x, body.y + gem6.y, body.z + gem6.z),
					new Vec3(body.x + gem7.x, body.y + gem7.y, body.z + gem7.z),
					new Vec3(body.x + gem8.x, body.y + gem8.y, body.z + gem8.z));
			p.legs = List.of(
					new Vec3(leg1.x, leg1.y, leg1.z),
					new Vec3(leg2.x, leg2.y, leg2.z),
					new Vec3(leg3.x, leg3.y, leg3.z),
					new Vec3(leg4.x, leg4.y, leg4.z));
			DEFAULT_POSITIONS = p;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition md = new MeshDefinition();
		PartDefinition root = md.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
						.texOffs(0, 25).addBox(-8.0F, -2.0F, -8.0F, 16.0F, 8.0F, 16.0F, new CubeDeformation(0.0F))
						.texOffs(0, 49).addBox(-8.0F, -15.0F, -8.0F, 15.0F, 8.0F, 15.0F, new CubeDeformation(0.0F))
						.texOffs(0, 0).addBox(-7.0F, -9.0F, -7.0F, 16.0F, 9.0F, 16.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 14.0F, 0.0F));
		body.addOrReplaceChild("gem1", CubeListBuilder.create()
						.texOffs(64, 20).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-6.5F, -4.5F, -6.5F));
		body.addOrReplaceChild("gem2", CubeListBuilder.create()
						.texOffs(60, 69).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(8.5F, -4.5F, 0.5F));
		body.addOrReplaceChild("gem3", CubeListBuilder.create()
						.texOffs(64, 26).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.5F, -11.5F, -7.5F));
		body.addOrReplaceChild("gem4", CubeListBuilder.create()
						.texOffs(64, 38).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(6.5F, -14.5F, 6.5F));
		body.addOrReplaceChild("gem5", CubeListBuilder.create()
						.texOffs(0, 72).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(4.5F, -0.5F, 8.5F));
		body.addOrReplaceChild("gem6", CubeListBuilder.create()
						.texOffs(12, 72).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.51F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-3.5F, -8.5F, 8.5F));
		body.addOrReplaceChild("gem7", CubeListBuilder.create()
						.texOffs(24, 72).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.49F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-7.5F, 3.5F, 3.5F));
		body.addOrReplaceChild("gem8", CubeListBuilder.create()
						.texOffs(64, 32).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.15F))
						.texOffs(53, 112).addBox(1.5F, 1.5F, 1.5F, -3.0F, -3.0F, -3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-0.5F, 2.5F, -7.5F));

		root.addOrReplaceChild("leg1", CubeListBuilder.create()
						.texOffs(60, 59).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-7.0F, 19.0F, -7.0F));
		root.addOrReplaceChild("leg2", CubeListBuilder.create()
						.texOffs(60, 49).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(7.0F, 19.0F, -7.0F));
		root.addOrReplaceChild("leg3", CubeListBuilder.create()
						.texOffs(64, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(7.0F, 19.0F, 7.0F));
		root.addOrReplaceChild("leg4", CubeListBuilder.create()
						.texOffs(64, 10).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-7.0F, 19.0F, 7.0F));
		return LayerDefinition.create(md, 128, 128);
	}

	@Override
	public void setupAnim(Pebble pebble, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.merging = pebble.isMerging();
		this.spawning = pebble.isSpawning();
		this.animationProgress = merging ? pebble.getMergeProgress() : (spawning ? pebble.getSpawnProgress() : 0F);
		this.context = PebbleMergeContexts.get(pebble.getId());

		body.resetPose();
		leg1.resetPose();
		leg2.resetPose();
		leg3.resetPose();
		leg4.resetPose();
		if (merging || spawning) return;

		limbSwingAmount = Math.min(0.25F, limbSwingAmount);
		boolean fullLookLock = pebble.getSize() == 4;
		if (fullLookLock) this.body.yRot = 0F;
		else this.body.yRot = netHeadYaw * ((float) Math.PI / 180F) * 0.5F;

		float legPhase = limbSwing * 0.6662F;
		float swingA = Mth.cos(legPhase) * 1.4F * limbSwingAmount;
		float swingB = Mth.cos(legPhase + (float) Math.PI) * 1.4F * limbSwingAmount;
		this.leg1.xRot = swingA;
		this.leg3.xRot = swingA;
		this.leg2.xRot = swingB;
		this.leg4.xRot = swingB;

		float zA = 0.17453292F * Mth.cos(limbSwing * 1.5F * 0.5F) * limbSwingAmount;
		float zB = 0.17453292F * Mth.cos(limbSwing * 1.5F * 0.5F + (float) Math.PI) * limbSwingAmount;
		this.leg1.zRot = zA;
		this.leg3.zRot = zA;
		this.leg2.zRot = zB;
		this.leg4.zRot = zB;

		if (fullLookLock) {
			float moveYaw = pebble.getYRot() * ((float) Math.PI / 180F);
			this.leg1.yRot = moveYaw;
			this.leg2.yRot = moveYaw;
			this.leg3.yRot = moveYaw;
			this.leg4.yRot = moveYaw;
		}

		float sway = 0.1F * Mth.sin(limbSwing * 0.75F) * 2.0F * limbSwingAmount * 0.7F;
		this.body.zRot = sway;
		this.body.xRot = sway;
		this.body.y = 14.0F - 1.0F * Mth.cos(limbSwing * 0.75F) * 2.0F * limbSwingAmount;

		float idleSway = 0.025F * Mth.sin(ageInTicks * 0.1F);
		this.body.zRot += idleSway;
		this.body.xRot += idleSway;
	}

	@Override
	public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, r, g, b, a,
				body, new ModelPart[]{leg1, leg2, leg3, leg4},
				new String[]{"gem1", "gem2", "gem3", "gem4", "gem5", "gem6", "gem7", "gem8"},
				merging, spawning, animationProgress, context, false);
	}

	@Override
	public void renderFusionGlow(PoseStack ps, VertexConsumer vc, int light, int overlay, float alpha) {
		PebbleRenderHelper.renderAnimated(ps, vc, light, overlay, 1F, 1F, 1F, alpha,
				body, new ModelPart[]{leg1, leg2, leg3, leg4},
				new String[]{"gem1", "gem2", "gem3", "gem4", "gem5", "gem6", "gem7", "gem8"},
				merging, spawning, animationProgress, context, true);
	}

	@Override
	public PebblePartPositions getDefaultPartPositions() {
		return DEFAULT_POSITIONS;
	}
}