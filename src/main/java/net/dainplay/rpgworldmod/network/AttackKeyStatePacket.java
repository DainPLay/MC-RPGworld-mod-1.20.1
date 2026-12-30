package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.util.AttackKeyStateHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AttackKeyStatePacket {
	private final boolean pressed;

	public AttackKeyStatePacket(boolean pressed) {
		this.pressed = pressed;
	}

	public AttackKeyStatePacket(FriendlyByteBuf buf) {
		this.pressed = buf.readBoolean();
	}

	public static void handle(AttackKeyStatePacket msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) {
				AttackKeyStateHandler.setAttackKeyPressed(player.getUUID(), msg.pressed);
			}
		});
		ctx.get().setPacketHandled(true);
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeBoolean(pressed);
	}
}