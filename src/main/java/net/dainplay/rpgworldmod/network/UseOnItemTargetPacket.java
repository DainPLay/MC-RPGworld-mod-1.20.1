package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.item.custom.BrainCoralStaffItem;
import net.dainplay.rpgworldmod.item.custom.BubbleCoralStaffItem;
import net.dainplay.rpgworldmod.item.custom.FireCoralStaffItem;
import net.dainplay.rpgworldmod.item.custom.TubeCoralStaffItem;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class UseOnItemTargetPacket {
	private final int playerId;
	private final List<Integer> targetIds;

	public UseOnItemTargetPacket(int playerId, List<Integer> targetIds) {
		this.playerId = playerId;
		this.targetIds = targetIds;
	}

	public UseOnItemTargetPacket(FriendlyByteBuf buf) {
		this.playerId = buf.readInt();
		int size = buf.readInt();
		this.targetIds = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			targetIds.add(buf.readInt());
		}
	}

	public static void handle(UseOnItemTargetPacket msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer player = ctx.get().getSender();
			if (player == null) return;

			ItemStack itemInHand = player.getItemInHand(player.getUsedItemHand());


			if (itemInHand.getItem() instanceof FireCoralStaffItem staff) {
				ItemEntity randomItem = getRandomItemInRadius(player, 64.0);
				if (randomItem != null) {
					List<ItemEntity> targets = new ArrayList<>();
					targets.add(randomItem);

					player.stopUsingItem();

					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_STOP.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F
					);

					staff.cast(player, targets, itemInHand);
				}
				return;
			}


			List<ItemEntity> targets = new ArrayList<>();
			for (int id : msg.targetIds) {
				Entity entity = player.level().getEntity(id);
				if (entity instanceof ItemEntity itemEntity) {
					targets.add(itemEntity);
				}
			}
			if (!targets.isEmpty()) {
				if (itemInHand.getItem() instanceof BrainCoralStaffItem
						|| itemInHand.getItem() instanceof TubeCoralStaffItem
						|| itemInHand.getItem() instanceof BubbleCoralStaffItem) {
					player.stopUsingItem();

					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_STOP.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F
					);
					if (itemInHand.getItem() instanceof BrainCoralStaffItem staff)
						staff.cast(player, targets, itemInHand);
					if (itemInHand.getItem() instanceof TubeCoralStaffItem staff)
						staff.cast(player, targets, itemInHand);
					if (itemInHand.getItem() instanceof BubbleCoralStaffItem staff)
						staff.cast(player, targets, itemInHand);
				}
			}
		});
		ctx.get().setPacketHandled(true);
	}

	private static ItemEntity getRandomItemInRadius(ServerPlayer player, double radius) {
		AABB searchBox = player.getBoundingBox().inflate(radius);
		List<ItemEntity> items = player.level().getEntitiesOfClass(ItemEntity.class, searchBox);
		if (items.isEmpty()) return null;
		return items.get(player.getRandom().nextInt(items.size()));
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeInt(playerId);
		buf.writeInt(targetIds.size());
		for (int id : targetIds) {
			buf.writeInt(id);
		}
	}
}