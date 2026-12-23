package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;


@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class AlterationBlockRenderHandler {
	private static final long FADE_DURATION_MS = 1000L;
	private static final float EXPAND = 0.001F;

	private static final List<Entry> entries = new ArrayList<>();

	public static void addPositions(long castId, List<BlockPos> positions) {
		long now = System.currentTimeMillis();
		for (BlockPos pos : positions) {
			entries.add(new Entry(castId, pos, now));
		}
	}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
		if (entries.isEmpty()) return;

		Minecraft mc = Minecraft.getInstance();
		Level level = mc.level;
		if (level == null) return;

		long now = System.currentTimeMillis();

		entries.removeIf(e -> {
			if (level.getBlockState(e.pos).isAir()) return true;
			return now - e.startTime >= FADE_DURATION_MS;
		});

		if (entries.isEmpty()) return;

		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
		VertexConsumer consumer = bufferSource.getBuffer(ModRenderTypes.WHITE_CUBE);
		Vec3 camPos = event.getCamera().getPosition();
		BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
		BakedModel missingModel = mc.getModelManager().getMissingModel();

		for (Entry entry : entries) {
			float elapsed = (now - entry.startTime) / (float) FADE_DURATION_MS;
			float alpha = Math.max(0.0F, 1.0F - elapsed);
			if (alpha <= 0.0F) continue;

			BlockState state = entry.getState(level);
			if (state.isAir()) continue;

			boolean useShapeFallback = false;
			BakedModel model = null;

			RenderShape renderShape = state.getRenderShape();


			if (renderShape == RenderShape.ENTITYBLOCK_ANIMATED
					|| renderShape == RenderShape.INVISIBLE) {
				useShapeFallback = true;
			} else {
				model = entry.getModel(level, dispatcher);


				if (model == null || model == missingModel) {
					useShapeFallback = true;
				} else if (!entry.hasQuads(state, model)) {
					useShapeFallback = true;
				}
			}

			if (useShapeFallback) {
				VoxelShape voxelShape = state.getShape(level, entry.pos);
				if (voxelShape.isEmpty()) voxelShape = Shapes.block();
				renderShapeInWhite(poseStack, consumer, voxelShape, entry.pos, camPos, 1F, 1F, 1F, alpha);
			} else {
				renderModelInWhite(poseStack, consumer, model, state, entry.pos, camPos, 1F, 1F, 1F, alpha);
			}
		}

		bufferSource.endBatch(ModRenderTypes.WHITE_CUBE);
	}


	private static boolean checkHasQuads(BakedModel model, BlockState state) {

		RandomSource random = RandomSource.create(0L);
		for (Direction dir : Direction.values()) {
			if (!model.getQuads(state, dir, random).isEmpty()) return true;
		}
		return !model.getQuads(state, null, random).isEmpty();
	}


	private static void renderModelInWhite(PoseStack poseStack, VertexConsumer consumer,
										   BakedModel model, BlockState state,
										   BlockPos pos, Vec3 camPos,
										   float r, float g, float b, float alpha) {
		poseStack.pushPose();
		poseStack.translate(pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z);
		Matrix4f matrix = poseStack.last().pose();

		RandomSource random = RandomSource.create(0L);


		for (Direction dir : Direction.values()) {
			List<BakedQuad> quads = model.getQuads(state, dir, random);
			for (BakedQuad quad : quads) {
				emitQuadWhite(consumer, matrix, quad, r, g, b, alpha);
			}
		}


		List<BakedQuad> generalQuads = model.getQuads(state, null, random);
		for (BakedQuad quad : generalQuads) {
			emitQuadWhite(consumer, matrix, quad, r, g, b, alpha);
		}

		poseStack.popPose();
	}

	private static void emitQuadWhite(VertexConsumer consumer, Matrix4f matrix, BakedQuad quad,
									  float r, float g, float b, float a) {
		int[] data = quad.getVertices();
		int stride = data.length / 4;
		for (int i = 0; i < 4; i++) {
			int offset = i * stride;
			float x = Float.intBitsToFloat(data[offset]);
			float y = Float.intBitsToFloat(data[offset + 1]);
			float z = Float.intBitsToFloat(data[offset + 2]);
			consumer.vertex(matrix, x, y, z).color(r, g, b, a).endVertex();
		}
	}


	private static void renderShapeInWhite(PoseStack poseStack, VertexConsumer consumer,
										   VoxelShape shape, BlockPos pos, Vec3 camPos,
										   float r, float g, float b, float alpha) {
		double baseX = pos.getX() - camPos.x;
		double baseY = pos.getY() - camPos.y;
		double baseZ = pos.getZ() - camPos.z;

		Matrix4f matrix = poseStack.last().pose();

		for (AABB box : shape.toAabbs()) {
			float x0 = (float) (baseX + box.minX - EXPAND);
			float y0 = (float) (baseY + box.minY - EXPAND);
			float z0 = (float) (baseZ + box.minZ - EXPAND);
			float x1 = (float) (baseX + box.maxX + EXPAND);
			float y1 = (float) (baseY + box.maxY + EXPAND);
			float z1 = (float) (baseZ + box.maxZ + EXPAND);


			consumer.vertex(matrix, x1, y0, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y1, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y1, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y0, z1).color(r, g, b, alpha).endVertex();


			consumer.vertex(matrix, x0, y0, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y0, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y1, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y1, z0).color(r, g, b, alpha).endVertex();


			consumer.vertex(matrix, x0, y1, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y1, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y1, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y1, z0).color(r, g, b, alpha).endVertex();


			consumer.vertex(matrix, x0, y0, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y0, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y0, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y0, z1).color(r, g, b, alpha).endVertex();


			consumer.vertex(matrix, x0, y0, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y0, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y1, z1).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y1, z1).color(r, g, b, alpha).endVertex();


			consumer.vertex(matrix, x1, y0, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y0, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x0, y1, z0).color(r, g, b, alpha).endVertex();
			consumer.vertex(matrix, x1, y1, z0).color(r, g, b, alpha).endVertex();
		}
	}


	private static class Entry {
		final long castId;
		final BlockPos pos;
		final long startTime;
		private BakedModel cachedModel;
		private BlockState cachedState;
		private Boolean cachedHasQuads;

		Entry(long castId, BlockPos pos, long startTime) {
			this.castId = castId;
			this.pos = pos;
			this.startTime = startTime;
		}

		BlockState getState(Level level) {
			BlockState state = level.getBlockState(pos);
			if (state != cachedState) {
				cachedState = state;
				cachedModel = null;
				cachedHasQuads = null;
			}
			return state;
		}

		BakedModel getModel(Level level, BlockRenderDispatcher dispatcher) {
			BlockState state = getState(level);
			if (state.isAir()) return null;
			if (cachedModel == null) {
				cachedModel = dispatcher.getBlockModel(state);
			}
			return cachedModel;
		}

		boolean hasQuads(BlockState state, BakedModel model) {
			if (cachedHasQuads != null) return cachedHasQuads;
			cachedHasQuads = checkHasQuads(model, state);
			return cachedHasQuads;
		}
	}
}