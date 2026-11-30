package net.dainplay.rpgworldmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dainplay.rpgworldmod.util.BiomeWeatherContext;
import net.dainplay.rpgworldmod.util.BiomeWeatherContext.Mode;
import net.dainplay.rpgworldmod.util.RainyChunkManager;
import net.dainplay.rpgworldmod.util.WeatherChunkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Supplier;

@Mixin(value = ServerLevel.class, priority = 900)
public class ServerLevelMixin {

	@ModifyVariable(method = "tickChunk", at = @At("STORE"), ordinal = 0)
	private boolean rpgworldmod$overrideChunkPrecipitationFlag(boolean original,
															   LevelChunk chunk,
															   int randomTickSpeed) {
		ServerLevel self = (ServerLevel) (Object) this;
		ChunkPos cp = chunk.getPos();


		RainyChunkManager rainy = RainyChunkManager.get(self);
		if (rainy.isRainyChunk(self.dimension(), cp.x, cp.z, self.getGameTime())) return true;

		WeatherChunkManager mgr = WeatherChunkManager.get(self);
		WeatherChunkManager.ChunkWeather cw = mgr.getChunkWeather(self.dimension(), cp.x, cp.z);

		if (cw != null && (cw.weather == 3 || cw.weather == 4)) return false;
		if (original) return true;
		return mgr.shouldPrecipitateInChunk(self.dimension(), cp.x, cp.z, false);
	}

	@WrapOperation(method = "tickChunk",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/level/biome/Biome;shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
	private boolean rpgworldmod$wrapShouldFreeze(Biome biome, LevelReader lvl, BlockPos pos,
												 Operation<Boolean> original,
												 LevelChunk chunk, int randomTickSpeed) {
		return rpgworldmod$withWeatherContext(chunk, () -> original.call(biome, lvl, pos));
	}

	@WrapOperation(method = "tickChunk",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
	private boolean rpgworldmod$wrapShouldSnow(Biome biome, LevelReader lvl, BlockPos pos,
											   Operation<Boolean> original,
											   LevelChunk chunk, int randomTickSpeed) {
		return rpgworldmod$withWeatherContext(chunk, () -> original.call(biome, lvl, pos));
	}

	@WrapOperation(method = "tickChunk",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
	private Biome.Precipitation rpgworldmod$wrapGetPrecipitation(Biome biome, BlockPos pos,
																 Operation<Biome.Precipitation> original,
																 LevelChunk chunk, int randomTickSpeed) {
		return rpgworldmod$withWeatherContext(chunk, () -> original.call(biome, pos));
	}

	private <T> T rpgworldmod$withWeatherContext(LevelChunk chunk, Supplier<T> action) {
		ServerLevel self = (ServerLevel) (Object) this;
		ChunkPos cp = chunk.getPos();


		RainyChunkManager rainy = RainyChunkManager.get(self);
		if (rainy.isRainyChunk(self.dimension(), cp.x, cp.z, self.getGameTime())) {
			BiomeWeatherContext.push(Mode.RAIN);
			try {
				return action.get();
			} finally {
				BiomeWeatherContext.pop();
			}
		}

		WeatherChunkManager mgr = WeatherChunkManager.get(self);
		WeatherChunkManager.ChunkWeather cw = mgr.getChunkWeather(self.dimension(), cp.x, cp.z);

		if (cw == null) return action.get();

		if (cw.weather == 1 || cw.weather == 2) {
			if (!mgr.shouldPrecipitateInChunk(self.dimension(), cp.x, cp.z, self.isRaining())) {
				return action.get();
			}
			Mode mode = (cw.weather == 1) ? Mode.RAIN : Mode.SNOW;
			BiomeWeatherContext.push(mode);
			try {
				return action.get();
			} finally {
				BiomeWeatherContext.pop();
			}
		}


		if (cw.weather == 4 && cw.active) {
			BiomeWeatherContext.push(Mode.CLEAR_HOT);
			try {
				return action.get();
			} finally {
				BiomeWeatherContext.pop();
			}
		}

		return action.get();
	}
}