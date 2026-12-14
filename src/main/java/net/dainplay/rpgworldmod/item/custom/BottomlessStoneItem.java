package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.data.ModAdvancements;
import net.dainplay.rpgworldmod.network.C2SForceSyncBottomlessStonePacket;
import net.dainplay.rpgworldmod.network.ClientBottomlessStoneData;
import net.dainplay.rpgworldmod.network.ModMessages;
import net.dainplay.rpgworldmod.network.SyncBottomlessStonePacket;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.dainplay.rpgworldmod.util.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BottomlessStoneItem extends Item implements RPGtooltip {

	private static final String DATA_KEY  = "BottomlessStoneData";
	private static final String ITEM_KEY  = "StoredItem";
	private static final String COUNT_KEY = "StoredCount";

	public BottomlessStoneItem(Properties properties) {
		super(properties);
	}

	// ==================== Хранилище ====================

	private static CompoundTag getOrCreateData(Player player) {
		CompoundTag persisted = player.getPersistentData();
		if (!persisted.contains(DATA_KEY, 10)) persisted.put(DATA_KEY, new CompoundTag());
		return persisted.getCompound(DATA_KEY);
	}

	@Nullable
	private static CompoundTag getDataIfExists(Player player) {
		CompoundTag persisted = player.getPersistentData();
		return persisted.contains(DATA_KEY, 10) ? persisted.getCompound(DATA_KEY) : null;
	}

	public static Optional<ItemStack> getStoredTemplate(Player player) {
		CompoundTag data = getDataIfExists(player);
		if (data == null || !data.contains(ITEM_KEY, 10)) return Optional.empty();
		ItemStack stack = ItemStack.of(data.getCompound(ITEM_KEY));
		return stack.isEmpty() ? Optional.empty() : Optional.of(stack);
	}

	public static long getStoredCount(Player player) {
		CompoundTag data = getDataIfExists(player);
		return data == null ? 0L : data.getLong(COUNT_KEY);
	}

	public static boolean canStore(Player player, ItemStack stack) {
		if (stack.isEmpty()) return false;
		if (stack.is(ModTags.Items.BOTTOMLESS_STONE_UNFITTABLE)) return false;
		if (!stack.getItem().canFitInsideContainerItems()) return false;

		Optional<ItemStack> template = getStoredTemplate(player);
		return template.isEmpty() || ItemStack.isSameItemSameTags(template.get(), stack);
	}

	public static boolean canStoreClient(ItemStack stack) {
		if (stack.isEmpty()) return false;
		if (stack.is(ModTags.Items.BOTTOMLESS_STONE_UNFITTABLE)) return false;
		if (!stack.getItem().canFitInsideContainerItems()) return false;

		Optional<ItemStack> template = ClientBottomlessStoneData.getStoredTemplate();
		return template.isEmpty() || ItemStack.isSameItemSameTags(template.get(), stack);
	}

	private static void syncToPlayer(Player player, ItemStack template, long count) {
		if (player instanceof ServerPlayer serverPlayer) {
			ModMessages.sendToPlayer(new SyncBottomlessStonePacket(template, count), serverPlayer);
		}
	}

	public static int addToStorage(Player player, ItemStack incoming) {
		if (!canStore(player, incoming)) return 0;

		CompoundTag data = getOrCreateData(player);

		long newCount;
		ItemStack template;

		if (!data.contains(ITEM_KEY, 10) || data.getLong(COUNT_KEY) <= 0) {
			template = incoming.copyWithCount(1);
			data.put(ITEM_KEY, template.save(new CompoundTag()));
			newCount = incoming.getCount();
		} else {
			ItemStack stored = ItemStack.of(data.getCompound(ITEM_KEY));
			if (!ItemStack.isSameItemSameTags(stored, incoming)) return 0;

			long current = data.getLong(COUNT_KEY);
			newCount = current + incoming.getCount();
			if (newCount < current) return 0;

			template = stored;
		}

		data.putLong(COUNT_KEY, newCount);
		syncToPlayer(player, template, newCount);
		checkFillAdvancement(player, newCount);

		return incoming.getCount();
	}

	public static ItemStack takeFromStorage(Player player, int maxToTake) {
		CompoundTag data = getDataIfExists(player);
		if (data == null || !data.contains(ITEM_KEY, 10)) return ItemStack.EMPTY;

		long count = data.getLong(COUNT_KEY);
		if (count <= 0) { clearStorage(player); return ItemStack.EMPTY; }

		ItemStack template = ItemStack.of(data.getCompound(ITEM_KEY));
		if (template.isEmpty()) { clearStorage(player); return ItemStack.EMPTY; }

		int take = (int) Math.min(Math.min(count, maxToTake), template.getMaxStackSize());
		if (take <= 0) return ItemStack.EMPTY;

		ItemStack result = template.copyWithCount(take);

		long remaining = count - take;
		if (remaining <= 0) clearStorage(player);
		else {
			data.putLong(COUNT_KEY, remaining);
			syncToPlayer(player, template, remaining);
		}

		return result;
	}

	public static void clearStorage(Player player) {
		CompoundTag data = getDataIfExists(player);
		if (data != null) {
			data.remove(ITEM_KEY);
			data.remove(COUNT_KEY);
		}
		syncToPlayer(player, ItemStack.EMPTY, 0);
	}

	public static void forceSetStorage(Player player, ItemStack template, long count) {
		CompoundTag data = getOrCreateData(player);
		if (template.isEmpty() || count <= 0) {
			data.remove(ITEM_KEY);
			data.remove(COUNT_KEY);
		} else {
			data.put(ITEM_KEY, template.save(new CompoundTag()));
			data.putLong(COUNT_KEY, count);
			checkFillAdvancement(player, count);
		}
		syncToPlayer(player, template, count);
	}

	private static void checkFillAdvancement(Player player, long count) {
		if (count >= 9001 && player instanceof ServerPlayer serverPlayer) {
			ModAdvancements.FILL_BOTTOMLESS_STONE_TRIGGER.trigger(serverPlayer);
		}
	}

	// ==================== Звуки ====================

	private void playRemoveSound(Player player) {
		player.playSound(RPGSounds.BOTTOMLESS_STONE_EXTRACT.get(), 0.8F,
				0.8F + player.level().getRandom().nextFloat() * 0.4F);
	}

	private void playInsertSound(Player player) {
		player.playSound(RPGSounds.BOTTOMLESS_STONE_INSERT.get(), 0.8F,
				0.8F + player.level().getRandom().nextFloat() * 0.4F);
	}

	// ==================== Предсказание (только клиент, creative) ====================

	private void predictTakeFromSlot(Slot slot) {
		long count = ClientBottomlessStoneData.getStoredCount();
		ItemStack template = ClientBottomlessStoneData.getStoredTemplate().orElse(ItemStack.EMPTY);
		if (template.isEmpty() || count <= 0) return;

		int toTake = (int) Math.min(Math.min(count, 64), template.getMaxStackSize());
		if (toTake <= 0) return;

		ItemStack taken = template.copyWithCount(toTake);
		slot.set(taken);

		long remaining = count - toTake;
		if (remaining <= 0) {
			ClientBottomlessStoneData.clear();
			ModMessages.sendToServer(new C2SForceSyncBottomlessStonePacket(ItemStack.EMPTY, 0));
		} else {
			ClientBottomlessStoneData.setData(template, remaining);
			ModMessages.sendToServer(new C2SForceSyncBottomlessStonePacket(template, remaining));
		}
	}

	private void predictInsertIntoSlot(Slot slot, ItemStack slotItem) {
		long newCount = ClientBottomlessStoneData.getStoredCount() + slotItem.getCount();
		ItemStack template = slotItem.copyWithCount(1);
		ClientBottomlessStoneData.setData(template, newCount);
		slot.set(ItemStack.EMPTY);
		ModMessages.sendToServer(new C2SForceSyncBottomlessStonePacket(template, newCount));
	}

	private void predictTakeToCursor(SlotAccess access) {
		long count = ClientBottomlessStoneData.getStoredCount();
		ItemStack template = ClientBottomlessStoneData.getStoredTemplate().orElse(ItemStack.EMPTY);
		if (template.isEmpty() || count <= 0) return;

		int toTake = (int) Math.min(Math.min(count, 64), template.getMaxStackSize());
		if (toTake <= 0) return;

		ItemStack taken = template.copyWithCount(toTake);
		access.set(taken);

		long remaining = count - toTake;
		if (remaining <= 0) {
			ClientBottomlessStoneData.clear();
			ModMessages.sendToServer(new C2SForceSyncBottomlessStonePacket(ItemStack.EMPTY, 0));
		} else {
			ClientBottomlessStoneData.setData(template, remaining);
			ModMessages.sendToServer(new C2SForceSyncBottomlessStonePacket(template, remaining));
		}
	}

	private void predictInsertFromCursor(ItemStack other) {
		long newCount = ClientBottomlessStoneData.getStoredCount() + other.getCount();
		ItemStack template = other.copyWithCount(1);
		ClientBottomlessStoneData.setData(template, newCount);
		other.shrink(other.getCount());
		ModMessages.sendToServer(new C2SForceSyncBottomlessStonePacket(template, newCount));
	}

	// ==================== Взаимодействие ====================

	@Override
	public boolean overrideStackedOnOther(ItemStack stoneStack, Slot slot, ClickAction action, Player player) {
		if (action != ClickAction.SECONDARY) return false;
		if (stoneStack.getCount() != 1) return false;

		// --- Клиентская сторона ---
		if (player.level().isClientSide) {
			ItemStack slotItem = slot.getItem();

			if (slotItem.isEmpty()) {
				if (ClientBottomlessStoneData.getStoredCount() > 0) {
					playRemoveSound(player);
					if (player.isCreative()) {
						predictTakeFromSlot(slot);
					}
				}
			} else if (canStoreClient(slotItem)) {
				playInsertSound(player);
				if (player.isCreative()) {
					predictInsertIntoSlot(slot, slotItem);
				}
			}
			return true;
		}

		// --- Серверная сторона ---
		// В креативе клиент уже сделал предсказание и отправил force-sync.
		// Сервер НЕ должен повторно выполнять логику, иначе возникает двойная обработка
		// (например, 2 -> 1 от force-sync, затем 1 -> 0 от этой ветки).
		if (player.isCreative()) {
			return true;
		}

		ItemStack slotItem = slot.getItem();

		if (slotItem.isEmpty()) {
			ItemStack taken = takeFromStorage(player, 64);
			if (!taken.isEmpty()) {
				ItemStack notInserted = slot.safeInsert(taken);
				if (!notInserted.isEmpty()) addToStorage(player, notInserted);
			}
			return true;
		}

		if (!canStore(player, slotItem)) return true;

		int count = slotItem.getCount();
		ItemStack toAdd = slot.safeTake(count, count, player);
		if (toAdd.isEmpty()) return true;

		int added = addToStorage(player, toAdd);
		if (added < toAdd.getCount()) {
			ItemStack leftover = toAdd.copy();
			leftover.shrink(added);
			ItemStack notInserted = slot.safeInsert(leftover);
			if (!notInserted.isEmpty()) player.drop(notInserted, false);
		}
		return true;
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack stoneStack, ItemStack other, Slot slot,
											ClickAction action, Player player, SlotAccess access) {
		if (action != ClickAction.SECONDARY) return false;
		if (stoneStack.getCount() != 1) return false;
		if (!slot.allowModification(player)) return false;

		// --- Клиентская сторона ---
		if (player.level().isClientSide) {
			if (other.isEmpty()) {
				if (ClientBottomlessStoneData.getStoredCount() > 0) {
					playRemoveSound(player);
					if (player.isCreative()) {
						predictTakeToCursor(access);
					}
				}
			} else if (canStoreClient(other)) {
				playInsertSound(player);
				if (player.isCreative()) {
					predictInsertFromCursor(other);
				}
			}
			return true;
		}

		// --- Серверная сторона ---
		// Та же защита от двойной обработки в креативе.
		if (player.isCreative()) {
			return true;
		}

		if (other.isEmpty()) {
			ItemStack taken = takeFromStorage(player, 64);
			if (!taken.isEmpty()) {
				access.set(taken);
			}
			return true;
		}

		if (!canStore(player, other)) return true;

		int added = addToStorage(player, other);
		if (added > 0) {
			other.shrink(added);
		}
		return true;
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}

	// ==================== Делегирование тултипа ====================

	@Override
	public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
				ClientRPGtooltipHandler.appendHoverText(pStack, pLevel, pTooltip, pFlag, this));
	}

	// ==================== RPGtooltip ====================

	@Override
	public boolean hasControls(ItemStack item) {
		return true;
	}

	@Override
	public MutableComponent getDisplayControls(ItemStack item) {
		return Component.empty();
	}

	@Override
	public boolean hasGuides(ItemStack item) {
		return true;
	}

	@Override
	public String getFirstPredicate(ItemStack item) {
		String key = DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () ->
				Minecraft.getInstance().options.keyUse.getKey().getDisplayName().getString());
		return key != null ? key : "";
	}

	@Override
	public int textLength(ItemStack item) {
		return 40;
	}

	@Override
	public List<Component> getLeadingLines(ItemStack stack) {
		return DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> {
			List<Component> result = new ArrayList<>();

			ItemStack stored = ClientBottomlessStoneData.getStoredTemplate().orElse(ItemStack.EMPTY);
			long count = ClientBottomlessStoneData.getStoredCount();

			if (stored.isEmpty() || count <= 0) {
				Minecraft mc = Minecraft.getInstance();
				if (mc.player != null) {
					var server = mc.getSingleplayerServer();
					if (server != null) {
						var serverPlayer = server.getPlayerList().getPlayer(mc.player.getUUID());
						if (serverPlayer != null) {
							CompoundTag data = getDataIfExists(serverPlayer);
							if (data != null && data.contains(ITEM_KEY, 10)) {
								stored = ItemStack.of(data.getCompound(ITEM_KEY));
								count = data.getLong(COUNT_KEY);
							}
						}
					}
				}
			}

			if (stored.isEmpty() || count <= 0) {
				result.add(Component.translatable("item.rpgworldmod.bottomlessstone.empty")
						.withStyle(ChatFormatting.GRAY));
				return result;
			}

			MutableComponent nameWrapper = Component.empty().append(stored.getHoverName());
			ChatFormatting cf = stored.getRarity().color;
			int color;
			if (cf.getColor() != null) color = cf.getColor();
			else color = 0xFFFFFF;
			nameWrapper.withStyle(style -> style.withColor(color));

			MutableComponent line = Component.translatable("item.rpgworldmod.bottomlessstone.stored")
					.withStyle(ChatFormatting.WHITE);
			line.append(Component.literal(" "));
			line.append(nameWrapper);
			line.append(Component.literal(" ×" + count).withStyle(ChatFormatting.GRAY));

			result.add(line);
			return result;
		});
	}
}