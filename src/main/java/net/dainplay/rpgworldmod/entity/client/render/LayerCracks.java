package net.dainplay.rpgworldmod.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.network.ClientDestroyProgressHandler;
import net.dainplay.rpgworldmod.render.ModRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LayerCracks extends RenderLayer {


	private static final ResourceLocation[] CRACK_TEXTURES = new ResourceLocation[10];
	private static final int[] MISSING = new int[0];
	private static final Map<ResourceLocation, int[]> TEX_DIM_CACHE = new ConcurrentHashMap<>();
	private static final int CRACK_TEX_SIZE = 16;
	private static final float DEFAULT_TILE = 4.0F;

	static {
		for (int i = 0; i < 10; i++) {
			CRACK_TEXTURES[i] = new ResourceLocation("textures/block/destroy_stage_" + i + ".png");
		}
	}

	private final RenderLayerParent parent;

	public LayerCracks(RenderLayerParent parent) {
		super(parent);
		this.parent = parent;
	}

	private static int[] readDimensions(ResourceLocation tex) {
		var resourceOpt = Minecraft.getInstance().getResourceManager().getResource(tex);
		if (resourceOpt.isEmpty()) return MISSING;
		try (var stream = resourceOpt.get().open()) {
			BufferedImage img = ImageIO.read(stream);
			if (img == null) return MISSING;
			int w = img.getWidth();
			int h = img.getHeight();
			if (w <= 0 || h <= 0) return MISSING;
			return new int[]{w, h};
		} catch (IOException e) {
			return MISSING;
		}
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource bufferIn, int packedLight, Entity entity,
					   float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
					   float netHeadYaw, float headPitch) {
		if (!(entity instanceof LivingEntity living)) return;
		if (!living.hasEffect(ModEffects.PETRIFICATION.get())) return;

		float progress = ClientDestroyProgressHandler.getProgress(entity.getId());
		if (progress <= 0.0F) return;


		int stage = Math.min(9, Math.max(0, (int) (progress * 10.0F)));
		ResourceLocation crackTex = CRACK_TEXTURES[stage];


		ModRenderTypes.ensureRepeatWrap(crackTex);


		ResourceLocation entityTex = this.parent.getTextureLocation(entity);
		int[] dims = TEX_DIM_CACHE.computeIfAbsent(entityTex, LayerCracks::readDimensions);

		RenderType renderType;
		float scaleU;
		float scaleV;

		if (entity instanceof Player) {


			renderType = RenderType.entityCutout(crackTex);
			if (dims != MISSING) {
				scaleU = dims[0] / (float) CRACK_TEX_SIZE;
				scaleV = dims[1] / (float) CRACK_TEX_SIZE;
			} else {
				scaleU = DEFAULT_TILE;
				scaleV = DEFAULT_TILE;
			}
		} else if (dims != MISSING) {


			renderType = ModRenderTypes.getOverlay(crackTex);
			scaleU = dims[0] / (float) CRACK_TEX_SIZE;
			scaleV = dims[1] / (float) CRACK_TEX_SIZE;
		} else {

			renderType = RenderType.entityCutout(crackTex);
			scaleU = DEFAULT_TILE;
			scaleV = DEFAULT_TILE;
		}

		VertexConsumer base = bufferIn.getBuffer(renderType);
		VertexConsumer tiled = new TilingVertexConsumer(base, scaleU, scaleV);

		pose.pushPose();
		this.getParentModel().renderToBuffer(
				pose,
				tiled,
				packedLight,
				LivingEntityRenderer.getOverlayCoords(living, 0),
				1.0F, 1.0F, 1.0F, 1.0F
		);
		pose.popPose();
	}


	private static final class TilingVertexConsumer implements VertexConsumer {
		private final VertexConsumer delegate;
		private final float uScale;
		private final float vScale;

		TilingVertexConsumer(VertexConsumer delegate, float uScale, float vScale) {
			this.delegate = delegate;
			this.uScale = uScale;
			this.vScale = vScale;
		}

		@Override
		public VertexConsumer vertex(double x, double y, double z) {
			delegate.vertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer color(int r, int g, int b, int a) {
			delegate.color(r, g, b, a);
			return this;
		}

		@Override
		public VertexConsumer uv(float u, float v) {
			delegate.uv(u * uScale, v * vScale);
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
			delegate.defaultColor(r, g, b, a);
		}

		@Override
		public void unsetDefaultColor() {
			delegate.unsetDefaultColor();
		}
	}
}