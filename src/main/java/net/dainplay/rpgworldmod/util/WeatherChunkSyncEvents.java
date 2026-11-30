package net.dainplay.rpgworldmod.util;

import net.dainplay.rpgworldmod.network.ModMessages;
import net.dainplay.rpgworldmod.network.WeatherChunkSyncPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class WeatherChunkSyncEvents {

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) sync(player);
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) sync(player);
	}

	private static void sync(ServerPlayer player) {
		if (player.level() instanceof ServerLevel sl && sl.dimension() == Level.OVERWORLD) {
			WeatherChunkManager.get(sl).validateClocks(sl);
		}
		WeatherChunkManager manager = WeatherChunkManager.get(player.level());
		var entries = manager.getAllChunks(player.level().dimension());
		ModMessages.sendToPlayer(new WeatherChunkSyncPacket(
				WeatherChunkSyncPacket.Operation.FULL_SYNC, entries), player);
	}
}