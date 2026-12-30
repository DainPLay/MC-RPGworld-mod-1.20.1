package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class ModRenderTypes extends RenderType {
	public static final RenderStateShard.TexturingStateShard SUMMONED_ENTITY_GLINT_TEXTURING = new RenderStateShard.TexturingStateShard("summoned_entity_glint_texturing", () -> {
		setupGlintTexturing(1F);
	}, () -> {
		RenderSystem.resetTextureMatrix();
	});
	public static final Function<ResourceLocation, RenderType> SPELL_EFFECT = Util.memoize((texture) -> {
		RenderType.CompositeState rendertype$compositestate = RenderType.CompositeState.builder()
				.setShaderState(RENDERTYPE_ENTITY_ALPHA_SHADER)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setWriteMaskState(COLOR_DEPTH_WRITE)
				.createCompositeState(false);
		return create("spell_effect", DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 256, false, true, rendertype$compositestate);
	});
	public static final Function<ResourceLocation, RenderType> GLOW_SPELL_EFFECT = Util.memoize((texture) -> {
		RenderType.CompositeState rendertype$compositestate = RenderType.CompositeState.builder()
				.setShaderState(RENDERTYPE_ENTITY_ALPHA_SHADER)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
				.setTransparencyState(ADDITIVE_TRANSPARENCY)
				.setWriteMaskState(COLOR_DEPTH_WRITE)
				.createCompositeState(false);
		return create("glow_spell_effect", DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 256, false, true, rendertype$compositestate);
	});
	public static final RenderType GLOWING_OUTLINE = RenderType.create(
			"glowing_outline",
			DefaultVertexFormat.POSITION_COLOR_NORMAL,
			VertexFormat.Mode.LINES,
			256,
			RenderType.CompositeState.builder()
					.setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeLinesShader))
					.setLineState(new RenderStateShard.LineStateShard(OptionalDouble.empty()))
					.setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
					.setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
					.setWriteMaskState(RenderStateShard.COLOR_WRITE)
					.setCullState(RenderStateShard.NO_CULL)
					.setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
					.createCompositeState(false)
	);
	public static final RenderType BEAMS_RENDER_TYPE = RenderType.create(
			"custom_beams",
			DefaultVertexFormat.POSITION_COLOR,
			VertexFormat.Mode.QUADS,
			256, false, true,
			RenderType.CompositeState.builder()
					.setShaderState(RENDERTYPE_LIGHTNING_SHADER)
					.setWriteMaskState(COLOR_DEPTH_WRITE)
					.setTransparencyState(LIGHTNING_TRANSPARENCY)
					.createCompositeState(false)
	);
	public static final RenderType WHITE_CUBE = RenderType.create(
			"white_cube",
			DefaultVertexFormat.POSITION_COLOR,
			VertexFormat.Mode.QUADS,
			256,
			false,
			true,
			RenderType.CompositeState.builder()
					.setShaderState(POSITION_COLOR_SHADER)
					.setTransparencyState(LIGHTNING_TRANSPARENCY)
					.setDepthTestState(LEQUAL_DEPTH_TEST)
					.setWriteMaskState(COLOR_DEPTH_WRITE)
					.setCullState(CULL)
					.createCompositeState(false)
	);
	private static final ResourceLocation ALTERATION_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/alteration_glint.png");
	public static final RenderType ALTERATION_GLINT = create(
			"alteration_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(ALTERATION_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final ResourceLocation DESTRUCTION_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/destruction_glint.png");
	public static final RenderType DESTRUCTION_GLINT = create(
			"destruction_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(DESTRUCTION_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final ResourceLocation RESTORATION_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/restoration_glint.png");
	public static final RenderType RESTORATION_GLINT = create(
			"restoration_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(RESTORATION_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final ResourceLocation CONJURATION_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/conjuration_glint.png");
	public static final RenderType CONJURATION_GLINT = create(
			"conjuration_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(CONJURATION_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final ResourceLocation ILLUSION_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/illusion_glint.png");
	public static final RenderType ILLUSION_GLINT = create(
			"illusion_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(ILLUSION_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final ResourceLocation NECROMANCY_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/necromancy_glint.png");
	public static final RenderType NECROMANCY_GLINT = create(
			"necromancy_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(NECROMANCY_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final ResourceLocation SUMMONED_GLINT_TEXTURE =
			new ResourceLocation("rpgworldmod", "textures/misc/summoned_glint.png");
	public static final RenderType SUMMONED_GLINT = create(
			"summoned_glint",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(SUMMONED_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(GLINT_TEXTURING)
					.createCompositeState(false)
	);
	public static final RenderType SUMMONED_GLINT_ENTITY = create(
			"summoned_glint_entity",
			DefaultVertexFormat.POSITION_TEX,
			VertexFormat.Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
					.setShaderState(RENDERTYPE_GLINT_SHADER)
					.setTextureState(new TextureStateShard(SUMMONED_GLINT_TEXTURE, true, false))
					.setWriteMaskState(COLOR_WRITE)
					.setCullState(NO_CULL)
					.setDepthTestState(EQUAL_DEPTH_TEST)
					.setTransparencyState(GLINT_TRANSPARENCY)
					.setTexturingState(SUMMONED_ENTITY_GLINT_TEXTURING)
					.createCompositeState(false)
	);
	private static final Map<ResourceLocation, RenderType> MOSS_OVERLAY_CACHE = new ConcurrentHashMap<>();

	private ModRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode,
						   int bufferSize, boolean affectsCrumbling, boolean sortOnUpload,
						   Runnable setupState, Runnable clearState) {
		super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
	}

	public static RenderType getItemEntityTranslucentCull(ResourceLocation texture) {
		return RenderType.create("item_entity_translucent_cull_fabulous_" + texture.toString(),
				DefaultVertexFormat.NEW_ENTITY,
				VertexFormat.Mode.QUADS,
				256,
				true,
				true,
				RenderType.CompositeState.builder()
						.setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
						.setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
						.setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
						.setCullState(RenderStateShard.CULL)
						.setLightmapState(RenderStateShard.LIGHTMAP)
						.setOverlayState(RenderStateShard.OVERLAY)
						.setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
						.createCompositeState(true));
	}

	public static void ensureRepeatWrap(ResourceLocation texture) {
		RenderSystem.setShaderTexture(0, texture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
	}

	public static RenderType getMossOverlay(ResourceLocation mossTexture) {
		return MOSS_OVERLAY_CACHE.computeIfAbsent(mossTexture, ModRenderTypes::createMossOverlay);
	}

	private static RenderType createMossOverlay(ResourceLocation mossTexture) {
		return RenderType.create(
				"moss_overlay_" + mossTexture.getPath(),
				DefaultVertexFormat.NEW_ENTITY,
				VertexFormat.Mode.QUADS,
				256,
				true,
				true,
				RenderType.CompositeState.builder()
						.setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER)
						.setTextureState(new RenderStateShard.TextureStateShard(mossTexture, false, false))
						.setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
						.setCullState(RenderStateShard.CULL)
						.setLightmapState(RenderStateShard.LIGHTMAP)
						.setOverlayState(RenderStateShard.OVERLAY)
						.setWriteMaskState(RenderStateShard.COLOR_WRITE)
						.setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
						.createCompositeState(true)
		);
	}

	public static RenderType getOverlay(ResourceLocation mossTexture) {
		return MOSS_OVERLAY_CACHE.computeIfAbsent(mossTexture, ModRenderTypes::createOverlay);
	}

	private static RenderType createOverlay(ResourceLocation mossTexture) {
		return RenderType.create(
				"moss_overlay_" + mossTexture.getPath(),
				DefaultVertexFormat.NEW_ENTITY,
				VertexFormat.Mode.QUADS,
				256,
				true,
				true,
				RenderType.CompositeState.builder()
						.setShaderState(RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER)
						.setTextureState(new RenderStateShard.TextureStateShard(mossTexture, false, false))
						.setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
						.setCullState(RenderStateShard.NO_CULL)
						.setLightmapState(RenderStateShard.LIGHTMAP)
						.setOverlayState(RenderStateShard.OVERLAY)
						.setWriteMaskState(RenderStateShard.COLOR_WRITE)
						.setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
						.createCompositeState(true)
		);
	}

}