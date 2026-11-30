package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.util.BiomeWeatherContext;
import net.dainplay.rpgworldmod.util.BiomeWeatherContext.Mode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Biome.class, priority = 900)
public class BiomeMixin {

	@Inject(method = "warmEnoughToRain", at = @At("HEAD"), cancellable = true)
	private void rpgworldmod$overrideTemperatureForWeatherClock(BlockPos pos,
																CallbackInfoReturnable<Boolean> cir) {
		Mode m = BiomeWeatherContext.current();
		if (m == Mode.RAIN || m == Mode.CLEAR_HOT) cir.setReturnValue(true);
		else if (m == Mode.SNOW) cir.setReturnValue(false);
	}

	@Inject(method = "hasPrecipitation", at = @At("HEAD"), cancellable = true)
	private void rpgworldmod$overrideHasPrecipitation(CallbackInfoReturnable<Boolean> cir) {
		Mode m = BiomeWeatherContext.current();
		if (m == Mode.RAIN || m == Mode.SNOW) cir.setReturnValue(true);
		else if (m == Mode.CLEAR_HOT) cir.setReturnValue(false);
	}
}