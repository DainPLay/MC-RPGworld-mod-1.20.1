package net.dainplay.rpgworldmod.network;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ClientWeatherChunkData {
    private static final Map<Long, ChunkData> CHUNKS = new HashMap<>();
    private static final int FADE_DURATION = 40;
    private static float rainLevel = 0.0F;
    private static Boolean lastIsRaining = null;

    private ClientWeatherChunkData() {}

    public static void handlePacket(WeatherChunkSyncPacket.Operation op,
                                    List<WeatherChunkSyncPacket.Entry> entries) {
        Level level = Minecraft.getInstance().level;
        long gameTime = level != null ? level.getGameTime() : 0;
        boolean isRaining = level != null && level.isRaining();
        float vanillaLevel = level != null ? level.getRainLevel(1.0F) : 0.0F;

        switch (op) {
            case FULL_SYNC -> {
                Set<Long> newKeys = new HashSet<>();
                for (WeatherChunkSyncPacket.Entry e : entries) {
                    long k = key(e.chunkX, e.chunkZ);
                    newKeys.add(k);
                    ChunkData d = CHUNKS.get(k);
                    if (d == null) {
                        d = new ChunkData();
                        initNewChunk(d, e);
                        CHUNKS.put(k, d);
                        startInitialFadeIfEffective(d, e, level, gameTime, isRaining);
                    }
                    d.pendingRemove = false;
                    applyUpdate(d, e, gameTime, isRaining, vanillaLevel);
                }
                Iterator<Map.Entry<Long, ChunkData>> iter = CHUNKS.entrySet().iterator();
                while (iter.hasNext()) {
                    Map.Entry<Long, ChunkData> en = iter.next();
                    if (newKeys.contains(en.getKey())) continue;
                    ChunkData d = en.getValue();
                    long k = en.getKey();
                    int cx = (int) (k >> 32);
                    int cz = (int) k;
                    beginRemoval(d, gameTime, level, cx, cz, isRaining);
                }
            }
            case ADD -> {
                for (WeatherChunkSyncPacket.Entry e : entries) {
                    long k = key(e.chunkX, e.chunkZ);
                    ChunkData d = CHUNKS.get(k);
                    if (d == null) {
                        d = new ChunkData();
                        initNewChunk(d, e);
                        CHUNKS.put(k, d);
                        startInitialFadeIfEffective(d, e, level, gameTime, isRaining);
                    }
                    d.pendingRemove = false;
                    applyUpdate(d, e, gameTime, isRaining, vanillaLevel);
                }
            }
            case REMOVE -> {
                for (WeatherChunkSyncPacket.Entry e : entries) {
                    long k = key(e.chunkX, e.chunkZ);
                    ChunkData d = CHUNKS.get(k);
                    if (d == null) continue;
                    beginRemoval(d, gameTime, level, e.chunkX, e.chunkZ, isRaining);
                }
            }
        }
    }

    private static void startInitialFadeIfEffective(ChunkData d,
                                                    WeatherChunkSyncPacket.Entry e,
                                                    Level level, long gameTime,
                                                    boolean isRaining) {
        boolean effective = (e.weather == 1 || e.weather == 2) && (e.forceRain || isRaining);
        if (!effective) return;

        Biome.Precipitation vp = vanillaPrecipAt(level, e.chunkX, e.chunkZ);
        if (vp != Biome.Precipitation.NONE) {
            float vanillaSnow = (vp == Biome.Precipitation.SNOW) ? 1f : 0f;
            d.snowFraction = vanillaSnow;
            d.snowStart = vanillaSnow;
            d.snowTarget = vanillaSnow;
            d.snowFading = false;
            d.weight = 0f;
            d.fading = false;
        } else {
            d.startWeightFade(gameTime, true, 0f);
        }
    }

    /**
     * Начинает плавный переход чанка к ванильному состоянию, после чего чанк снимается
     * с управления и ванильная погода продолжается без "щёлчка".
     */
    private static void beginRemoval(ChunkData d, long gameTime, Level level,
                                     int chunkX, int chunkZ, boolean isRaining) {
        if (d.pendingRemove) return;

        Biome.Precipitation vp = isRaining
                ? vanillaPrecipAt(level, chunkX, chunkZ)
                : Biome.Precipitation.NONE;
        boolean vanillaPrecip = vp != Biome.Precipitation.NONE;
        boolean currentlyPrecipitating = (d.weather == 1 || d.weather == 2)
                && (d.forceRain || isRaining);

        d.pendingRemove = true;
        d.forceRain = false;
        d.activeWeather3 = false;

        if (vanillaPrecip) {
            int targetWeather = (vp == Biome.Precipitation.SNOW) ? 2 : 1;
            float targetSnow = (vp == Biome.Precipitation.SNOW) ? 1f : 0f;
            d.weather = targetWeather;

            if (currentlyPrecipitating) {
                // Чанк уже показывает осадки — нужно лишь сменить тип (дождь/снег) при необходимости
                d.weight = 1f;
                d.fading = false;
                if (d.snowFraction != targetSnow) {
                    d.startSnowFade(gameTime, targetSnow);
                } else {
                    d.snowFading = false;
                }
            } else {
                // Чанк блокировал осадки — плавно вводим ванильные осадки
                d.snowFraction = targetSnow;
                d.snowStart = targetSnow;
                d.snowTarget = targetSnow;
                d.snowFading = false;
                d.startWeightFade(gameTime, true, 0f);
            }
        } else {
            if (currentlyPrecipitating) {
                d.startWeightFade(gameTime, false, 1f);
            } else {
                d.weight = 0f;
                d.fading = false;
                d.snowFading = false;
            }
        }
    }

    private static void initNewChunk(ChunkData d, WeatherChunkSyncPacket.Entry e) {
        d.weather = e.weather;
        d.forceRain = e.forceRain;
        d.activeWeather3 = e.activeWeather3;
        d.weight = 0.0f;
        d.startWeight = 0.0f;
        d.targetWeight = 0.0f;
        d.snowFraction = (e.weather == 2) ? 1.0f : 0.0f;
        d.snowStart = d.snowFraction;
        d.snowTarget = d.snowFraction;
        d.pendingRemove = false;
    }

    private static void applyUpdate(ChunkData d, WeatherChunkSyncPacket.Entry e,
                                    long gameTime, boolean isRaining, float vanillaLevel) {
        boolean wasForceRain = d.forceRain;
        int wasWeather = d.weather;
        boolean wasFading = d.fading;
        boolean wasFadeIn = d.fadeIn;
        float prevWeight = d.weight;

        d.forceRain = e.forceRain;
        d.weather = e.weather;
        d.activeWeather3 = e.activeWeather3;

        boolean newEffective = (d.weather == 1 || d.weather == 2) && (d.forceRain || isRaining);
        boolean wasEffective = (wasWeather == 1 || wasWeather == 2) && (wasForceRain || isRaining);
        boolean currentlyVisible = wasEffective || (wasFading && prevWeight > 0.01f);

        // ВАЖНО: синхронизируем snowFraction ВСЕГДА, даже когда чанк не виден.
        // Иначе при переключении weather 1 -> 2 без дождя на клиенте останется snowFraction = 0,
        // и когда дождь начнётся, будет показан дождь вместо снега.
        if (d.weather == 1 || d.weather == 2) {
            float targetSnow = (d.weather == 2) ? 1f : 0f;
            if (!currentlyVisible) {
                d.snowFraction = targetSnow;
                d.snowStart = targetSnow;
                d.snowTarget = targetSnow;
                d.snowFading = false;
            } else if (newEffective) {
                if (d.snowTarget != targetSnow
                        || (!d.snowFading && d.snowFraction != targetSnow)) {
                    d.startSnowFade(gameTime, targetSnow);
                }
            }
            // Иначе: чанк был виден и уходит — оставляем snowFraction как есть,
            // плавное затухание обеспечит weight fade.
        }

        if (wasFading) {
            if (wasFadeIn != newEffective) {
                d.startWeightFade(gameTime, newEffective, prevWeight);
            }
            return;
        }

        if (wasEffective == newEffective) return;

        float baseline;
        if (wasForceRain) baseline = prevWeight;
        else if ((wasWeather == 1 || wasWeather == 2) && isRaining) baseline = vanillaLevel;
        else baseline = prevWeight;
        d.startWeightFade(gameTime, newEffective, baseline);
    }

    public static void tick() {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            if (!CHUNKS.isEmpty()) CHUNKS.clear();
            rainLevel = 0.0F;
            lastIsRaining = null;
            return;
        }
        long gameTime = level.getGameTime();
        boolean isRaining = level.isRaining();
        float vanillaLevel = level.getRainLevel(1.0F);

        boolean rainingChanged = lastIsRaining != null && lastIsRaining != isRaining;
        lastIsRaining = isRaining;

        float totalWeight = 0f;
        Iterator<Map.Entry<Long, ChunkData>> iter = CHUNKS.entrySet().iterator();
        while (iter.hasNext()) {
            ChunkData d = iter.next().getValue();

            if (rainingChanged && !d.forceRain && !d.pendingRemove
                    && (d.weather == 1 || d.weather == 2)) {
                if (!d.fading || d.fadeIn != isRaining) {
                    if (isRaining && !d.snowFading) {
                        float targetSnow = (d.weather == 2) ? 1f : 0f;
                        if (d.snowFraction != targetSnow) {
                            d.snowFraction = targetSnow;
                            d.snowStart = targetSnow;
                            d.snowTarget = targetSnow;
                        }
                    }
                    d.startWeightFade(gameTime, isRaining, vanillaLevel);
                }
            }

            d.tick(gameTime);
            if (d.isExpired()) {
                iter.remove();
                continue;
            }
            totalWeight += d.weight;
        }

        rainLevel = Math.min(1.0F, totalWeight / 25.0F);
    }

    public static int getChunkWeather(int chunkX, int chunkZ) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null || d.pendingRemove) return -1;
        return d.weather;
    }

    public static boolean hasActiveWeather3(int chunkX, int chunkZ) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        return d != null && !d.pendingRemove && d.activeWeather3;
    }

    public static boolean isChunkManaged(int chunkX, int chunkZ) {
        return CHUNKS.containsKey(key(chunkX, chunkZ));
    }

    public static boolean shouldRainInChunk(int chunkX, int chunkZ, boolean isRaining) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null) return false;
        if (d.weather == 2) return false;
        if (d.weather != 1) return false;
        if (d.snowFraction >= 0.999f) return false;
        if (d.fading) return d.weight > 0f;
        if (d.forceRain) return true;
        return isRaining;
    }

    public static boolean isSnowingInChunk(int chunkX, int chunkZ, boolean isRaining) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null) return false;
        if (d.weather != 2) return false;
        if (d.fading) return d.weight > 0f;
        return d.forceRain || isRaining;
    }

    public static boolean shouldPrecipitateInChunk(int chunkX, int chunkZ, boolean isRaining) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null) return false;
        if (d.fading) return d.weight > 0f;
        if (d.weather != 1 && d.weather != 2) return false;
        if (d.forceRain) return true;
        return isRaining;
    }

    public static boolean blocksPrecipitation(int chunkX, int chunkZ) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null) return false;
        // Во время fade-in/fade-out не блокируем — иначе исчезает плавность
        if (d.fading) return false;
        return d.weather == 3 || d.weather == 4;
    }

    public static boolean allowsRainyChunkOverlay(int chunkX, int chunkZ) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null) return true;
        return d.weather == 1;
    }

    public static boolean shouldPrecipitateAtPos(int x, int z, boolean isRaining) {
        ChunkData d = CHUNKS.get(key(x >> 4, z >> 4));
        if (d == null) return false;

        if (d.fading) return hashFloat(x, z, 0) < d.weight;

        if (d.weather == 1 || d.weather == 2) return d.forceRain || isRaining;
        return false;
    }

    public static Biome.Precipitation getPrecipitationType(BlockPos pos, boolean isRaining) {
        int x = pos.getX();
        int z = pos.getZ();
        ChunkData d = CHUNKS.get(key(x >> 4, z >> 4));
        if (d == null) return null;

        if (!d.fading) {
            if (d.weather != 1 && d.weather != 2) return null;
            if (!d.forceRain && !isRaining) return null;
        }

        float nExist = hashFloat(x, z, 0);
        if (d.fading && nExist >= d.weight) return null;

        float nType = hashFloat(x, z, 1);
        return nType < d.snowFraction ? Biome.Precipitation.SNOW : Biome.Precipitation.RAIN;
    }

    public static boolean needsClockRainLevel(int chunkX, int chunkZ) {
        ChunkData d = CHUNKS.get(key(chunkX, chunkZ));
        if (d == null) return false;
        return d.forceRain || d.fading;
    }

    public static float getRainLevel() {
        return rainLevel;
    }

    public static void clear() {
        CHUNKS.clear();
        rainLevel = 0.0F;
        lastIsRaining = null;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    private static float hashFloat(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        h = h ^ (h >>> 16);
        return (h & 0xFFFF) / 65536.0f;
    }

    private static Biome.Precipitation vanillaPrecipAt(Level level, int chunkX, int chunkZ) {
        if (level == null || !level.isRaining()) return Biome.Precipitation.NONE;
        int bx = (chunkX << 4) + 8;
        int bz = (chunkZ << 4) + 8;
        BlockPos pos = new BlockPos(bx, 64, bz);
        Biome biome = level.getBiome(pos).value();
        if (!biome.hasPrecipitation()) return Biome.Precipitation.NONE;
        return biome.getPrecipitationAt(pos);
    }

    private static class ChunkData {
        int weather = 3;
        boolean forceRain = false;
        boolean activeWeather3 = false;
        boolean pendingRemove = false;
        float weight = 0.0f;

        float startWeight = 0.0f;
        float targetWeight = 0.0f;
        long fadeStartTime = -1L;
        boolean fading = false;
        boolean fadeIn = false;

        float snowFraction = 0.0f;
        float snowStart = 0.0f;
        float snowTarget = 0.0f;
        long snowFadeStartTime = -1L;
        boolean snowFading = false;

        void startWeightFade(long gameTime, boolean in, float baseline) {
            this.fadeStartTime = gameTime;
            this.fading = true;
            this.fadeIn = in;
            this.startWeight = Math.max(this.weight, baseline);
            this.weight = this.startWeight;
            this.targetWeight = in ? 1.0f : 0.0f;
        }

        void startSnowFade(long gameTime, float target) {
            this.snowFadeStartTime = gameTime;
            this.snowFading = true;
            this.snowStart = this.snowFraction;
            this.snowTarget = target;
        }

        void tick(long gameTime) {
            if (fading) {
                float progress = (gameTime - fadeStartTime) / (float) FADE_DURATION;
                if (progress >= 1.0f) {
                    weight = targetWeight;
                    fading = false;
                    fadeStartTime = -1L;
                } else {
                    float eased = progress * progress * (3f - 2f * progress);
                    weight = startWeight + (targetWeight - startWeight) * eased;
                }
            } else if (!pendingRemove) {
                weight = forceRain ? 1.0f : 0.0f;
            }

            if (snowFading) {
                float progress = (gameTime - snowFadeStartTime) / (float) FADE_DURATION;
                if (progress >= 1.0f) {
                    snowFraction = snowTarget;
                    snowFading = false;
                    snowFadeStartTime = -1L;
                } else {
                    float eased = progress * progress * (3f - 2f * progress);
                    snowFraction = snowStart + (snowTarget - snowStart) * eased;
                }
            }
        }

        /**
         * Чанк считается "удалённым" только когда завершились все анимации.
         * Значение weight на этот момент уже соответствует ванильному состоянию,
         * поэтому переход из управляемого режима в ванильный происходит бесшовно.
         */
        boolean isExpired() {
            return pendingRemove && !fading && !snowFading;
        }
    }
}