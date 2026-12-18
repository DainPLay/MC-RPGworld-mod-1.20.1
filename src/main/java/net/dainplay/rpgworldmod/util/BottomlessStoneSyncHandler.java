package net.dainplay.rpgworldmod.util;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.item.custom.BottomlessStoneItem;
import net.dainplay.rpgworldmod.network.ModMessages;
import net.dainplay.rpgworldmod.network.SyncBottomlessStonePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RPGworldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BottomlessStoneSyncHandler {

	private static final String DATA_KEY = "BottomlessStoneData";

	@SubscribeEvent
	public static void onPlayerClone(PlayerEvent.Clone event) {
		if (event.getEntity().level().isClientSide()) return;

		CompoundTag oldData = event.getOriginal().getPersistentData();
		if (!oldData.contains(DATA_KEY, 10)) return;

		CompoundTag newData = event.getEntity().getPersistentData();
		newData.put(DATA_KEY, oldData.getCompound(DATA_KEY).copy());
	}

	@SubscribeEvent
	public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer serverPlayer) {
			syncToPlayer(serverPlayer);
		}
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer serverPlayer) {
			syncToPlayer(serverPlayer);
		}
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer serverPlayer) {
			syncToPlayer(serverPlayer);
		}
	}


	@SubscribeEvent
	public static void onItemPickup(EntityItemPickupEvent event) {
		Player player = event.getEntity();
		if (!(player instanceof ServerPlayer serverPlayer)) return;


		if (!hasBottomlessStone(serverPlayer)) return;


		if (BottomlessStoneItem.getStoredCount(serverPlayer) <= 0) return;

		ItemEntity itemEntity = event.getItem();
		ItemStack stack = itemEntity.getItem();
		if (stack.isEmpty()) return;


		if (!BottomlessStoneItem.canStore(serverPlayer, stack)) return;


		ItemStack originalStack = stack.copy();
		Item originalItem = originalStack.getItem();
		int totalPicked = 0;


		int addedToStone = BottomlessStoneItem.addToStorage(serverPlayer, stack);
		if (addedToStone > 0) {
			stack.shrink(addedToStone);
			totalPicked += addedToStone;
		}


		if (!stack.isEmpty()) {
			ItemStack inventoryCopy = stack.copy();
			serverPlayer.getInventory().add(inventoryCopy);
			int addedToInventory = stack.getCount() - inventoryCopy.getCount();
			if (addedToInventory > 0) {
				stack.shrink(addedToInventory);
				totalPicked += addedToInventory;
			}
		}

		if (totalPicked <= 0) return;


		ItemStack pickedUpForEvent = originalStack.copyWithCount(totalPicked);
		ForgeEventFactory.firePlayerItemPickupEvent(serverPlayer, itemEntity, pickedUpForEvent);
		serverPlayer.take(itemEntity, totalPicked);
		serverPlayer.awardStat(Stats.ITEM_PICKED_UP.get(originalItem), totalPicked);
		serverPlayer.onItemPickup(itemEntity);


		if (stack.isEmpty()) {
			itemEntity.discard();
		}


		event.setCanceled(true);
	}

	private static boolean hasBottomlessStone(Player player) {
		for (ItemStack stack : player.getInventory().items) {
			if (stack.getItem() instanceof BottomlessStoneItem) return true;
		}
		return player.getOffhandItem().getItem() instanceof BottomlessStoneItem;
	}

	private static void syncToPlayer(ServerPlayer player) {
		ItemStack template = BottomlessStoneItem.getStoredTemplate(player).orElse(ItemStack.EMPTY);
		long count = BottomlessStoneItem.getStoredCount(player);
		ModMessages.sendToPlayer(new SyncBottomlessStonePacket(template, count), player);
	}
}