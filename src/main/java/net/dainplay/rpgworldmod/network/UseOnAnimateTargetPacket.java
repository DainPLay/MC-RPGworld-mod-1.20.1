package net.dainplay.rpgworldmod.network;

import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.item.custom.BottomlessStoneScrollItem;
import net.dainplay.rpgworldmod.item.custom.EmberScrollItem;
import net.dainplay.rpgworldmod.item.custom.EnderEyeScrollItem;
import net.dainplay.rpgworldmod.item.custom.HeartOfTheSeaScrollItem;
import net.dainplay.rpgworldmod.item.custom.LivingWoodStaffItem;
import net.dainplay.rpgworldmod.item.custom.PillagerScrollItem;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class UseOnAnimateTargetPacket {
	private final int playerId;
	private final int targetId;

	private final int data;

	@Nullable
	private final Vec3 position;

	public UseOnAnimateTargetPacket(int playerId, int targetId) {
		this(playerId, targetId, 0, null);
	}

	public UseOnAnimateTargetPacket(int playerId, int targetId, int data) {
		this(playerId, targetId, data, null);
	}

	public UseOnAnimateTargetPacket(int playerId, int targetId, Vec3 position) {
		this(playerId, targetId, 0, position);
	}

	public UseOnAnimateTargetPacket(int playerId, int targetId, int data, @Nullable Vec3 position) {
		this.playerId = playerId;
		this.targetId = targetId;
		this.data = data;
		this.position = position;
	}

	public UseOnAnimateTargetPacket(FriendlyByteBuf buf) {
		this.playerId = buf.readInt();
		this.targetId = buf.readInt();
		this.data = buf.readInt();
		boolean hasPos = buf.readBoolean();
		this.position = hasPos ? new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()) : null;
	}

	public static void handle(UseOnAnimateTargetPacket msg, Supplier<NetworkEvent.Context> ctx) {
		ctx.get().enqueueWork(() -> {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) {
				var itemInHand = player.getItemInHand(player.getUsedItemHand());
				if (itemInHand.getItem() instanceof EmberScrollItem scroll) {
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), itemInHand) > 0) {
						player.stopUsingItem();
						var levelUseData = EmberScrollItem.getPlayerUseData(player.level());
						levelUseData.remove(player.getUUID());
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.SPELL_ILLUSION_STOP.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F
						);
						LivingEntity target = null;
						Entity entity = player.level().getEntity(msg.targetId);
						if (entity instanceof LivingEntity livingEntity) target = livingEntity;
						scroll.cast(player, target, itemInHand);
					}
				}
				if (itemInHand.getItem() instanceof HeartOfTheSeaScrollItem scroll) {
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), itemInHand) > 0) {
						LivingEntity target = (LivingEntity) player.level().getEntity(msg.targetId);
						if (target == null) return;
						var levelUseData = HeartOfTheSeaScrollItem.getPlayerUseData(player.level());
						HeartOfTheSeaScrollItem.PlayerUseData useData = levelUseData.get(player.getUUID());
						if (useData == null) return;
						useData.currentTargetUUID = target.getUUID();
						useData.attackTime = 0;
						ModMessages.sendToNearbyPlayers(
								new S2CGuardianAttackData(player.getId(), target.getId(), 0, true, false),
								player.serverLevel(), player.blockPosition(), 64.0
						);
						return;
					}
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), itemInHand) > 0) {
						player.stopUsingItem();
						var levelUseData = HeartOfTheSeaScrollItem.getPlayerUseData(player.level());
						levelUseData.remove(player.getUUID());
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.SPELL_ILLUSION_STOP.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F
						);
						LivingEntity target = null;
						Entity entity = player.level().getEntity(msg.targetId);
						if (entity instanceof LivingEntity livingEntity) target = livingEntity;
						scroll.cast(player, target, itemInHand);
					}
				}
				if (itemInHand.getItem() instanceof EnderEyeScrollItem scroll) {
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), itemInHand) > 0) {
						player.stopUsingItem();
						var levelUseData = EnderEyeScrollItem.getPlayerUseData(player.level());
						levelUseData.remove(player.getUUID());
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.SPELL_ILLUSION_STOP.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F
						);
						LivingEntity target = null;
						Entity entity = player.level().getEntity(msg.targetId);
						if (entity instanceof LivingEntity livingEntity) target = livingEntity;
						scroll.cast(player, target, itemInHand);
					}
				}
				if (itemInHand.getItem() instanceof BottomlessStoneScrollItem scroll) {
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), itemInHand) > 0) {
						player.stopUsingItem();
						BottomlessStoneScrollItem.clearPlayerData(player.getUUID());

						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.BOTTOMLESS_STONE_DESTRUCTION_END.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F
						);

						LivingEntity target = null;
						Entity entity = player.level().getEntity(msg.targetId);
						if (entity instanceof LivingEntity livingEntity) target = livingEntity;
						if (target == null) return;
						if (msg.position == null) return;


						scroll.castDestruction(player, target, itemInHand, msg.position);
					}
				}
				if (itemInHand.getItem() instanceof LivingWoodStaffItem staff) {
					player.stopUsingItem();
					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_STOP.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F
					);
					LivingEntity target = null;
					Entity entity = player.level().getEntity(msg.targetId);
					if (entity instanceof LivingEntity livingEntity) target = livingEntity;
					staff.cast(player, target, itemInHand);
				}
				if (itemInHand.getItem() instanceof PillagerScrollItem scroll) {
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), itemInHand) > 0) {
						player.stopUsingItem();
						var levelUseData = PillagerScrollItem.getPlayerUseData(player.level());
						levelUseData.remove(player.getUUID());
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.SPELL_ALTERATION_PILLAGER.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F
						);
						LivingEntity target = null;
						Entity entity = player.level().getEntity(msg.targetId);
						if (entity instanceof LivingEntity livingEntity) target = livingEntity;
						scroll.recolorSheep(player, target, itemInHand);
					}
				}
			}
		});
		ctx.get().setPacketHandled(true);
	}

	public void toBytes(FriendlyByteBuf buf) {
		buf.writeInt(playerId);
		buf.writeInt(targetId);
		buf.writeInt(data);
		buf.writeBoolean(position != null);
		if (position != null) {
			buf.writeDouble(position.x);
			buf.writeDouble(position.y);
			buf.writeDouble(position.z);
		}
	}
}