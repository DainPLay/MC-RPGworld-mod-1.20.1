package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.effect.ClientClicksHandler;
import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.item.custom.BottomlessStoneScrollItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class DestructionPreviewRenderHandler {

	private static final BlockState PREVIEW_STATE = Blocks.POINTED_DRIPSTONE.defaultBlockState()
			.setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN)
			.setValue(PointedDripstoneBlock.THICKNESS, DripstoneThickness.TIP)
			.setValue(PointedDripstoneBlock.WATERLOGGED, Boolean.FALSE);

	@SubscribeEvent
	public static void onRenderLivingPost(RenderLivingEvent.Post<LivingEntity, ?> event) {
		if (!ClientClicksHandler.isDestructionCharging()) return;

		LivingEntity entity = event.getEntity();
		Entity chargeTarget = ClientClicksHandler.getDestructionChargeTarget();
		if (chargeTarget == null) return;
		if (!chargeTarget.getUUID().equals(entity.getUUID())) return;

		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		if (!mc.player.isUsingItem()) return;

		ItemStack useItem = mc.player.getUseItem();
		if (!(useItem.getItem() instanceof BottomlessStoneScrollItem)
				|| useItem.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) <= 0) {
			return;
		}

		if (entity.isRemoved() || !entity.isAlive()) return;

		float partialTicks = event.getPartialTick();
		Vec3 spawnPos = ClientClicksHandler.getCurrentDestructionSpawnPos(partialTicks);
		if (spawnPos == null) return;

		Vec3 interp = entity.getPosition(partialTicks);


		double dx = spawnPos.x - interp.x;
		double dy = spawnPos.y - interp.y;
		double dz = spawnPos.z - interp.z;

		PoseStack poseStack = event.getPoseStack();
		poseStack.pushPose();

		poseStack.translate(dx - 0.5D, dy, dz - 0.5D);

		MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
		BlockRenderDispatcher brd = mc.getBlockRenderer();

		VertexConsumer translucentConsumer = new AlphaModifyingConsumer(
				bufferSource.getBuffer(Sheets.translucentCullBlockSheet()), 0.5F);
		MultiBufferSource alphaSource = renderType -> translucentConsumer;

		brd.renderSingleBlock(PREVIEW_STATE, poseStack, alphaSource,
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
		public VertexConsumer color(int r, int g, int b, int a) {
			delegate.color(r, g, b, (int) (a * alphaMultiplier));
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
		public void defaultColor(int r, int g, int b, int a) {
			delegate.defaultColor(r, g, b, (int) (a * alphaMultiplier));
		}

		@Override
		public void unsetDefaultColor() {
			delegate.unsetDefaultColor();
		}
	}
}