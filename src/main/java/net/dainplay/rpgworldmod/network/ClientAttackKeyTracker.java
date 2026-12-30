package net.dainplay.rpgworldmod.network;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "rpgworldmod", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientAttackKeyTracker {

	private static boolean lastPressed = false;

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;

		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;

		boolean pressed = mc.options.keyAttack.isDown();
		if (pressed != lastPressed) {
			lastPressed = pressed;
			ModMessages.sendToServer(new AttackKeyStatePacket(pressed));
		}
	}
}