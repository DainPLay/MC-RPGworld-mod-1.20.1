package net.dainplay.rpgworldmod.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


@Mod.EventBusSubscriber
public class WeatherChunkTickHandler {
	private static final int VALIDATION_INTERVAL_TICKS = 100;
	private static int tickCounter = 0;

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		tickCounter++;
		if (tickCounter < VALIDATION_INTERVAL_TICKS) return;
		tickCounter = 0;

		for (ServerLevel level : event.getServer().getAllLevels()) {
			if (level.dimension() != Level.OVERWORLD) continue;
			try {
				WeatherChunkManager.get(level).validateClocks(level);
			} catch (Exception ignored) {
			}
		}
	}
}