package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.dainplay.rpgworldmod.item.ModItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CoilcarrotBlockRenderer implements BlockEntityRenderer<CoilcarrotBlockEntity> {

	private static final RenderType TRANSLUCENT_ITEM = Sheets.translucentItemSheet();
	
	private static final float FLEE_DESCENT = 0.5f;

	private final ItemRenderer itemRenderer;

	public CoilcarrotBlockRenderer(BlockEntityRendererProvider.Context context) {
		this.itemRenderer = context.getItemRenderer();
	}

	@Override
	public void render(CoilcarrotBlockEntity be, float partialTick, PoseStack poseStack,
					   MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

		float progress = Mth.lerp(partialTick, be.getPrevAnimationProgress(), be.getAnimationProgress());
		progress = Mth.clamp(progress, 0f, 1f);
		float eased = progress * progress * (3f - 2f * progress);

		boolean inserting = be.isInserting();
		float insertProgress = be.getInsertProgress(partialTick);
		insertProgress = Mth.clamp(insertProgress, 0f, 1f);
		float insertEased = insertProgress * insertProgress * (3f - 2f * insertProgress);

		int curStage = be.getStage();
		float fleeProgress = be.getFleeProgress();

		poseStack.pushPose();

		if (fleeProgress > 0f) {
			poseStack.translate(0f, -FLEE_DESCENT * fleeProgress, 0f);
		}

		
		if (inserting) {
			
			float stageFloat = Mth.lerp(insertEased, be.getInsertFromStage(), be.getInsertToStage());
			int lower = Mth.floor(stageFloat);
			int upper = lower + 1;
			float frac = stageFloat - lower;

			renderBaseItem(be, lower, 1f,
					poseStack, buffer, combinedLight, combinedOverlay);
			if (frac > 0.001f && upper <= be.getInsertFromStage()) {
				renderBaseItem(be, upper, frac,
						poseStack, buffer, combinedLight, combinedOverlay);
			}
		} else if (progress > 0f && progress < 1f && curStage > 0) {
			renderBaseItem(be, curStage - 1, 1f,
					poseStack, buffer, combinedLight, combinedOverlay);
			renderBaseItem(be, curStage, eased,
					poseStack, buffer, combinedLight, combinedOverlay);
		} else {
			renderBaseItem(be, curStage, 1f,
					poseStack, buffer, combinedLight, combinedOverlay);
		}

		
		float rot;
		float yOffset;

		if (inserting) {
			
			rot = Mth.lerp(
					insertEased,
					be.getInsertFromStage() * 90f,
					be.getInsertToStage() * 90f
			);

			
			yOffset = Mth.lerp(insertEased, 0f, -6f / 16f);
		} else {
			rot = Mth.lerp(eased, be.getRotationStart(), be.getRotationEnd());
			yOffset = Mth.lerp(eased, be.getOffsetStart(), be.getOffsetEnd());
		}

		rot += 360f * fleeProgress;

		poseStack.pushPose();
		poseStack.translate(0.5, 0.5 + yOffset, 0.5);
		poseStack.mulPose(Axis.YP.rotationDegrees(-rot));

		int growingStage = inserting
				? be.getInsertFromStage()
				: curStage;

		ItemStack rotStack = new ItemStack(ModItems.COILCARROT.get());
		CompoundTag rotNbt = new CompoundTag();
		rotNbt.putInt("Growing", growingStage + 1);
		rotStack.setTag(rotNbt);

		this.itemRenderer.renderStatic(
				rotStack,
				ItemDisplayContext.NONE,
				combinedLight,
				combinedOverlay,
				poseStack,
				buffer,
				be.getLevel(),
				0
		);

		poseStack.popPose();
		poseStack.popPose();
	}

	private void renderBaseItem(CoilcarrotBlockEntity be, int stage, float alpha,
								PoseStack poseStack, MultiBufferSource buffer,
								int light, int overlay) {
		if (alpha <= 0.001f) return;

		poseStack.pushPose();
		poseStack.translate(0.5, 0.05, 0.5);
		poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
		poseStack.translate(0F, 0F, 0.0499F);
		poseStack.scale(1F, 1F, 0F);

		ItemStack baseStack = new ItemStack(ModItems.COILCARROT.get());
		CompoundTag baseNbt = new CompoundTag();
		baseNbt.putInt("Growing", stage + 5);
		baseStack.setTag(baseNbt);

		MultiBufferSource wrappedBuffer = new AlphaBufferSource(buffer, alpha);
		this.itemRenderer.renderStatic(
				baseStack,
				ItemDisplayContext.FIXED,
				light,
				overlay,
				poseStack,
				wrappedBuffer,
				be.getLevel(),
				1
		);
		poseStack.popPose();
	}

	private static final class AlphaBufferSource implements MultiBufferSource {
		private final MultiBufferSource delegate;
		private final float alpha;

		AlphaBufferSource(MultiBufferSource delegate, float alpha) {
			this.delegate = delegate;
			this.alpha = alpha;
		}

		@Override
		public VertexConsumer getBuffer(RenderType type) {
			return new AlphaBuffer(delegate.getBuffer(TRANSLUCENT_ITEM), alpha);
		}
	}

	private static final class AlphaBuffer implements VertexConsumer {
		private final VertexConsumer delegate;
		private final float alphaMul;

		AlphaBuffer(VertexConsumer delegate, float alphaMul) {
			this.delegate = delegate;
			this.alphaMul = alphaMul;
		}

		@Override
		public VertexConsumer vertex(double x, double y, double z) {
			delegate.vertex(x, y, z);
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
		public VertexConsumer color(int r, int g, int b, int a) {
			delegate.color(r, g, b, (int) (a * alphaMul));
			return this;
		}

		@Override
		public VertexConsumer color(float r, float g, float b, float a) {
			delegate.color(r, g, b, a * alphaMul);
			return this;
		}

		@Override
		public void defaultColor(int r, int g, int b, int a) {
			delegate.defaultColor(r, g, b, (int) (a * alphaMul));
		}

		@Override
		public void unsetDefaultColor() {
			delegate.unsetDefaultColor();
		}

		@Override
		public void vertex(float x, float y, float z, float r, float g, float b, float a,
						   float u, float v, int overlay, int light,
						   float nx, float ny, float nz) {
			delegate.vertex(x, y, z, r, g, b, a * alphaMul, u, v, overlay, light, nx, ny, nz);
		}
	}
}