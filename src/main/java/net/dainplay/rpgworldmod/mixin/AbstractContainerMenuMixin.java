package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.core.NonNullList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

	@Shadow
	@Final
	public NonNullList<Slot> slots;

	private static boolean isPetrifiedSlot(Slot slot, Inventory playerInv, int petrifiedCount) {
		if (slot.container != playerInv) return false;
		int idx = slot.getSlotIndex();
		if (idx < 0 || idx > 8) return false;
		return idx >= 9 - petrifiedCount;
	}

	@Inject(method = "moveItemStackTo", at = @At("HEAD"), cancellable = true)
	private void onMoveItemStackToPetrification(ItemStack stack, int startIndex, int endIndex,
												boolean reverseDirection, CallbackInfoReturnable<Boolean> cir) {

		Player player = null;
		for (int idx = startIndex; idx < endIndex; idx++) {
			Slot s = this.slots.get(idx);
			if (s.container instanceof Inventory inv) {
				player = inv.player;
				break;
			}
		}
		if (player == null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) return;

		MobEffectInstance effect = player.getEffect(ModEffects.PETRIFICATION.get());
		if (effect == null) return;

		int level = effect.getAmplifier() + 1;
		int petrifiedCount = Math.min(level, 9);
		if (petrifiedCount <= 0) return;

		Inventory playerInv = player.getInventory();


		boolean hasPetrifiedInRange = false;
		for (int idx = startIndex; idx < endIndex; idx++) {
			if (isPetrifiedSlot(this.slots.get(idx), playerInv, petrifiedCount)) {
				hasPetrifiedInRange = true;
				break;
			}
		}
		if (!hasPetrifiedInRange) return;


		boolean flag = false;
		int i = reverseDirection ? endIndex - 1 : startIndex;

		if (stack.isStackable()) {
			while (!stack.isEmpty() && (reverseDirection ? i >= startIndex : i < endIndex)) {
				Slot slot = this.slots.get(i);
				if (!isPetrifiedSlot(slot, playerInv, petrifiedCount)) {
					ItemStack itemstack = slot.getItem();
					if (!itemstack.isEmpty() && ItemStack.isSameItemSameTags(stack, itemstack)) {
						int j = itemstack.getCount() + stack.getCount();
						int maxSize = Math.min(slot.getMaxStackSize(), stack.getMaxStackSize());
						if (j <= maxSize) {
							stack.setCount(0);
							itemstack.setCount(j);
							slot.setByPlayer(itemstack);
							flag = true;
						} else if (itemstack.getCount() < maxSize) {
							stack.shrink(maxSize - itemstack.getCount());
							itemstack.setCount(maxSize);
							slot.setByPlayer(itemstack);
							flag = true;
						}
					}
				}
				i += reverseDirection ? -1 : 1;
			}
		}

		if (!stack.isEmpty()) {
			i = reverseDirection ? endIndex - 1 : startIndex;
			while (!stack.isEmpty() && (reverseDirection ? i >= startIndex : i < endIndex)) {
				Slot slot1 = this.slots.get(i);
				if (!isPetrifiedSlot(slot1, playerInv, petrifiedCount)) {
					ItemStack itemstack1 = slot1.getItem();
					if (itemstack1.isEmpty() && slot1.mayPlace(stack)) {
						if (stack.getCount() > slot1.getMaxStackSize()) {
							slot1.setByPlayer(stack.split(slot1.getMaxStackSize()));
						} else {
							slot1.setByPlayer(stack.split(stack.getCount()));
						}
						slot1.setChanged();
						flag = true;
					}
				}
				i += reverseDirection ? -1 : 1;
			}
		}

		cir.setReturnValue(flag);
	}
}