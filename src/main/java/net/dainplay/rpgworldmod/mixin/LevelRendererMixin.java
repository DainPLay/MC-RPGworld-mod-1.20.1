package net.dainplay.rpgworldmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.dainplay.rpgworldmod.block.ModBlocks;
import net.dainplay.rpgworldmod.network.ClientAnimateTargetData;
import net.dainplay.rpgworldmod.network.ClientItemTargetData;
import net.dainplay.rpgworldmod.network.ClientRainyChunkData;
import net.dainplay.rpgworldmod.network.ClientStorageTargetData;
import net.dainplay.rpgworldmod.network.ClientWeatherChunkData;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, priority = 900)
public class LevelRendererMixin {
	@Shadow
	private ClientLevel level;
	@Unique
	private BlockPos currentRainCheckPos;

	@WrapOperation(
			method = {"renderSnowAndRain", "tickRain"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
	private float redirectGetRainLevel(ClientLevel level, float partialTick, Operation<Float> original) {
		float originalValue = original.call(level, partialTick);
		float rainy = ClientRainyChunkData.getRainLevel();
		float weather = ClientWeatherChunkData.getRainLevel();

		Player player = Minecraft.getInstance().player;
		if (player != null) {
			BlockPos playerPos = player.blockPosition();
			int pcx = playerPos.getX() >> 4;
			int pcz = playerPos.getZ() >> 4;

			boolean needsOverride = ClientWeatherChunkData.needsClockRainLevel(pcx, pcz)
					|| ClientRainyChunkData.needsRainyOverride(pcx, pcz);

			if (needsOverride) {
				boolean vanillaPrecipHere = false;
				if (level.isRaining()) {
					Biome biome = level.getBiome(playerPos).value();
					Biome.Precipitation precip = biome.getPrecipitationAt(playerPos);
					vanillaPrecipHere = biome.hasPrecipitation() && precip != Biome.Precipitation.NONE;
				}
				if (!vanillaPrecipHere) return Math.max(rainy, weather);
			}
		}


		return Math.max(Math.max(originalValue, rainy), weather);
	}

	@WrapOperation(
			method = "renderSnowAndRain",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"))
	private Holder<Biome> onGetBiome(Level instance, BlockPos blockPos, Operation<Holder<Biome>> original) {
		this.currentRainCheckPos = blockPos.immutable();
		return original.call(instance, blockPos);
	}

	@WrapOperation(
			method = "renderSnowAndRain",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;hasPrecipitation()Z"))
	private boolean redirectHasPrecipitation(Biome biome, Operation<Boolean> original) {
		if (level != null && currentRainCheckPos != null) {


			if (isRainyAtPos(level, currentRainCheckPos)) return true;

			int bx = currentRainCheckPos.getX();
			int bz = currentRainCheckPos.getZ();
			int cx = bx >> 4;
			int cz = bz >> 4;

			if (ClientWeatherChunkData.isChunkManaged(cx, cz)) {
				return ClientWeatherChunkData.shouldPrecipitateAtPos(bx, bz, level.isRaining());
			}

			return level.isRaining() && original.call(biome);
		}
		return original.call(biome);
	}

	@WrapOperation(
			method = "renderSnowAndRain",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
	private Biome.Precipitation redirectGetPrecipitationAt(Biome biome, BlockPos pos, Operation<Biome.Precipitation> original) {
		if (level != null) {

			if (isRainyAtPos(level, pos)) return Biome.Precipitation.RAIN;

			int cx = pos.getX() >> 4;
			int cz = pos.getZ() >> 4;
			if (ClientWeatherChunkData.isChunkManaged(cx, cz)) {
				Biome.Precipitation type = ClientWeatherChunkData.getPrecipitationType(pos, level.isRaining());
				return type != null ? type : Biome.Precipitation.NONE;
			}
			if (!level.isRaining()) return Biome.Precipitation.NONE;
		}
		return original.call(biome, pos);
	}

	@WrapOperation(
			method = "tickRain",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
	private Biome.Precipitation redirectTickRainGetPrecipitationAt(Biome biome, BlockPos pos, Operation<Biome.Precipitation> original) {
		if (level != null) {
			if (isRainyAtPos(level, pos)) return Biome.Precipitation.RAIN;

			int cx = pos.getX() >> 4;
			int cz = pos.getZ() >> 4;
			if (ClientWeatherChunkData.isChunkManaged(cx, cz)) {
				Biome.Precipitation type = ClientWeatherChunkData.getPrecipitationType(pos, level.isRaining());
				return type != null ? type : Biome.Precipitation.NONE;
			}
			if (!level.isRaining()) return Biome.Precipitation.NONE;
		}
		return original.call(biome, pos);
	}

	private boolean isRainyAtPos(ClientLevel level, BlockPos pos) {
		return ClientRainyChunkData.isRainyAtPos(pos.getX(), pos.getZ(), level.getGameTime());
	}

	boolean isAnyAdjacentBlockOfType(Level level, BlockPos pos, Block blockType) {
		return level.getBlockState(pos).is(blockType)
				|| level.getBlockState(pos.south()).is(blockType)
				|| level.getBlockState(pos.north()).is(blockType)
				|| level.getBlockState(pos.east()).is(blockType)
				|| level.getBlockState(pos.west()).is(blockType)
				|| level.getBlockState(pos.above()).is(blockType)
				|| level.getBlockState(pos.below()).is(blockType);
	}

	boolean isAnyAdjacentWater(Level level, BlockPos pos) {
		return level.getBlockState(pos).getFluidState().is(FluidTags.WATER)
				|| level.getBlockState(pos.south()).getFluidState().is(FluidTags.WATER)
				|| level.getBlockState(pos.north()).getFluidState().is(FluidTags.WATER)
				|| level.getBlockState(pos.east()).getFluidState().is(FluidTags.WATER)
				|| level.getBlockState(pos.west()).getFluidState().is(FluidTags.WATER)
				|| level.getBlockState(pos.above()).getFluidState().is(FluidTags.WATER)
				|| level.getBlockState(pos.below()).getFluidState().is(FluidTags.WATER);
	}

	boolean isAnyAdjacentFuelBlock(Level level, BlockPos pos) {
		return isAnyAdjacentBlockOfType(level, pos, ModBlocks.ARBOR_FUEL_BLOCK.get());
	}

	@Inject(method = "levelEvent(ILnet/minecraft/core/BlockPos;I)V", at = @At(value = "HEAD"), cancellable = true)
	private void onLevelEvent(int pType, BlockPos pPos, int pData, CallbackInfo ci) {
		if (pType == 1501 && isAnyAdjacentWater(level, pPos) && isAnyAdjacentFuelBlock(level, pPos)) {
			level.playLocalSound(pPos, RPGSounds.ARBOR_FUEL_EMULSION.get(), SoundSource.BLOCKS, 0.5F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F, false);
			ci.cancel();
		}
	}

	@WrapOperation(
			method = "renderLevel",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/OutlineBufferSource;setColor(IIII)V"
			)
	)
	private void wrapSetColor(OutlineBufferSource instance,
							  int red, int green, int blue, int alpha,
							  Operation<Void> original,
							  @Local Entity renderedEntity) {

		if (renderedEntity == null) {
			original.call(instance, red, green, blue, alpha);
			return;
		}

		boolean isTarget = false;


		Entity animateTarget = ClientAnimateTargetData.get();
		if (animateTarget instanceof LivingEntity livingTarget
				&& ClientAnimateTargetData.isValidTarget(livingTarget)
				&& renderedEntity.getId() == animateTarget.getId()) {
			isTarget = true;
		}


		if (!isTarget && renderedEntity instanceof ItemEntity) {
			ItemEntity singleItem = ClientItemTargetData.get();
			if (singleItem != null && singleItem.getId() == renderedEntity.getId()) {
				isTarget = true;
			}
		}


		if (!isTarget && renderedEntity instanceof ItemEntity itemEntity
				&& ClientItemTargetData.contains(itemEntity)) {
			isTarget = true;
		}


		if (!isTarget && renderedEntity instanceof ContainerEntity) {
			Entity storageTarget = ClientStorageTargetData.getEntityTarget();
			if (storageTarget != null && storageTarget.getId() == renderedEntity.getId()) {
				isTarget = true;
			}
		}

		if (isTarget) {

			original.call(instance, 60, 82, 244, 255);
		} else {

			original.call(instance, red, green, blue, alpha);
		}
	}
}