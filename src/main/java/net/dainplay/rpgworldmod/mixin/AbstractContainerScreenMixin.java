package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

	private static boolean shouldBlockPetrificationClick(Slot slot, int button, ClickType type) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return false;
		Player player = mc.player;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) return false;

		MobEffectInstance effect = player.getEffect(ModEffects.PETRIFICATION.get());
		if (effect == null) return false;

		int level = effect.getAmplifier() + 1;
		int petrifiedCount = Math.min(level, 9);
		if (petrifiedCount <= 0) return false;

		switch (type) {
			case PICKUP:
			case PICKUP_ALL:
			case CLONE:
			case THROW:
			case QUICK_CRAFT:

				return isPetrifiedHotbarSlot(slot, player, petrifiedCount);
			case SWAP:
				if (button == 40) {

					return isPetrifiedHotbarSlot(slot, player, petrifiedCount);
				} else {


					return isPetrifiedHotbarSlot(slot, player, petrifiedCount)
							|| isPetrifiedHotbarIndex(button, petrifiedCount);
				}
			case QUICK_MOVE:


				return isPetrifiedHotbarSlot(slot, player, petrifiedCount);
		}
		return false;
	}

	private static boolean isPetrifiedHotbarSlot(Slot slot, Player player, int petrifiedCount) {
		if (slot == null) return false;
		if (!(slot.container instanceof Inventory inv)) return false;
		if (inv != player.getInventory()) return false;
		int idx = slot.getSlotIndex();
		if (idx < 0 || idx > 8) return false;
		return idx >= 9 - petrifiedCount;
	}

	private static boolean isPetrifiedHotbarIndex(int index, int petrifiedCount) {
		if (index < 0 || index > 8) return false;
		return index >= 9 - petrifiedCount;
	}

	@Inject(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", shift = At.Shift.BEFORE, opcode = Opcodes.PUTFIELD), cancellable = true)
	private void keyPressedParalysisCheck(int pKeyCode, int pScanCode, int pModifiers, CallbackInfoReturnable<Boolean> info) {
		if (Minecraft.getInstance().player != null && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(Minecraft.getInstance().player) && Minecraft.getInstance().player.getEffect(ModEffects.PARALYSIS.get()) != null) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = "checkHotbarKeyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", shift = At.Shift.BEFORE, opcode = Opcodes.PUTFIELD), cancellable = true)
	private void checkHotbarKeyPressedParalysisCheck(int pKeyCode, int pScanCode, CallbackInfoReturnable<Boolean> info) {
		if (Minecraft.getInstance().player != null && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(Minecraft.getInstance().player) && Minecraft.getInstance().player.getEffect(ModEffects.PARALYSIS.get()) != null) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void slotClickedPetrificationCheck(Slot pSlot, int pSlotId, int pMouseButton, ClickType pType, CallbackInfo ci) {
		if (shouldBlockPetrificationClick(pSlot, pMouseButton, pType)) {
			ci.cancel();
		}
	}
}