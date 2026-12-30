package net.dainplay.rpgworldmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class EntityDestroyProgressSyncPacket {
	private final int entityId;
	private final float progress;

	public EntityDestroyProgressSyncPacket(int entityId, float progress) {
		this.entityId = entityId;
		this.progress = progress;
	}

	public EntityDestroyProgressSyncPacket(FriendlyByteBuf buf) {
		this.entityId = buf.readInt();
		this.progress = buf.readFloat();
	}

	public static void handle(EntityDestroyProgressSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ClientDestroyProgressHandler.setProgress(msg.entityId, msg.progress);
		});
		ctx.get().setPacketHandled(true);
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeInt(entityId);
		buf.writeFloat(progress);
	}
}