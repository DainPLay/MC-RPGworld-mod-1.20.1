package net.dainplay.rpgworldmod.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.effect.ModEffects;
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

public class LayerPetrification extends RenderLayer {

	private static final ResourceLocation PETRIFICATION_64x64_1 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_1_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_2 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_2_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_3 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_3_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_4 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_4_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_5 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_5_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_6 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_6_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_7 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_7_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_8 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_8_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x64_9 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_9_overlay.png");
	private static final ResourceLocation PETRIFICATION_64x32_1 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_1_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_2 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_2_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_3 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_3_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_4 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_4_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_5 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_5_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_6 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_6_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_7 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_7_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_8 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_8_overlay_half.png");
	private static final ResourceLocation PETRIFICATION_64x32_9 =
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/petrification/petrification_9_overlay_half.png");


	private static final int[] MISSING = new int[0];

	private static final Map<ResourceLocation, int[]> TEX_DIM_CACHE = new ConcurrentHashMap<>();

	private final RenderLayerParent parent;

	public LayerPetrification(RenderLayerParent parent) {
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
		if (!living.hasEffect(ModEffects.PETRIFICATION.get())) return;
		int amp = living.getEffect(ModEffects.PETRIFICATION.get()).getAmplifier();
		amp = Math.min(amp + 1, 9);
		ResourceLocation RT64 = switch (amp) {
			case 2 -> {
				yield PETRIFICATION_64x64_2;
			}
			case 3 -> {
				yield PETRIFICATION_64x64_3;
			}
			case 4 -> {
				yield PETRIFICATION_64x64_4;
			}
			case 5 -> {
				yield PETRIFICATION_64x64_5;
			}
			case 6 -> {
				yield PETRIFICATION_64x64_6;
			}
			case 7 -> {
				yield PETRIFICATION_64x64_7;
			}
			case 8 -> {
				yield PETRIFICATION_64x64_8;
			}
			case 9 -> {
				yield PETRIFICATION_64x64_9;
			}
			default -> {
				yield PETRIFICATION_64x64_1;
			}
		};
		ResourceLocation RT32 = switch (amp) {
			case 2 -> {
				yield PETRIFICATION_64x32_2;
			}
			case 3 -> {
				yield PETRIFICATION_64x32_3;
			}
			case 4 -> {
				yield PETRIFICATION_64x32_4;
			}
			case 5 -> {
				yield PETRIFICATION_64x32_5;
			}
			case 6 -> {
				yield PETRIFICATION_64x32_6;
			}
			case 7 -> {
				yield PETRIFICATION_64x32_7;
			}
			case 8 -> {
				yield PETRIFICATION_64x32_8;
			}
			case 9 -> {
				yield PETRIFICATION_64x32_9;
			}
			default -> {
				yield PETRIFICATION_64x32_1;
			}
		};


		if (entity instanceof Player) {
			VertexConsumer oldBuffer = bufferIn.getBuffer(RenderType.entityCutout(RT64));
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
		int[] dims = TEX_DIM_CACHE.computeIfAbsent(entityTex, LayerPetrification::readDimensions);
		if (dims == MISSING) return;

		int bodyW = dims[0];
		int bodyH = dims[1];
		if (bodyW <= 0 || bodyH <= 0) return;

		boolean halfStone = (bodyW / bodyH) != 1;
		ResourceLocation stoneTex = halfStone ? RT32 : RT64;
		int stoneW = 64;
		int stoneH = halfStone ? 32 : 64;

		float scaleU = bodyW / (float) stoneW;
		float scaleV = bodyH / (float) stoneH;

		ModRenderTypes.ensureRepeatWrap(stoneTex);

		VertexConsumer base = bufferIn.getBuffer(ModRenderTypes.getOverlay(stoneTex));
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