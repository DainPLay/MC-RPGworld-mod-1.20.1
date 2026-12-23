package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.render.AlterationBlockRenderHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class S2CRenderAlterationBlocksPacket {
	private final long castId;
	private final List<BlockPos> positions;

	public S2CRenderAlterationBlocksPacket(long castId, List<BlockPos> positions) {
		this.castId = castId;
		this.positions = positions;
	}

	public S2CRenderAlterationBlocksPacket(FriendlyByteBuf buf) {
		this.castId = buf.readLong();
		int count = buf.readVarInt();
		this.positions = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			this.positions.add(buf.readBlockPos());
		}
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeLong(this.castId);
		buf.writeVarInt(this.positions.size());
		for (BlockPos pos : this.positions) {
			buf.writeBlockPos(pos);
		}
	}

	public void handle(Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() ->
				AlterationBlockRenderHandler.addPositions(this.castId, this.positions));
		ctx.get().setPacketHandled(true);
	}
}