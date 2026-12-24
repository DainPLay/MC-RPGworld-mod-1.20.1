package net.dainplay.rpgworldmod.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.entity.projectile.SummonedStalactiteEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class SummonedStalactiteRenderer extends EntityRenderer<SummonedStalactiteEntity> {
	private static final float GLOW_DURATION_TICKS = 20.0F;

	private static final RenderType RENDER_TYPE =
			RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS);

	private final BlockRenderDispatcher dispatcher;

	public SummonedStalactiteRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
		this.shadowRadius = 0.5F;
		this.dispatcher = ctx.getBlockRenderDispatcher();
	}

	private static float computeGlowProgress(SummonedStalactiteEntity entity, float partialTicks) {
		float age = entity.tickCount + partialTicks;
		return Mth.clamp(1.0F - age / GLOW_DURATION_TICKS, 0.0F, 1.0F);
	}

	private static int computeLight(int packedLight, float progress) {
		if (progress <= 0.0F) return packedLight;
		if (progress >= 1.0F) return LightTexture.FULL_BRIGHT;
		int block = LightTexture.block(packedLight);
		int sky = LightTexture.sky(packedLight);
		int newBlock = Math.round(block + (15 - block) * progress);
		int newSky = Math.round(sky + (15 - sky) * progress);
		return LightTexture.pack(newBlock, newSky);
	}

	@Override
	public void render(SummonedStalactiteEntity entity, float yaw, float partialTicks,
					   PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		BlockState state = entity.getBlockState();
		if (state.getRenderShape() != RenderShape.MODEL) return;

		float progress = computeGlowProgress(entity, partialTicks);

		int packedOverlay = OverlayTexture.pack(OverlayTexture.u(progress), OverlayTexture.v(false));
		int light = computeLight(packedLight, progress);

		poseStack.pushPose();
		poseStack.translate(-0.5D, 0.0D, -0.5D);

		VertexConsumer consumer = buffer.getBuffer(RENDER_TYPE);
		BakedModel model = this.dispatcher.getBlockModel(state);
		RandomSource random = RandomSource.create(0L);
		PoseStack.Pose pose = poseStack.last();

		for (Direction dir : Direction.values()) {
			for (BakedQuad quad : model.getQuads(state, dir, random)) {

				consumer.putBulkData(pose, quad, 1.0F, 1.0F, 1.0F, light, packedOverlay);
			}
		}
		for (BakedQuad quad : model.getQuads(state, null, random)) {
			consumer.putBulkData(pose, quad, 1.0F, 1.0F, 1.0F, light, packedOverlay);
		}

		poseStack.popPose();

		super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(SummonedStalactiteEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
}