package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class WhiteBlockRenderHandler {
	private static final long FADE_DURATION_MS = 1000L;
	private static final long CONFIRM_TIMEOUT_MS = 5000L;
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
			boolean isCobble = level.getBlockState(e.pos).is(Blocks.COBBLESTONE);

			if (e.confirmedTime == 0) {
				if (isCobble) {
					e.confirmedTime = now;
					return false;
				}

				return now - e.startTime > CONFIRM_TIMEOUT_MS;
			}


			if (!isCobble) return true;


			return now - e.confirmedTime >= FADE_DURATION_MS;
		});

		if (entries.isEmpty()) return;

		PoseStack poseStack = event.getPoseStack();
		MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
		VertexConsumer consumer = bufferSource.getBuffer(ModRenderTypes.WHITE_CUBE);
		Vec3 camPos = event.getCamera().getPosition();

		for (Entry entry : entries) {
			if (entry.confirmedTime == 0) continue;

			float elapsed = (now - entry.confirmedTime) / (float) FADE_DURATION_MS;
			float alpha = Math.max(0.0F, 1.0F - elapsed);
			if (alpha <= 0.0F) continue;

			renderFilledCube(poseStack, consumer,
					entry.pos.getX() - camPos.x,
					entry.pos.getY() - camPos.y,
					entry.pos.getZ() - camPos.z,
					1.0F, 1.0F, 1.0F, alpha, EXPAND);
		}

		bufferSource.endBatch(ModRenderTypes.WHITE_CUBE);
	}

	private static void renderFilledCube(PoseStack poseStack, VertexConsumer consumer,
										 double x, double y, double z,
										 float r, float g, float b, float a, float expand) {
		PoseStack.Pose pose = poseStack.last();
		Matrix4f matrix = pose.pose();

		float x0 = (float) (x - expand);
		float y0 = (float) (y - expand);
		float z0 = (float) (z - expand);
		float x1 = (float) (x + 1.0 + expand);
		float y1 = (float) (y + 1.0 + expand);
		float z1 = (float) (z + 1.0 + expand);


		consumer.vertex(matrix, x1, y0, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y1, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y1, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y0, z1).color(r, g, b, a).endVertex();

		consumer.vertex(matrix, x0, y0, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y0, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y1, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y1, z0).color(r, g, b, a).endVertex();

		consumer.vertex(matrix, x0, y1, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y1, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y1, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y1, z0).color(r, g, b, a).endVertex();

		consumer.vertex(matrix, x0, y0, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y0, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y0, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y0, z1).color(r, g, b, a).endVertex();

		consumer.vertex(matrix, x0, y0, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y0, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y1, z1).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y1, z1).color(r, g, b, a).endVertex();

		consumer.vertex(matrix, x1, y0, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y0, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x0, y1, z0).color(r, g, b, a).endVertex();
		consumer.vertex(matrix, x1, y1, z0).color(r, g, b, a).endVertex();
	}

	private static class Entry {
		final long castId;
		final BlockPos pos;
		final long startTime;
		long confirmedTime = 0;

		Entry(long castId, BlockPos pos, long startTime) {
			this.castId = castId;
			this.pos = pos;
			this.startTime = startTime;
		}
	}
}