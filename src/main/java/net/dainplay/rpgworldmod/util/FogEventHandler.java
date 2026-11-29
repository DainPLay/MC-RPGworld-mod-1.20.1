package net.dainplay.rpgworldmod.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.biome.BiomeRegistry;
import net.dainplay.rpgworldmod.network.ClientWeatherChunkData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RPGworldMod.MOD_ID, value = Dist.CLIENT)
public class FogEventHandler {
	private static final float[] rieFogColors = new float[3];
	private static float rieFogColor = 0F;
	private static float rieFog = 1F;

	@SubscribeEvent
	public static void fogColors(ViewportEvent.ComputeFogColor event) {
		boolean flag = shouldApplyFog();
		if ((flag || rieFogColor > 0F) && event.getCamera().getFluidInCamera() == FogType.NONE && !(event.getCamera().getBlockAtCamera().getBlock() instanceof LiquidBlock)) {
			final float[] realColors = {event.getRed(), event.getGreen(), event.getBlue()};
			final float[] lerpColors = {1.0f, 1.0f, 1.0f};
			for (int i = 0; i < 3; i++) {
				final float real = realColors[i];
				final float rie_fog = lerpColors[i];
				final boolean inverse = real > rie_fog;
				rieFogColors[i] = real == rie_fog ? rie_fog : Mth.clampedLerp(inverse ? rie_fog : real, inverse ? real : rie_fog, rieFogColor);
			}
			float shift = (float) (0.01F * event.getPartialTick());
			if (flag)
				rieFogColor += shift;
			else
				rieFogColor -= shift;
			rieFogColor = Mth.clamp(rieFogColor, 0F, 1F);
			event.setRed(rieFogColors[0]);
			event.setGreen(rieFogColors[1]);
			event.setBlue(rieFogColors[2]);
		}
	}

	@SubscribeEvent
	public static void fog(ViewportEvent.RenderFog event) {
		boolean flag = shouldApplyFog();
		if ((flag || rieFog < 1F) && event.getCamera().getFluidInCamera() == FogType.NONE && !(event.getCamera().getBlockAtCamera().getBlock() instanceof LiquidBlock)) {
			float f = 30F;
			f = f >= event.getFarPlaneDistance() ? event.getFarPlaneDistance() : Mth.clampedLerp(f, event.getFarPlaneDistance(), rieFog);
			float shift = (float) (0.001F * event.getPartialTick());
			if (flag)
				rieFog -= shift;
			else
				rieFog += shift;
			rieFog = Mth.clamp(rieFog, 0F, 1F);

			if (event.getMode() == FogRenderer.FogMode.FOG_SKY) {
				RenderSystem.setShaderFogStart(0.0F);
				RenderSystem.setShaderFogEnd(f);
			} else {
				RenderSystem.setShaderFogStart(0.0F);
				RenderSystem.setShaderFogEnd(f);
			}
		}
	}


	public static boolean isInRieWeald() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return false;
		if (mc.player.hasEffect(MobEffects.BLINDNESS)) return false;
		if (!mc.level.isRaining() && !mc.level.isThundering()) return false;
		return mc.level.getBiome(mc.player.blockPosition()).is(BiomeRegistry.RIE_WEALD);
	}


	public static boolean shouldApplyFog() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return false;
		if (mc.player.hasEffect(MobEffects.BLINDNESS)) return false;

		BlockPos pos = mc.player.blockPosition();
		int cx = pos.getX() >> 4;
		int cz = pos.getZ() >> 4;
		boolean raining = mc.level.isRaining() || mc.level.isThundering();

		int weather = ClientWeatherChunkData.getChunkWeather(cx, cz);

		if (weather == 3) {
			return raining || ClientWeatherChunkData.hasActiveWeather3(cx, cz);
		}
		if (weather == 1 || weather == 2 || weather == 4) {
			return false;
		}


		return mc.level.getBiome(pos).is(BiomeRegistry.RIE_WEALD) && raining;
	}
}