package net.dainplay.rpgworldmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncBottomlessStonePacket {
    private final ItemStack storedTemplate;
    private final long storedCount;

    public SyncBottomlessStonePacket(ItemStack template, long count) {
        this.storedTemplate = template == null ? ItemStack.EMPTY : template;
        this.storedCount = count;
    }

    public SyncBottomlessStonePacket(FriendlyByteBuf buf) {
        this.storedTemplate = buf.readItem();
        this.storedCount = buf.readLong();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeItem(this.storedTemplate);
        buf.writeLong(this.storedCount);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ClientBottomlessStoneData.setData(this.storedTemplate, this.storedCount);
        });
        ctx.setPacketHandled(true);
        return true;
    }
}