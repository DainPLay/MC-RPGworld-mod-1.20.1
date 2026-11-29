package net.dainplay.rpgworldmod.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClientRainyChunkData {
	private static final Map<Long, ChunkRainData> RAINY_CHUNKS = new HashMap<>();
	private static final int FADE_DURATION = 40;
	private static float rainLevel = 0.0F;

	
	public static boolean isRainyChunk(int chunkX, int chunkZ, long gameTime) {
		ChunkRainData data = RAINY_CHUNKS.get(getChunkKey(chunkX, chunkZ));
		return data != null && data.weight > 0;
	}

	
	public static boolean isRainyAtPos(int x, int z, long gameTime) {
		ChunkRainData data = RAINY_CHUNKS.get(getChunkKey(x >> 4, z >> 4));
		if (data == null) return false;
		if (data.fading) return hashFloat(x, z) < data.weight;
		return data.weight > 0;
	}

	public static boolean needsRainyOverride(int chunkX, int chunkZ) {
		ChunkRainData data = RAINY_CHUNKS.get(getChunkKey(chunkX, chunkZ));
		if (data == null) return false;
		return data.fading;
	}

	public static float getRainLevel() {
		return rainLevel;
	}

	public static void tick() {
		Level level = Minecraft.getInstance().level;
		if (level == null) {
			if (!RAINY_CHUNKS.isEmpty()) {
				RAINY_CHUNKS.clear();
				rainLevel = 0;
			}
			return;
		}
		long gameTime = level.getGameTime();

		Iterator<Map.Entry<Long, ChunkRainData>> iter = RAINY_CHUNKS.entrySet().iterator();
		float totalWeight = 0;
		while (iter.hasNext()) {
			Map.Entry<Long, ChunkRainData> entry = iter.next();
			ChunkRainData data = entry.getValue();
			data.tick(gameTime);
			if (data.isExpired()) {
				iter.remove();
			} else {
				totalWeight += data.weight;
			}
		}

		
		
		rainLevel = Math.min(1.0F, totalWeight / 25.0F);
	}

	private static long getChunkKey(int chunkX, int chunkZ) {
		return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
	}

	public static void handlePacket(RainyChunkSyncPacket.Operation op,
									List<RainyChunkSyncPacket.Entry> entries) {
		Level level = Minecraft.getInstance().level;
		long gameTime = level != null ? level.getGameTime() : 0;

		switch (op) {
			case FULL_SYNC: {
				Set<Long> newKeys = new HashSet<>();
				for (RainyChunkSyncPacket.Entry e : entries) {
					long key = getChunkKey(e.chunkX, e.chunkZ);
					newKeys.add(key);
					ChunkRainData data = RAINY_CHUNKS.get(key);
					if (data == null) {
						data = new ChunkRainData(e.expiryTime);
						data.startFade(gameTime, true);
						RAINY_CHUNKS.put(key, data);
					} else {
						applyAdd(data, e, gameTime);
					}
				}
				
				Iterator<Map.Entry<Long, ChunkRainData>> iter = RAINY_CHUNKS.entrySet().iterator();
				while (iter.hasNext()) {
					Map.Entry<Long, ChunkRainData> en = iter.next();
					if (newKeys.contains(en.getKey())) continue;
					ChunkRainData d = en.getValue();
					if (d.fading && !d.fadeIn) continue; 
					if (level != null) {
						d.startFade(gameTime, false);
					} else {
						iter.remove();
					}
				}
				break;
			}
			case ADD: {
				for (RainyChunkSyncPacket.Entry e : entries) {
					long key = getChunkKey(e.chunkX, e.chunkZ);
					ChunkRainData data = RAINY_CHUNKS.get(key);
					if (data == null) {
						data = new ChunkRainData(e.expiryTime);
						data.startFade(gameTime, true);
						RAINY_CHUNKS.put(key, data);
					} else {
						applyAdd(data, e, gameTime);
					}
				}
				break;
			}
			case REMOVE: {
				for (RainyChunkSyncPacket.Entry e : entries) {
					long key = getChunkKey(e.chunkX, e.chunkZ);
					ChunkRainData data = RAINY_CHUNKS.get(key);
					if (data == null) continue;
					if (level == null) {
						RAINY_CHUNKS.remove(key);
						continue;
					}
					
					if (!data.fading || data.fadeIn) {
						data.startFade(gameTime, false);
					}
				}
				break;
			}
		}
	}

	private static void applyAdd(ChunkRainData d, RainyChunkSyncPacket.Entry e, long gameTime) {
		d.expiryTime = e.expiryTime;
		if (d.fading) {
			if (!d.fadeIn) {
				
				d.startFade(gameTime, true);
			}
			
		} else if (d.weight < 1.0f) {
			
			d.startFade(gameTime, true);
		}
		
	}

	public static void clear() {
		RAINY_CHUNKS.clear();
		rainLevel = 0;
	}

	
	private static float hashFloat(int x, int z) {
		int h = x * 374761393 + z * 668265263 + 1274126177; 
		h = (h ^ (h >>> 13)) * 1274126177;
		h = h ^ (h >>> 16);
		return (h & 0xFFFF) / 65536.0f;
	}

	private static class ChunkRainData {
		long expiryTime;
		float weight;
		float startWeight;
		float targetWeight;
		long fadeStartTime;
		boolean fading;
		boolean fadeIn;

		ChunkRainData(long expiryTime) {
			this.expiryTime = expiryTime;
			this.weight = 0.0f;
			this.startWeight = 0.0f;
			this.targetWeight = 0.0f;
			this.fadeStartTime = -1;
			this.fading = false;
			this.fadeIn = false;
		}

		void startFade(long gameTime, boolean in) {
			this.fadeStartTime = gameTime;
			this.fading = true;
			this.fadeIn = in;
			this.startWeight = this.weight;
			this.targetWeight = in ? 1.0f : 0.0f;
		}

		void tick(long gameTime) {
			if (fading) {
				float progress = (gameTime - fadeStartTime) / (float) FADE_DURATION;
				if (progress >= 1.0f) {
					weight = targetWeight;
					fading = false;
					fadeStartTime = -1;
				} else {
					
					float eased = progress * progress * (3f - 2f * progress);
					weight = startWeight + (targetWeight - startWeight) * eased;
				}
			} else if (weight > 0 && gameTime > expiryTime) {
				startFade(gameTime, false);
			}
		}

		boolean isExpired() {
			return !fading && weight <= 0;
		}
	}
}