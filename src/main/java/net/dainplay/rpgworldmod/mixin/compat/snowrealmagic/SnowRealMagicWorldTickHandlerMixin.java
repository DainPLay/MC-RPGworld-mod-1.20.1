package net.dainplay.rpgworldmod.mixin.compat.snowrealmagic;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.dainplay.rpgworldmod.util.RainyChunkManager;
import net.dainplay.rpgworldmod.util.WeatherChunkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = snownee.snow.WorldTickHandler.class, priority = 800, remap = false)
public class SnowRealMagicWorldTickHandlerMixin {

    @Unique
    private static ServerLevel rpgworldmod$level;
    @Unique
    private static LevelChunk rpgworldmod$chunk;

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private static void rpgworldmod$begin(ServerLevel level, LevelChunk chunk, CallbackInfo ci) {
        rpgworldmod$level = level;
        rpgworldmod$chunk = chunk;
    }

    @Inject(method = "tick", at = @At("RETURN"), remap = false)
    private static void rpgworldmod$end(ServerLevel level, LevelChunk chunk, CallbackInfo ci) {
        rpgworldmod$level = null;
        rpgworldmod$chunk = null;
    }

    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lsnownee/snow/util/CommonProxy;coldEnoughToSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)Z"
            ),
            remap = false
    )
    private static boolean rpgworldmod$wrapColdEnoughToSnow(LevelReader level, BlockPos pos,
                                                            Holder<Biome> biome,
                                                            Operation<Boolean> original) {
        int w = rpgworldmod$getWeather();
        if (w == 2) return true;              // SNOW
        if (w == 1 || w == 4) return false;   // RAIN / CLEAR_HOT -> melt
        return original.call(level, pos, biome);
    }

    /**
     * Перехватываем ServerLevel.isRaining() внутри doSnow.
     *
     * ВАЖНО:
     *  - @Mixin(remap = false) — потому что WorldTickHandler.doSnow это МОДОВЫЙ метод,
     *    он не обфусцируется ни в dev, ни в prod.
     *  - @At(remap = true) — потому что внутри doSnow вызывается ВАНИЛЬНЫЙ
     *    ServerLevel.isRaining(), который в dev называется isRaining(),
     *    а в production-SRG — m_46471_(). Флаг remap = true на @At заставляет Mixin
     *    ремапить дескриптор под текущее окружение: identity в dev, official->SRG в prod.
     */
    @WrapOperation(
            method = "doSnow",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;isRaining()Z",
                    remap = true
            ),
            remap = false,
            require = 1
    )
    private static boolean rpgworldmod$isRainingServerLevel(ServerLevel level,
                                                            Operation<Boolean> original) {
        return rpgworldmod$decideSnow(original, level);
    }

    @Unique
    private static boolean rpgworldmod$decideSnow(Operation<Boolean> original, Level level) {
        int w = rpgworldmod$getWeather();
        if (w == 2) {
            return rpgworldmod$isActive() || original.call(level);
        }
        if (w == 1 || w == 4) return false;
        return original.call(level);
    }

    /** -1 = чанк не под управлением; 1 = RAIN (rainy-часть); иначе фактическое значение weather. */
    @Unique
    private static int rpgworldmod$getWeather() {
        ServerLevel level = rpgworldmod$level;
        LevelChunk chunk = rpgworldmod$chunk;
        if (level == null || chunk == null) return -1;

        ChunkPos cp = chunk.getPos();
        RainyChunkManager rainy = RainyChunkManager.get(level);
        if (rainy.isRainyChunk(level.dimension(), cp.x, cp.z, level.getGameTime())) return 1;

        WeatherChunkManager weather = WeatherChunkManager.get(level);
        WeatherChunkManager.ChunkWeather cw = weather.getChunkWeather(level.dimension(), cp.x, cp.z);
        return cw == null ? -1 : cw.weather;
    }

    @Unique
    private static boolean rpgworldmod$isActive() {
        ServerLevel level = rpgworldmod$level;
        LevelChunk chunk = rpgworldmod$chunk;
        if (level == null || chunk == null) return false;

        ChunkPos cp = chunk.getPos();
        WeatherChunkManager weather = WeatherChunkManager.get(level);
        WeatherChunkManager.ChunkWeather cw = weather.getChunkWeather(level.dimension(), cp.x, cp.z);
        return cw != null && cw.active;
    }
}