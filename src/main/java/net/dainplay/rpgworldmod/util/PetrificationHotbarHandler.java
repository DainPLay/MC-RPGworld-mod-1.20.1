package net.dainplay.rpgworldmod.util;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
		modid = RPGworldMod.MOD_ID,
		bus = Mod.EventBusSubscriber.Bus.FORGE,
		value = Dist.CLIENT
)
public class PetrificationHotbarHandler {
	private static final Minecraft mc = Minecraft.getInstance();


	private static int getPetrificationLevel(LivingEntity entity) {
		MobEffectInstance effect = entity.getEffect(ModEffects.PETRIFICATION.get());
		if (effect == null) return 0;
		return effect.getAmplifier() + 1;
	}

	private static boolean isSlotPetrified(int slotIndex, int level) {
		if (level <= 0) return false;
		int petrifiedCount = Math.min(level, 9);
		return slotIndex >= 9 - petrifiedCount;
	}

	private static boolean hasNonPetrifiedSlot(int level) {
		return Math.min(level, 9) < 9;
	}

	private static int findNonPetrifiedLeft(int fromSlot, int level) {
		for (int i = fromSlot - 1; i >= 0; i--) {
			if (!isSlotPetrified(i, level)) return i;
		}
		return -1;
	}

	private static int findRightmostNonPetrified(int level) {
		for (int i = 8; i >= 0; i--) {
			if (!isSlotPetrified(i, level)) return i;
		}
		return -1;
	}

	@SubscribeEvent
	public static void onEffectAdded(MobEffectEvent.Added event) {
		if (!event.getEntity().level().isClientSide) return;
		if (event.getEntity() != mc.player) return;
		if (event.getEffectInstance().getEffect() != ModEffects.PETRIFICATION.get()) return;

		int level = event.getEffectInstance().getAmplifier() + 1;
		int selected = mc.player.getInventory().selected;
		if (!isSlotPetrified(selected, level)) return;

		int target = findNonPetrifiedLeft(selected, level);
		if (target >= 0) mc.player.getInventory().selected = target;
	}

	@SubscribeEvent
	public static void onKeyInput(InputEvent.Key event) {
		if (event.getAction() != GLFW.GLFW_PRESS) return;
		if (mc.player == null || mc.screen != null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mc.player)) return;

		int level = getPetrificationLevel(mc.player);
		if (level <= 0) return;

		int pressedKey = event.getKey();
		for (int i = 0; i < 9; i++) {
			if (!isSlotPetrified(i, level)) continue;
			if (mc.options.keyHotbarSlots[i].getKey().getValue() == pressedKey
					&& mc.options.keyHotbarSlots[i].consumeClick()) {
				mc.options.keyHotbarSlots[i].setDown(false);
			}
		}
	}

	@SubscribeEvent
	public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
		if (mc.player == null || mc.screen != null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mc.player)) return;

		int level = getPetrificationLevel(mc.player);
		if (level <= 0) return;

		double delta = event.getScrollDelta();
		if (delta == 0.0) return;

		int current = mc.player.getInventory().selected;
		int direction = delta > 0 ? -1 : 1;
		int target = (current + direction + 9) % 9;

		if (isSlotPetrified(target, level)) {
			if (delta > 0 && current == 0) {
				int rightmost = findRightmostNonPetrified(level);
				if (rightmost >= 0) mc.player.getInventory().selected = rightmost;
			} else if (delta < 0 && current == findRightmostNonPetrified(level)) {
				mc.player.getInventory().selected = 0;
			}
			event.setCanceled(true);
		}
	}


	@SubscribeEvent
	public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event) {
		if (mc.player == null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mc.player)) return;

		int level = getPetrificationLevel(mc.player);


		if (level >= 9) {
			event.setCanceled(true);
			return;
		}


		if (level > 0 && event.isPickBlock()) {
			ItemStack pickItem = getPickBlockTargetItem();
			if (!pickItem.isEmpty()) {
				Inventory inv = mc.player.getInventory();
				int slot = inv.findSlotMatchingItem(pickItem);
				if (slot >= 0 && slot <= 8 && isSlotPetrified(slot, level)) {
					event.setCanceled(true);
				}
			}
		}
	}

	private static ItemStack getPickBlockTargetItem() {
		if (mc.hitResult == null || mc.level == null || mc.player == null) {
			return ItemStack.EMPTY;
		}

		if (mc.hitResult.getType() == HitResult.Type.BLOCK) {
			BlockHitResult bhr = (BlockHitResult) mc.hitResult;
			BlockPos pos = bhr.getBlockPos();
			BlockState state = mc.level.getBlockState(pos);
			if (!state.isAir()) {
				return state.getCloneItemStack(mc.hitResult, mc.level, pos, mc.player);
			}
		} else if (mc.hitResult.getType() == HitResult.Type.ENTITY) {
			EntityHitResult ehr = (EntityHitResult) mc.hitResult;
			ItemStack stack = ehr.getEntity().getPickResult();
			if (stack != null) return stack;
		}
		return ItemStack.EMPTY;
	}


	@SubscribeEvent
	public static void onClientTickPetrified(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.START) return;
		if (mc.player == null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mc.player)) return;

		if (getPetrificationLevel(mc.player) < 9) return;

		if (mc.player.isSprinting()) {
			mc.player.setSprinting(false);
		}
		if (mc.player.isUsingItem()) {
			mc.player.stopUsingItem();
		}
		if (mc.gameMode != null && mc.gameMode.isDestroying()) {
			mc.gameMode.stopDestroyBlock();
		}

		mc.options.keyAttack.setDown(false);
		mc.options.keyUse.setDown(false);
		mc.options.keyPickItem.setDown(false);
	}


	@SubscribeEvent
	public static void onBlockBreak(BlockEvent.BreakEvent event) {
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(event.getPlayer())) return;

		if (getPetrificationLevel(event.getPlayer()) >= 9) {
			event.setCanceled(true);
		}
	}


	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		if (mc.player == null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mc.player)) return;

		int level = getPetrificationLevel(mc.player);
		if (level <= 0 || !hasNonPetrifiedSlot(level)) return;

		int selected = mc.player.getInventory().selected;
		if (!isSlotPetrified(selected, level)) return;

		int target = findNonPetrifiedLeft(selected, level);
		if (target < 0) {
			for (int i = 0; i < 9; i++) {
				if (!isSlotPetrified(i, level)) {
					target = i;
					break;
				}
			}
		}
		if (target >= 0) mc.player.getInventory().selected = target;
	}
}