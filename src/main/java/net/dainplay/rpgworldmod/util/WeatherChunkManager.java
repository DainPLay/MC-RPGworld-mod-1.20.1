package net.dainplay.rpgworldmod.util;

import net.dainplay.rpgworldmod.block.custom.WeatherClockBlock;
import net.dainplay.rpgworldmod.network.ModMessages;
import net.dainplay.rpgworldmod.network.WeatherChunkSyncPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class WeatherChunkManager extends SavedData {
	public static final int CHUNK_RADIUS = 2;
	private static final String DATA_NAME = "weather_chunk_data";
	private final Map<ResourceKey<Level>, Map<BlockPos, ClockInfo>> clocks = new HashMap<>();
	private final Map<ResourceKey<Level>, Map<Long, ChunkWeather>> chunkCache = new HashMap<>();

	private final Map<BlockPos, List<BlockPos>> pendingSyncChanges = new HashMap<>();

	public static WeatherChunkManager get(Level level) {
		if (level.isClientSide) throw new IllegalStateException("WeatherChunkManager is server-side only");
		ServerLevel overworld = ((ServerLevel) level).getServer().getLevel(Level.OVERWORLD);
		if (overworld == null) throw new IllegalStateException("Overworld not found");
		DimensionDataStorage storage = overworld.getDataStorage();
		return storage.computeIfAbsent(WeatherChunkManager::load, WeatherChunkManager::new, DATA_NAME);
	}

	public static WeatherChunkManager load(CompoundTag tag) {
		WeatherChunkManager manager = new WeatherChunkManager();
		CompoundTag dimsTag = tag.getCompound("Dimensions");
		for (String dimKey : dimsTag.getAllKeys()) {
			ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dimKey));
			CompoundTag dimTag = dimsTag.getCompound(dimKey);
			ListTag list = dimTag.getList("Clocks", Tag.TAG_COMPOUND);
			Map<BlockPos, ClockInfo> dimClocks = new HashMap<>();
			for (int i = 0; i < list.size(); i++) {
				CompoundTag clockTag = list.getCompound(i);
				BlockPos pos = BlockPos.of(clockTag.getLong("Pos"));
				ClockInfo info = new ClockInfo(clockTag.getInt("Weather"), clockTag.getBoolean("Active"));
				ListTag chunksTag = clockTag.getList("Chunks", Tag.TAG_LONG);
				for (int j = 0; j < chunksTag.size(); j++) {
					Tag el = chunksTag.get(j);
					if (el.getId() == Tag.TAG_LONG) info.affectedChunks.add(((LongTag) el).getAsLong());
				}
				dimClocks.put(pos, info);
			}
			manager.clocks.put(dimension, dimClocks);
		}
		manager.rebuildAllCaches();
		return manager;
	}

	private static boolean intersects(Set<Long> a, Set<Long> b) {
		Set<Long> small = a.size() <= b.size() ? a : b;
		Set<Long> large = a.size() <= b.size() ? b : a;
		for (Long k : small) if (large.contains(k)) return true;
		return false;
	}

	public static void calculateAffectedChunks(BlockPos pos, Set<Long> out) {
		int cx = pos.getX() >> 4;
		int cz = pos.getZ() >> 4;
		for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++)
			for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++)
				out.add(chunkKey(cx + dx, cz + dz));
	}

	private static long chunkKey(int x, int z) {
		return ((long) x << 32) | (z & 0xFFFFFFFFL);
	}

	public void addClock(BlockPos pos, int weather, boolean active, ResourceKey<Level> dimension) {
		Map<BlockPos, ClockInfo> dimClocks = clocks.computeIfAbsent(dimension, k -> new HashMap<>());
		ClockInfo info = new ClockInfo(weather, active);
		calculateAffectedChunks(pos, info.affectedChunks);
		dimClocks.put(pos, info);
		rebuildCache(dimension);
		setDirty();
	}

	public void removeClock(BlockPos pos, ResourceKey<Level> dimension) {
		pendingSyncChanges.remove(pos);
		Map<BlockPos, ClockInfo> dimClocks = clocks.get(dimension);
		if (dimClocks != null && dimClocks.remove(pos) != null) {
			rebuildCache(dimension);
			setDirty();
		}
	}

	/**
	 * Проверяет, что все сохранённые часы реально существуют в мире, и синхронизирует
	 * их состояние (weather/active) с блоками. Убирает "застрявшие" чанки, которые
	 * остались в SavedData после отката мира, взрыва, /setblock и т.п.
	 */
	public void validateClocks(ServerLevel level) {
		ResourceKey<Level> dimension = level.dimension();
		Map<BlockPos, ClockInfo> dimClocks = clocks.get(dimension);
		if (dimClocks == null || dimClocks.isEmpty()) return;

		boolean changed = false;
		Iterator<Entry<BlockPos, ClockInfo>> iter = dimClocks.entrySet().iterator();
		while (iter.hasNext()) {
			Entry<BlockPos, ClockInfo> entry = iter.next();
			BlockPos pos = entry.getKey();
			if (!level.isLoaded(pos)) continue;
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof WeatherClockBlock)) {
				pendingSyncChanges.remove(pos);
				iter.remove();
				changed = true;
			} else {
				ClockInfo info = entry.getValue();
				int w = state.getValue(WeatherClockBlock.WEATHER);
				boolean a = state.getValue(WeatherClockBlock.ACTIVE);
				if (info.weather != w || info.active != a) {
					info.weather = w;
					info.active = a;
					changed = true;
				}
			}
		}

		if (changed) {
			rebuildCache(dimension);
			setDirty();
			notifyChanged(level);
		}
	}

	public List<BlockPos> syncWeatherFromClock(BlockPos origin, int newWeather,
											   ResourceKey<Level> dimension, ServerLevel level) {
		return syncWeatherFromClock(origin, newWeather, dimension, level, false);
	}

	public List<BlockPos> syncWeatherFromClock(BlockPos origin, int newWeather,
											   ResourceKey<Level> dimension, ServerLevel level,
											   boolean storePending) {
		List<BlockPos> changed = new ArrayList<>();
		Map<BlockPos, ClockInfo> dimClocks = clocks.get(dimension);
		if (dimClocks == null) return changed;

		ClockInfo originInfo = dimClocks.get(origin);
		if (originInfo == null) return changed;

		Set<BlockPos> visited = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		queue.add(origin);
		visited.add(origin);

		while (!queue.isEmpty()) {
			BlockPos current = queue.poll();
			ClockInfo curInfo = dimClocks.get(current);
			if (curInfo == null) continue;

			List<BlockPos> newlyTouched = new ArrayList<>();
			for (Entry<BlockPos, ClockInfo> e : dimClocks.entrySet()) {
				BlockPos otherPos = e.getKey();
				if (visited.contains(otherPos)) continue;
				if (!intersects(curInfo.affectedChunks, e.getValue().affectedChunks)) continue;
				visited.add(otherPos);
				newlyTouched.add(otherPos);
				queue.add(otherPos);
			}

			for (BlockPos p : newlyTouched) {
				ClockInfo info = dimClocks.get(p);
				if (info == null || info.weather == newWeather) continue;
				info.weather = newWeather;
				changed.add(p);
				BlockState state = level.getBlockState(p);
				if (state.getBlock() instanceof WeatherClockBlock
						&& !state.getValue(WeatherClockBlock.BROKEN)) {
					level.setBlock(p, state.setValue(WeatherClockBlock.WEATHER, newWeather), Block.UPDATE_ALL);
				}
			}
		}

		if (!changed.isEmpty()) {
			rebuildCache(dimension);
			setDirty();
			if (storePending) {
				pendingSyncChanges.put(origin.immutable(), List.copyOf(changed));
			}
		}
		return changed;
	}

	public List<BlockPos> takePendingSyncChanges(BlockPos origin) {
		List<BlockPos> result = pendingSyncChanges.remove(origin);
		return result != null ? result : List.of();
	}

	@Nullable
	public ChunkWeather getChunkWeather(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
		Map<Long, ChunkWeather> cache = chunkCache.get(dimension);
		return cache == null ? null : cache.get(chunkKey(chunkX, chunkZ));
	}

	public boolean isChunkManaged(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
		return getChunkWeather(dimension, chunkX, chunkZ) != null;
	}

	public boolean shouldRainInChunk(ResourceKey<Level> dimension, int chunkX, int chunkZ, boolean isRaining) {
		ChunkWeather cw = getChunkWeather(dimension, chunkX, chunkZ);
		if (cw == null || cw.weather != 1) return false;
		if (cw.forceRain) return true;
		return isRaining;
	}

	public boolean isSnowingInChunk(ResourceKey<Level> dimension, int chunkX, int chunkZ, boolean isRaining) {
		ChunkWeather cw = getChunkWeather(dimension, chunkX, chunkZ);
		if (cw == null || cw.weather != 2) return false;
		return cw.forceRain || isRaining;
	}

	public boolean shouldPrecipitateInChunk(ResourceKey<Level> dimension, int chunkX, int chunkZ, boolean isRaining) {
		ChunkWeather cw = getChunkWeather(dimension, chunkX, chunkZ);
		if (cw == null) return false;
		if (cw.weather != 1 && cw.weather != 2) return false;
		if (cw.forceRain) return true;
		return isRaining;
	}

	public boolean blocksPrecipitation(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
		ChunkWeather cw = getChunkWeather(dimension, chunkX, chunkZ);
		return cw != null && (cw.weather == 3 || cw.weather == 4);
	}

	public List<WeatherChunkSyncPacket.Entry> getAllChunks(ResourceKey<Level> dimension) {
		Map<Long, ChunkWeather> cache = chunkCache.get(dimension);
		if (cache == null) return List.of();
		List<WeatherChunkSyncPacket.Entry> out = new ArrayList<>(cache.size());
		for (Entry<Long, ChunkWeather> e : cache.entrySet()) {
			long key = e.getKey();
			ChunkWeather cw = e.getValue();
			out.add(new WeatherChunkSyncPacket.Entry(
					(int) (key >> 32), (int) key,
					cw.weather, cw.forceRain, cw.activeWeather3));
		}
		return out;
	}

	public void notifyChanged(ServerLevel level) {
		ResourceKey<Level> dim = level.dimension();
		List<WeatherChunkSyncPacket.Entry> entries = getAllChunks(dim);
		WeatherChunkSyncPacket packet = new WeatherChunkSyncPacket(
				WeatherChunkSyncPacket.Operation.FULL_SYNC, entries);
		for (ServerPlayer player : level.players()) {
			ModMessages.sendToPlayer(packet, player);
		}
	}

	private void rebuildAllCaches() {
		chunkCache.clear();
		for (ResourceKey<Level> dim : clocks.keySet()) rebuildCache(dim);
	}

	private void rebuildCache(ResourceKey<Level> dimension) {
		Map<Long, ChunkWeather> cache = new HashMap<>();
		Map<BlockPos, ClockInfo> dimClocks = clocks.get(dimension);
		if (dimClocks != null) {
			for (ClockInfo info : dimClocks.values()) {
				boolean forcePrecip = (info.weather == 1 || info.weather == 2) && info.active;
				boolean activeW3 = info.weather == 3 && info.active;
				for (long key : info.affectedChunks) {
					ChunkWeather cw = cache.get(key);
					if (cw == null) {
						cw = new ChunkWeather(info.weather, forcePrecip, info.active, activeW3);
						cache.put(key, cw);
					} else {
						if (info.weather == 3 || info.weather == 4 || cw.weather == 3 || cw.weather == 4) {
							if (cw.weather != 3 && cw.weather != 4) cw.weather = info.weather;
							else if (info.weather == 4 || cw.weather == 4) cw.weather = 4;
							else if (info.weather < cw.weather) cw.weather = info.weather;
						} else if (info.weather < cw.weather) {
							cw.weather = info.weather;
						}
						if (forcePrecip) cw.forceRain = true;
						if (activeW3) cw.activeWeather3 = true;
						cw.active = cw.active || info.active;
					}
				}
			}
		}
		chunkCache.put(dimension, cache);
	}

	@Override
	public @NotNull CompoundTag save(CompoundTag tag) {
		CompoundTag dimsTag = new CompoundTag();
		for (Entry<ResourceKey<Level>, Map<BlockPos, ClockInfo>> dimEntry : clocks.entrySet()) {
			CompoundTag dimTag = new CompoundTag();
			ListTag list = new ListTag();
			for (Entry<BlockPos, ClockInfo> ce : dimEntry.getValue().entrySet()) {
				CompoundTag ct = new CompoundTag();
				ct.putLong("Pos", ce.getKey().asLong());
				ct.putInt("Weather", ce.getValue().weather);
				ct.putBoolean("Active", ce.getValue().active);
				ListTag chunks = new ListTag();
				for (long k : ce.getValue().affectedChunks) chunks.add(LongTag.valueOf(k));
				ct.put("Chunks", chunks);
				list.add(ct);
			}
			dimTag.put("Clocks", list);
			dimsTag.put(dimEntry.getKey().location().toString(), dimTag);
		}
		tag.put("Dimensions", dimsTag);
		return tag;
	}

	public static class ChunkWeather {
		public int weather;
		public boolean forceRain;
		public boolean active;

		public boolean activeWeather3;

		public ChunkWeather(int weather, boolean forceRain, boolean active, boolean activeWeather3) {
			this.weather = weather;
			this.forceRain = forceRain;
			this.active = active;
			this.activeWeather3 = activeWeather3;
		}
	}

	private static class ClockInfo {
		final Set<Long> affectedChunks = new HashSet<>();
		int weather;
		boolean active;

		ClockInfo(int weather, boolean active) {
			this.weather = weather;
			this.active = active;
		}
	}
}