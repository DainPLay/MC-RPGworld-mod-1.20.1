package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = RPGworldMod.MOD_ID)
public class OutlineCompositeCache {

	private static final Map<String, Result> CACHE = new HashMap<>();
	private static final Map<ResourceLocation, DynamicTexture> TEXTURES = new HashMap<>();
	private static int counter = 0;

	public static Result getOrCreateAnimated(ResourceLocation source, ResourceLocation overlay,
											 int cols, int rows, int frameCount) {
		return getOrCreate(source, overlay, cols, rows, frameCount);
	}

	public static Result getOrCreateStatic(ResourceLocation source, ResourceLocation overlay) {
		return getOrCreate(source, overlay, 1, 1, 1);
	}

	private static Result getOrCreate(ResourceLocation source, ResourceLocation overlay,
									  int cols, int rows, int frameCount) {
		String key = source + "|" + overlay + "|" + cols + "|" + rows + "|" + frameCount;
		Result cached = CACHE.get(key);
		if (cached != null) return cached;

		NativeImage src = loadImage(source);
		NativeImage ovl = loadImage(overlay);
		if (src == null || ovl == null) {
			RPGworldMod.LOGGER.warn("[OutlineComposite] missing texture src={} ovl={}", source, overlay);
			return null;
		}
		try {
			int srcW = src.getWidth(), srcH = src.getHeight();
			int ovlW = ovl.getWidth(), ovlH = ovl.getHeight();

			int frameH = srcH - (frameCount - 1);
			if (frameH <= 0 || ovlW != srcW || ovlH != frameH) {
				RPGworldMod.LOGGER.warn("[OutlineComposite] size mismatch src={}x{} ovl={}x{} frameH={} frames={}",
						srcW, srcH, ovlW, ovlH, frameH, frameCount);
				return null;
			}

			int atlasW = cols * srcW;
			int atlasH = rows * frameH;
			if (atlasW > 8192 || atlasH > 8192) {
				RPGworldMod.LOGGER.warn("[OutlineComposite] atlas too large {}x{}", atlasW, atlasH);
				return null;
			}

			NativeImage atlas = new NativeImage(atlasW, atlasH, false);
			for (int f = 0; f < frameCount; f++) {
				int cellX = (f % cols) * srcW;
				int cellY = (f / cols) * frameH;
				for (int y = 0; y < frameH; y++) {
					int srcY = f + y;
					for (int x = 0; x < srcW; x++) {
						int s = src.getPixelRGBA(x, srcY);
						int o = ovl.getPixelRGBA(x, y);
						atlas.setPixelRGBA(cellX + x, cellY + y, blendOver(s, o));
					}
				}
			}

			DynamicTexture dyn = new DynamicTexture(atlas);
			ResourceLocation rl = new ResourceLocation(RPGworldMod.MOD_ID,
					"outline_composite/" + (counter++));
			Minecraft.getInstance().getTextureManager().register(rl, dyn);
			TEXTURES.put(rl, dyn);

			Result result = new Result(rl, cols, rows);
			CACHE.put(key, result);
			return result;
		} catch (Exception e) {
			RPGworldMod.LOGGER.error("[OutlineComposite] failed", e);
			return null;
		} finally {
			src.close();
			ovl.close();
		}
	}

	private static NativeImage loadImage(ResourceLocation rl) {
		try {
			var opt = Minecraft.getInstance().getResourceManager().getResource(rl);
			if (opt.isEmpty()) return null;
			try (InputStream is = opt.get().open()) {
				return NativeImage.read(is);
			}
		} catch (Exception e) {
			return null;
		}
	}

	private static int blendOver(int baseABGR, int overlayABGR) {
		int aB = (baseABGR >> 24) & 0xFF;
		int bB = (baseABGR >> 16) & 0xFF;
		int gB = (baseABGR >> 8) & 0xFF;
		int rB = baseABGR & 0xFF;

		int aO = (overlayABGR >> 24) & 0xFF;
		int bO = (overlayABGR >> 16) & 0xFF;
		int gO = (overlayABGR >> 8) & 0xFF;
		int rO = overlayABGR & 0xFF;

		float aOf = aO / 255f;
		float aBf = aB / 255f;
		float aOutF = aOf + aBf * (1f - aOf);
		int aOut = Math.round(aOutF * 255f);
		int rOut, gOut, bOut;
		if (aOutF == 0f) {
			rOut = gOut = bOut = 0;
		} else {
			rOut = Math.round((rO * aOf + rB * aBf * (1f - aOf)) / aOutF);
			gOut = Math.round((gO * aOf + gB * aBf * (1f - aOf)) / aOutF);
			bOut = Math.round((bO * aOf + bB * aBf * (1f - aOf)) / aOutF);
		}
		return (aOut << 24) | (bOut << 16) | (gOut << 8) | rOut;
	}

	@SubscribeEvent
	public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener(new PreparableReloadListener() {
			@Override
			public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager mgr,
												  ProfilerFiller prepProf, ProfilerFiller applyProf,
												  Executor bg, Executor main) {
				return barrier.wait(null).thenRunAsync(() -> {
					Minecraft mc = Minecraft.getInstance();
					for (Map.Entry<ResourceLocation, DynamicTexture> e : TEXTURES.entrySet()) {
						mc.getTextureManager().register(e.getKey(), e.getValue());
					}
				}, main);
			}

			@Override
			public String getName() {
				return "RPGworldModOutlineComposite";
			}
		});
	}

	public static final class Result {
		public final ResourceLocation rl;
		public final int cols, rows;

		public Result(ResourceLocation rl, int cols, int rows) {
			this.rl = rl;
			this.cols = cols;
			this.rows = rows;
		}
	}
}