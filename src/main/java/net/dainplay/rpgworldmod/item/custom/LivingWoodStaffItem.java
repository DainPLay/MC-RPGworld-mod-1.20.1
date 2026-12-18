package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.network.ModMessages;
import net.dainplay.rpgworldmod.network.S2CRenderWhiteBlocksPacket;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.dainplay.rpgworldmod.util.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LivingWoodStaffItem extends StaffItem implements ChooseTargetItem {
	public LivingWoodStaffItem(Properties properties) {
		super(properties);
	}

	private static boolean isReplaceableByStaff(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.isAir() || state.is(BlockTags.FIRE) || state.liquid() || state.canBeReplaced();
	}

	@Override
	public String getFirstPredicate(ItemStack item) {
		return Minecraft.getInstance().options.keyShift.getKey().getDisplayName().getString();
	}

	public String getSecondPredicate(ItemStack item) {
		return Minecraft.getInstance().options.keyAttack.getKey().getDisplayName().getString();
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
		return enchantment == Enchantments.MENDING || super.canApplyAtEnchantingTable(stack, enchantment);
	}

	@Override
	public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
		super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);

		int activeRechargeLevel = pStack.getEnchantmentLevel(ModEnchantments.ACTIVE_RECHARGE.get());
		if (activeRechargeLevel > 0 && pLivingEntity instanceof Player player && !isOffCooldown(pStack, player)) {
			Map<Item, ItemCooldowns.CooldownInstance> cooldownsMap = player.getCooldowns().cooldowns;
			ItemCooldowns.CooldownInstance instance = cooldownsMap.get(pStack.getItem());
			if (instance == null) return;
			int startTick = instance.startTime;
			int endTick = instance.endTime;
			int currentTick = player.getCooldowns().tickCount;
			if (endTick - currentTick <= activeRechargeLevel) return;
			cooldownsMap.remove(pStack.getItem());
			cooldownsMap.put(pStack.getItem(), new ItemCooldowns.CooldownInstance(startTick, endTick - activeRechargeLevel));
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		int activeRechargeLevel = itemstack.getEnchantmentLevel(ModEnchantments.ACTIVE_RECHARGE.get());
		int doubleExposureLevel = itemstack.getEnchantmentLevel(ModEnchantments.DOUBLE_EXPOSURE.get());
		if (activeRechargeLevel <= 0 && doubleExposureLevel <= 0 && player.getCooldowns().getCooldownPercent(itemstack.getItem(), 0.0F) > 0.0F) {
			return InteractionResultHolder.pass(itemstack);
		}


		if (player.getCooldowns().getCooldownPercent(itemstack.getItem(), 0.0F) > 0.0F) {
			Map<Item, ItemCooldowns.CooldownInstance> cooldownsMap = player.getCooldowns().cooldowns;
			int currentTick = player.getCooldowns().tickCount;
			ItemCooldowns.CooldownInstance instance = cooldownsMap.get(itemstack.getItem());
			if (instance != null) {
				int startTick = instance.startTime;
				if (currentTick - startTick <= 15)
					return InteractionResultHolder.pass(itemstack);
			}
		}

		if (doubleExposureLevel > 0) {
			if (player.getCooldowns().getCooldownPercent(itemstack.getItem(), 0.0F) > 0.0F) {
				Map<Item, ItemCooldowns.CooldownInstance> cooldownsMap = player.getCooldowns().cooldowns;
				int currentTick = player.getCooldowns().tickCount;
				ItemCooldowns.CooldownInstance instance = cooldownsMap.get(itemstack.getItem());
				if (instance != null) {
					int endTick = instance.endTime;
					if (endTick - currentTick > getMaxCooldown(itemstack) && activeRechargeLevel <= 0)
						return InteractionResultHolder.pass(itemstack);
				}
			}
		}

		if (!level.isClientSide) {
			level.playSound(null,
					player.getX(), player.getY(), player.getZ(),
					RPGSounds.STAFF_START.get(),
					SoundSource.PLAYERS, 1.0F, 1.0F
			);
		}

		player.startUsingItem(hand);
		return InteractionResultHolder.consume(itemstack);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
		if (livingEntity instanceof Player player) {
			if (!level.isClientSide) {

				level.playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_STOP.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F
				);
			}
		}
		super.releaseUsing(stack, level, livingEntity, timeCharged);
	}

	public void cast(Player player, @Nullable LivingEntity target, ItemStack item) {
		if (item.getEnchantmentLevel(ModEnchantments.DOUBLE_EXPOSURE.get()) > 0 && player.getCooldowns().getCooldownPercent(item.getItem(), 0.0F) > 0.0F) {
			Map<Item, ItemCooldowns.CooldownInstance> cooldownsMap = player.getCooldowns().cooldowns;
			ItemCooldowns.CooldownInstance instance = cooldownsMap.get(item.getItem());
			if (instance != null) {
				int endTick = instance.endTime;
				int currentTick = player.getCooldowns().tickCount;
				player.getCooldowns().addCooldown(this, endTick - currentTick + getUseCooldown(item) * 2);
			}
		} else player.getCooldowns().addCooldown(this, getUseCooldown(item));
		player.swing(player.getUsedItemHand());

		switch (getGemType(item)) {
			case EMBER_GEM: {
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_EMBER_GEM_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F
				);

				if (target != null) {
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_EMBER_GEM_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F
					);
					target.setSecondsOnFire(10);
				}
			}
			break;
			case ENDER_EYE: {
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_ENDER_EYE_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F
				);

				if (target != null) {
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_ENDER_EYE_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F
					);
					target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 1200));
				}
			}
			break;
			case HEART_OF_THE_SEA: {
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_HEART_OF_THE_SEA_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F
				);

				if (target != null) {
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_HEART_OF_THE_SEA_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F
					);
					target.addEffect(new MobEffectInstance(ModEffects.AMPHIBIOSIS.get(), 400));
				}
			}
			break;
			case NETHER_STAR: {
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_NETHER_STAR_CAST.get(),
						SoundSource.PLAYERS, 0.5F, 1.0F
				);

				if (target != null) {
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_NETHER_STAR_CAST.get(),
							SoundSource.PLAYERS, 0.5F, 1.0F
					);
					target.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1));
				}
			}
			break;
			case BOTTOMLESS_STONE: {
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_BOTTOMLESS_STONE_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);

				if (target != null) {
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_BOTTOMLESS_STONE_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);


					double tx = Mth.floor(target.getX()) + 0.5;
					double ty = Mth.floor(target.getY());
					double tz = Mth.floor(target.getZ()) + 0.5;
					target.teleportTo(tx, ty, tz);
					target.setDeltaMovement(Vec3.ZERO);

					Level level = target.level();


					AABB bb = target.getBoundingBox();
					int minX = Mth.floor(bb.minX + 0.001);
					int maxX = Mth.floor(bb.maxX - 0.001);
					int minY = Mth.floor(bb.minY + 0.001);
					int maxY = Mth.floor(bb.maxY - 0.001);
					int minZ = Mth.floor(bb.minZ + 0.001);
					int maxZ = Mth.floor(bb.maxZ - 0.001);

					Set<BlockPos> occupied = new HashSet<>();
					for (int y = minY; y <= maxY; y++)
						for (int x = minX; x <= maxX; x++)
							for (int z = minZ; z <= maxZ; z++)
								occupied.add(new BlockPos(x, y, z));


					Set<BlockPos> toPlace = new HashSet<>();
					for (BlockPos pos : occupied) {
						toPlace.add(pos.north());
						toPlace.add(pos.south());
						toPlace.add(pos.east());
						toPlace.add(pos.west());
					}
					toPlace.removeAll(occupied);


					for (BlockPos pos : occupied) {
						toPlace.add(new BlockPos(pos.getX(), minY - 1, pos.getZ()));
						toPlace.add(new BlockPos(pos.getX(), maxY + 1, pos.getZ()));
					}

					Set<BlockPos> placed = new HashSet<>();
					for (BlockPos pos : toPlace) {
						if (!isReplaceableByStaff(level, pos)) continue;

						AABB blockBox = new AABB(
								pos.getX(), pos.getY(), pos.getZ(),
								pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
						);
						if (!level.getEntities(null, blockBox).isEmpty()) continue;

						level.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
						placed.add(pos);
					}

					if (!level.isClientSide && !placed.isEmpty()) {
						long castId = System.currentTimeMillis();
						ModMessages.sendToNearbyPlayers(
								new S2CRenderWhiteBlocksPacket(castId, new ArrayList<>(placed)),
								level,
								target.blockPosition(),
								64.0
						);
					}
				}
			}
			break;
		}
		if (target != null) target.gameEvent(GameEvent.ENTITY_INTERACT, player);
		item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
	}

	@Override
	public boolean hasControls(ItemStack item) {
		return true;
	}

	@Override
	public int getMaxCooldown(ItemStack item) {
		return 300;
	}

	public boolean isValidRepairItem(ItemStack pToRepair, ItemStack pRepair) {
		return pRepair.is(ModTags.Items.LIVING_WOOD_LOGS) || super.isValidRepairItem(pToRepair, pRepair);
	}

	@Override
	public boolean highlightAnimateTarget(ItemStack stack, Player player) {
		return isOffCooldown(stack, player) && player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUseItem() == stack;
	}

}