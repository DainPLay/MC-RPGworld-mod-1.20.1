package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.item.custom.BottomlessStoneScrollItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class ConjurationPreviewRenderHandler {
	@Nullable
	private static BlockPos previewPos = null;

	public static void setPreviewPos(@Nullable BlockPos pos) {
		previewPos = pos;
	}

	public static void clear() {
		previewPos = null;
	}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
		if (previewPos == null) return;

		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;


		if (!mc.player.isUsingItem()) {
			previewPos = null;
			return;
		}
		ItemStack useItem = mc.player.getUseItem();
		if (!(useItem.getItem() instanceof BottomlessStoneScrollItem)
				|| useItem.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) <= 0) {
			previewPos = null;
			return;
		}

		PoseStack poseStack = event.getPoseStack();
		Vec3 camPos = event.getCamera().getPosition();

		poseStack.pushPose();
		poseStack.translate(
				previewPos.getX() - camPos.x,
				previewPos.getY() - camPos.y,
				previewPos.getZ() - camPos.z
		);

		MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
		BlockRenderDispatcher brd = mc.getBlockRenderer();
		BlockState state = Blocks.COBBLESTONE.defaultBlockState();


		VertexConsumer translucentConsumer = new AlphaModifyingConsumer(
				bufferSource.getBuffer(Sheets.translucentCullBlockSheet()), 0.5F);
		MultiBufferSource alphaSource = renderType -> translucentConsumer;

		brd.renderSingleBlock(state, poseStack, alphaSource,
				LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

		bufferSource.endBatch(Sheets.translucentCullBlockSheet());
		poseStack.popPose();
	}


	private static class AlphaModifyingConsumer implements VertexConsumer {
		private final VertexConsumer delegate;
		private final float alphaMultiplier;

		AlphaModifyingConsumer(VertexConsumer delegate, float alphaMultiplier) {
			this.delegate = delegate;
			this.alphaMultiplier = alphaMultiplier;
		}

		@Override
		public VertexConsumer vertex(double x, double y, double z) {
			delegate.vertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer color(int red, int green, int blue, int alpha) {
			delegate.color(red, green, blue, (int) (alpha * alphaMultiplier));
			return this;
		}

		@Override
		public VertexConsumer uv(float u, float v) {
			delegate.uv(u, v);
			return this;
		}

		@Override
		public VertexConsumer overlayCoords(int u, int v) {
			delegate.overlayCoords(u, v);
			return this;
		}

		@Override
		public VertexConsumer uv2(int u, int v) {
			delegate.uv2(u, v);
			return this;
		}

		@Override
		public VertexConsumer normal(float x, float y, float z) {
			delegate.normal(x, y, z);
			return this;
		}

		@Override
		public void endVertex() {
			delegate.endVertex();
		}

		@Override
		public void defaultColor(int red, int green, int blue, int alpha) {
			delegate.defaultColor(red, green, blue, (int) (alpha * alphaMultiplier));
		}

		@Override
		public void unsetDefaultColor() {
			delegate.unsetDefaultColor();
		}
	}
}