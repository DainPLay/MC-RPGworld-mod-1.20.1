package net.dainplay.rpgworldmod.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.entity.custom.Pebble;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class PebbleFusionLayer extends RenderLayer<Pebble, EntityModel<Pebble>> {

	private static final RenderType FUSION = RenderType.eyes(
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_fusion.png"));


	private static final float RAMP_TICKS = 3.0F;

	public PebbleFusionLayer(RenderLayerParent<Pebble, EntityModel<Pebble>> parent) {
		super(parent);
	}

	@Override
	public void render(PoseStack ps, MultiBufferSource buffer, int packedLight, Pebble entity,
					   float limbSwing, float limbSwingAmount, float partialTicks,
					   float ageInTicks, float netHeadYaw, float headPitch) {
		boolean merging = entity.isMerging();
		boolean spawning = entity.isSpawning();
		boolean splitGlowing = entity.isSplitGlowing();

		if (!merging && !spawning && !splitGlowing) return;

		float alpha;
		if (merging) {


			float progress = entity.getMergeProgress();
			float ramp = RAMP_TICKS / (float) Pebble.ANIMATION_DURATION;
			alpha = Mth.clamp(progress / ramp, 0.0F, 1.0F);
		} else if (spawning) {


			float progress = entity.getSpawnProgress();
			float fadeStart = 1.0F - RAMP_TICKS / (float) Pebble.ANIMATION_DURATION;
			if (progress <= fadeStart) {
				alpha = 1.0F;
			} else {
				alpha = 1.0F - (progress - fadeStart) / (1.0F - fadeStart);
			}
			alpha = Mth.clamp(alpha, 0.0F, 1.0F);
		} else {

			alpha = entity.getSplitGlowAlpha();
		}

		if (alpha <= 0.01F) return;

		VertexConsumer vc = buffer.getBuffer(FUSION);
		EntityModel<Pebble> model = getParentModel();
		if (model instanceof PebbleFusionGlowable glow) {
			glow.renderFusionGlow(ps, vc, packedLight, OverlayTexture.NO_OVERLAY, alpha);
		}
	}
}