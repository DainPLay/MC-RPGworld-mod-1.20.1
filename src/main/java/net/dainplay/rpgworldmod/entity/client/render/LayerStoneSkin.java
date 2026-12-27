package net.dainplay.rpgworldmod.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.effect.StoneSkinEffect;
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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LayerStoneSkin extends RenderLayer {

	private static final ResourceLocation STONE_SKIN_64x64 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/stone_skin_overlay.png");
	private static final ResourceLocation STONE_SKIN_64x32 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/stone_skin_overlay_half.png");


	private static final int[] MISSING = new int[0];

	private static final Map<ResourceLocation, int[]> TEX_DIM_CACHE = new ConcurrentHashMap<>();

	private final RenderLayerParent parent;

	public LayerStoneSkin(RenderLayerParent parent) {
		super(parent);
		this.parent = parent;
	}

	private static int[] readDimensions(ResourceLocation tex) {
		var resourceOpt = Minecraft.getInstance().getResourceManager().getResource(tex);
		if (resourceOpt.isEmpty()) {
			return MISSING;
		}
		try (var stream = resourceOpt.get().open()) {
			BufferedImage img = ImageIO.read(stream);
			if (img == null) {
				return MISSING;
			}
			int w = img.getWidth();
			int h = img.getHeight();
			if (w <= 0 || h <= 0) {
				return MISSING;
			}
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
		if (living.getAttribute(Attributes.MAX_HEALTH).getModifier(StoneSkinEffect.MODIFIER_UUID) == null) return;


		if (entity instanceof Player) {
			VertexConsumer oldBuffer = bufferIn.getBuffer(RenderType.entityCutout(STONE_SKIN_64x64));
			pose.pushPose();
			this.getParentModel().renderToBuffer(
					pose,
					oldBuffer,
					packedLight,
					LivingEntityRenderer.getOverlayCoords(living, 0),
					1.0F, 1.0F, 1.0F, 1.0F
			);
			pose.popPose();
			return;
		}


		ResourceLocation entityTex = getTextureLocation(entity);
		int[] dims = TEX_DIM_CACHE.computeIfAbsent(entityTex, LayerStoneSkin::readDimensions);
		if (dims == MISSING) return;

		int bodyW = dims[0];
		int bodyH = dims[1];
		if (bodyW <= 0 || bodyH <= 0) return;

		boolean halfStone = (bodyW / bodyH) != 1;
		ResourceLocation stoneTex = halfStone ? STONE_SKIN_64x32 : STONE_SKIN_64x64;
		int stoneW = 64;
		int stoneH = halfStone ? 32 : 64;

		float scaleU = bodyW / (float) stoneW;
		float scaleV = bodyH / (float) stoneH;

		ModRenderTypes.ensureRepeatWrap(stoneTex);

		VertexConsumer base = bufferIn.getBuffer(ModRenderTypes.getMossOverlay(stoneTex));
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