package net.dainplay.rpgworldmod.network;

import net.minecraft.client.Minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientDestroyProgressHandler {

	private static final Map<Integer, Float> PROGRESS = new ConcurrentHashMap<>();
	private static final Map<Integer, Long> LAST_UPDATE = new ConcurrentHashMap<>();


	private static final long TIMEOUT_TICKS = 60L;

	public static void setProgress(int entityId, float progress) {
		if (progress <= 0.0F) {
			PROGRESS.remove(entityId);
			LAST_UPDATE.remove(entityId);
		} else {
			PROGRESS.put(entityId, progress);
			Minecraft mc = Minecraft.getInstance();
			long time = mc.level != null ? mc.level.getGameTime() : 0L;
			LAST_UPDATE.put(entityId, time);
		}
	}

	public static float getProgress(int entityId) {
		Float p = PROGRESS.get(entityId);
		if (p == null) return 0.0F;

		Long last = LAST_UPDATE.get(entityId);
		Minecraft mc = Minecraft.getInstance();
		long time = mc.level != null ? mc.level.getGameTime() : 0L;
		if (last != null && time - last > TIMEOUT_TICKS) {
			PROGRESS.remove(entityId);
			LAST_UPDATE.remove(entityId);
			return 0.0F;
		}
		return p;
	}

	public static void clearAll() {
		PROGRESS.clear();
		LAST_UPDATE.clear();
	}
}