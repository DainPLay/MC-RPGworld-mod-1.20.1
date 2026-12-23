package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.item.custom.BottomlessStoneScrollItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SummonCobblestonePacket {
	private final int playerId;
	private final BlockPos targetPos;

	public SummonCobblestonePacket(int playerId, BlockPos targetPos) {
		this.playerId = playerId;
		this.targetPos = targetPos;
	}

	public SummonCobblestonePacket(FriendlyByteBuf buf) {
		this.playerId = buf.readInt();
		this.targetPos = buf.readBlockPos();
	}

	public static void handle(SummonCobblestonePacket msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer player = ctx.get().getSender();
			if (player == null) return;

			ItemStack itemInHand = player.getItemInHand(player.getUsedItemHand());
			if (itemInHand.getItem() instanceof BottomlessStoneScrollItem scroll) {
				if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), itemInHand) > 0) {
					scroll.summonCobblestone(player, itemInHand, msg.targetPos);
				}
			}
		});
		ctx.get().setPacketHandled(true);
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeInt(playerId);
		buf.writeBlockPos(targetPos);
	}
}