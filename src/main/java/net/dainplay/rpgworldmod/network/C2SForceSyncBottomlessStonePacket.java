package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.item.custom.BottomlessStoneItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SForceSyncBottomlessStonePacket {
    private final ItemStack template;
    private final long count;

    public C2SForceSyncBottomlessStonePacket(ItemStack template, long count) {
        this.template = template == null ? ItemStack.EMPTY : template;
        this.count = count;
    }

    public C2SForceSyncBottomlessStonePacket(FriendlyByteBuf buf) {
        this.template = buf.readItem();
        this.count = buf.readLong();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeItem(this.template);
        buf.writeLong(this.count);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                BottomlessStoneItem.forceSetStorage(player, this.template, this.count);
            }
        });
        ctx.setPacketHandled(true);
        return true;
    }
}