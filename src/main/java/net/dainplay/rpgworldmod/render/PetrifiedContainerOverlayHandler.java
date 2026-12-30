package net.dainplay.rpgworldmod.render;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
		modid = RPGworldMod.MOD_ID,
		bus = Mod.EventBusSubscriber.Bus.FORGE,
		value = Dist.CLIENT
)
public class PetrifiedContainerOverlayHandler {
	public static final ResourceLocation ICONS = new ResourceLocation(RPGworldMod.MOD_ID, "textures/gui/icons.png");

	@SubscribeEvent
	public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
		Screen screen = event.getScreen();
		if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}

		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(mc.player)) {
			return;
		}

		MobEffectInstance effect = mc.player.getEffect(ModEffects.PETRIFICATION.get());
		if (effect == null) {
			return;
		}

		int level = effect.getAmplifier() + 1;
		int overlaysToRender = Math.min(level, 9);

		AbstractContainerMenu menu = containerScreen.getMenu();
		int leftPos = containerScreen.getGuiLeft();
		int topPos = containerScreen.getGuiTop();
		GuiGraphics graphics = event.getGuiGraphics();
		Inventory playerInventory = mc.player.getInventory();

		for (int i = 0; i < overlaysToRender; i++) {
			int hotbarSlotIndex = 8 - i;
			Slot slot = findHotbarSlot(menu, playerInventory, hotbarSlotIndex);
			if (slot == null) {
				continue;
			}

			int x = leftPos + slot.x;
			int y = topPos + slot.y;

			graphics.blit(
					ICONS,
					x,
					y,
					56,
					47,
					16,
					16
			);
		}
	}

	private static Slot findHotbarSlot(AbstractContainerMenu menu, Inventory inventory, int hotbarIndex) {
		for (Slot slot : menu.slots) {
			if (slot.container == inventory && slot.getSlotIndex() == hotbarIndex) {
				return slot;
			}
		}
		return null;
	}
}