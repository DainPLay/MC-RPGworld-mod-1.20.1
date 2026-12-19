package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.dainplay.rpgworldmod.util.RemoteOpenContainerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class HornCoralStaffItem extends StaffItem implements ChooseTargetItem {
	private static final UUID STAFF_REACH_MODIFIER_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");

	public HornCoralStaffItem(Properties properties) {
		super(properties);
	}

	private static void addStaffReachModifier(Player player) {
		AttributeInstance blockReach = player.getAttribute(ForgeMod.BLOCK_REACH.get());
		AttributeInstance entityReach = player.getAttribute(ForgeMod.ENTITY_REACH.get());
		if (blockReach != null && entityReach != null) {
			removeStaffReachModifier(player);

			AttributeModifier modifier = new AttributeModifier(
					STAFF_REACH_MODIFIER_UUID,
					"Staff reach",
					64.0,
					AttributeModifier.Operation.ADDITION
			);
			blockReach.addTransientModifier(modifier);
			entityReach.addTransientModifier(modifier);
		}
	}

	public static void removeStaffReachModifier(Player player) {
		AttributeInstance blockReach = player.getAttribute(ForgeMod.BLOCK_REACH.get());
		AttributeInstance entityReach = player.getAttribute(ForgeMod.ENTITY_REACH.get());
		if (blockReach != null) {
			blockReach.removeModifier(STAFF_REACH_MODIFIER_UUID);
		}
		if (entityReach != null) {
			entityReach.removeModifier(STAFF_REACH_MODIFIER_UUID);
		}
	}

	public static boolean isStorage(BlockEntity be) {
		if (be == null) return false;
		return be instanceof BaseContainerBlockEntity || be instanceof EnderChestBlockEntity;
	}

	private static boolean hasMatchingItem(Container container, ItemStack stack, boolean matchTags) {
		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack slotStack = container.getItem(i);
			if (slotStack.isEmpty()) continue;
			boolean matches = matchTags
					? ItemStack.isSameItemSameTags(slotStack, stack)
					: ItemStack.isSameItem(slotStack, stack);
			if (matches) return true;
		}
		return false;
	}

	private static boolean isContainerEmpty(Container container) {
		for (int i = 0; i < container.getContainerSize(); i++) {
			if (!container.getItem(i).isEmpty()) return false;
		}
		return true;
	}

	private static ItemStack addItemsToContainer(Container container, ItemStack stack) {
		if (stack.isEmpty()) return ItemStack.EMPTY;

		ItemStack remaining = stack.copy();
		boolean changed = false;

		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack slotStack = container.getItem(i);
			if (!slotStack.isEmpty() && ItemStack.isSameItemSameTags(slotStack, remaining)) {
				int maxStack = Math.min(slotStack.getMaxStackSize(), container.getMaxStackSize());
				int space = maxStack - slotStack.getCount();
				if (space > 0) {
					int toAdd = Math.min(space, remaining.getCount());
					slotStack.setCount(slotStack.getCount() + toAdd);
					remaining.setCount(remaining.getCount() - toAdd);
					container.setItem(i, slotStack);
					changed = true;
					if (remaining.isEmpty()) {
						container.setChanged();
						return ItemStack.EMPTY;
					}
				}
			}
		}

		for (int i = 0; i < container.getContainerSize(); i++) {
			if (container.getItem(i).isEmpty()) {
				int maxStack = Math.min(remaining.getMaxStackSize(), container.getMaxStackSize());
				int toAdd = Math.min(maxStack, remaining.getCount());
				ItemStack newStack = remaining.copy();
				newStack.setCount(toAdd);
				container.setItem(i, newStack);
				remaining.setCount(remaining.getCount() - toAdd);
				changed = true;
				if (remaining.isEmpty()) {
					container.setChanged();
					return ItemStack.EMPTY;
				}
			}
		}

		if (changed) container.setChanged();
		return remaining;
	}

	private static void spawnBubblesAt(Level level, double x, double y, double z) {
		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
					ParticleTypes.BUBBLE_POP,
					x, y, z,
					8, 0.2, 0.2, 0.2, 0.03
			);
		}
	}

	public String getFirstPredicate(ItemStack item) {
		return Minecraft.getInstance().options.keyAttack.getKey().getDisplayName().getString();
	}

	@Override
	public boolean hasTarget(ItemStack item) {
		return true;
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

	public void cast(Player player, Entity target, ItemStack item) {
		if (item.getEnchantmentLevel(ModEnchantments.DOUBLE_EXPOSURE.get()) > 0 &&
				player.getCooldowns().getCooldownPercent(item.getItem(), 0.0F) > 0.0F) {
			Map<Item, ItemCooldowns.CooldownInstance> cooldownsMap = player.getCooldowns().cooldowns;
			ItemCooldowns.CooldownInstance instance = cooldownsMap.get(item.getItem());
			if (instance != null) {
				int endTick = instance.endTime;
				int currentTick = player.getCooldowns().tickCount;
				player.getCooldowns().addCooldown(this, endTick - currentTick + getUseCooldown(item) * 2);
			}
		} else {
			player.getCooldowns().addCooldown(this, getUseCooldown(item));
		}

		player.swing(player.getUsedItemHand());

		GemType gemType = getGemType(item);

		if (gemType == GemType.BOTTOMLESS_STONE) {
			player.level().playSound(null,
					player.getX(), player.getY(), player.getZ(),
					RPGSounds.STAFF_BOTTOMLESS_STONE_ITEM.get(),
					SoundSource.PLAYERS, 1.2F, 1.0F);
			if (target instanceof ContainerEntity containerEntity) {
				containerEntity.unpackChestVehicleLootTable(player);
				sortContainerEntityIntoNearbyChests(player, containerEntity);
			}
			item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
			return;
		}

		if (target instanceof ContainerEntity containerEntity) {
			switch (gemType) {
				case EMBER_GEM:
					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_EMBER_GEM_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_EMBER_GEM_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);
					player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
					containerEntity.unpackChestVehicleLootTable(player);
					containerEntity.clearChestVehicleContent();
					break;

				case ENDER_EYE:
					addStaffReachModifier(player);
					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_ENDER_EYE_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_ENDER_EYE_CAST.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);
					player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
					containerEntity.unpackChestVehicleLootTable(player);
					containerEntity.interactWithContainerVehicle(player);
					break;

				case HEART_OF_THE_SEA:
					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
							SoundSource.PLAYERS, 1.0F, 1.0F);
					player.gameEvent(GameEvent.SPLASH);
					spawnBubblesAt(player.level(), target.getX(), target.getY() + 0.1, target.getZ());
					containerEntity.unpackChestVehicleLootTable(player);
					for (int i = 0; i < containerEntity.getContainerSize(); i++) {
						ItemStack stack = containerEntity.removeChestVehicleItem(i, Integer.MAX_VALUE);
						if (!stack.isEmpty()) {
							player.getInventory().add(stack);
							if (!stack.isEmpty()) {
								player.drop(stack, false);
							}
						}
					}
					break;

				case NETHER_STAR:
					player.level().playSound(null,
							player.getX(), player.getY(), player.getZ(),
							RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
							SoundSource.PLAYERS, 0.5F, 1.0F);
					target.level().playSound(null,
							target.getX(), target.getY(), target.getZ(),
							RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
							SoundSource.PLAYERS, 0.5F, 1.0F);
					player.level().gameEvent(player, GameEvent.EXPLODE, new Vec3(player.getX(), player.getY(), player.getZ()));
					containerEntity.unpackChestVehicleLootTable(player);
					int totalSlots = containerEntity.getContainerSize();
					int emptySlots = 0;
					for (int i = 0; i < totalSlots; i++) {
						if (containerEntity.getChestVehicleItem(i).isEmpty()) {
							emptySlots++;
						}
					}
					float power = ((float) (totalSlots - emptySlots) / totalSlots) * 2.0F;
					target.level().explode(
							null,
							target.getX(), target.getY(), target.getZ(),
							power,
							Level.ExplosionInteraction.MOB
					);
					break;
			}
		}

		item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
	}

	public void cast(Player player, BlockPos pos, ItemStack item) {
		if (item.getEnchantmentLevel(ModEnchantments.DOUBLE_EXPOSURE.get()) > 0 &&
				player.getCooldowns().getCooldownPercent(item.getItem(), 0.0F) > 0.0F) {
			Map<Item, ItemCooldowns.CooldownInstance> cooldownsMap = player.getCooldowns().cooldowns;
			ItemCooldowns.CooldownInstance instance = cooldownsMap.get(item.getItem());
			if (instance != null) {
				int endTick = instance.endTime;
				int currentTick = player.getCooldowns().tickCount;
				player.getCooldowns().addCooldown(this, endTick - currentTick + getUseCooldown(item) * 2);
			}
		} else {
			player.getCooldowns().addCooldown(this, getUseCooldown(item));
		}

		player.swing(player.getUsedItemHand());

		GemType gemType = getGemType(item);

		if (gemType == GemType.BOTTOMLESS_STONE) {
			player.level().playSound(null,
					player.getX(), player.getY(), player.getZ(),
					RPGSounds.STAFF_BOTTOMLESS_STONE_ITEM.get(),
					SoundSource.PLAYERS, 1.2F, 1.0F);

			BlockEntity storageTarget = player.level().getBlockEntity(pos);
			if (isStorage(storageTarget)) {
				if (storageTarget instanceof EnderChestBlockEntity) {
					sortContainerIntoNearbyChests(player, player.getEnderChestInventory(), pos);
				} else {
					Container container;
					if (storageTarget instanceof ChestBlockEntity) {
						BlockState state = player.level().getBlockState(pos);
						if (state.getBlock() instanceof ChestBlock chestBlock) {
							container = ChestBlock.getContainer(chestBlock, state, player.level(), pos, true);
						} else {
							container = (Container) storageTarget;
						}
					} else {
						container = (Container) storageTarget;
					}

					if (container != null) {
						if (storageTarget instanceof RandomizableContainerBlockEntity rndContainer) {
							rndContainer.unpackLootTable(player);
						}
						sortContainerIntoNearbyChests(player, container, pos);
					}
				}
			}

			item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
			return;
		}

		BlockEntity target = player.level().getBlockEntity(pos);

		if (isStorage(target)) {
			if (target instanceof EnderChestBlockEntity enderChest) {
				switch (gemType) {
					case EMBER_GEM:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_EMBER_GEM_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_EMBER_GEM_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
						player.getEnderChestInventory().clearContent();
						break;

					case ENDER_EYE:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_ENDER_EYE_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_ENDER_EYE_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
						addStaffReachModifier(player);

						BlockState state = player.level().getBlockState(pos);
						Block block = state.getBlock();
						BlockHitResult hitResult = new BlockHitResult(
								new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
								Direction.UP, pos, false
						);
						InteractionResult result = block.use(state, player.level(), pos, player, player.getUsedItemHand(), hitResult);

						if (result.consumesAction()) {
							RemoteOpenContainerRegistry.addOpener(player.level(), pos, player);
						} else {
							player.openMenu(new SimpleMenuProvider(
									(id, inv, p) -> ChestMenu.threeRows(id, inv, player.getEnderChestInventory()),
									Component.translatable("container.enderchest")
							));
							RemoteOpenContainerRegistry.addOpener(player.level(), pos, player);
						}
						player.getPersistentData().putLong("RPGLastEnderChestPos", pos.asLong());
						break;

					case HEART_OF_THE_SEA:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.gameEvent(GameEvent.SPLASH);
						spawnBubblesAt(player.level(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
						Container enderInv = player.getEnderChestInventory();
						for (int i = 0; i < enderInv.getContainerSize(); i++) {
							ItemStack stack = enderInv.getItem(i);
							if (!stack.isEmpty()) {
								enderInv.setItem(i, ItemStack.EMPTY);
								player.getInventory().add(stack);
								if (!stack.isEmpty()) {
									player.drop(stack, false);
								}
							}
						}
						break;

					case NETHER_STAR:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
								SoundSource.PLAYERS, 0.5F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
								SoundSource.PLAYERS, 0.5F, 1.0F);
						player.level().gameEvent(player, GameEvent.EXPLODE, new Vec3(player.getX(), player.getY(), player.getZ()));
						int totalSlots = player.getEnderChestInventory().getContainerSize();
						int filledSlots = 0;
						for (int i = 0; i < totalSlots; i++) {
							if (!player.getEnderChestInventory().getItem(i).isEmpty()) filledSlots++;
						}
						float power = 2.0F * (filledSlots / (float) totalSlots);
						player.level().explode(player, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, power, Level.ExplosionInteraction.BLOCK);
						break;
				}
			} else {
				Container container;
				MenuProvider menuProvider;

				if (target instanceof ChestBlockEntity) {
					BlockState state = player.level().getBlockState(pos);
					if (state.getBlock() instanceof ChestBlock chestBlock) {
						container = ChestBlock.getContainer(chestBlock, state, player.level(), pos, true);
						menuProvider = chestBlock.getMenuProvider(state, player.level(), pos);
					} else {
						container = (Container) target;
						menuProvider = (MenuProvider) target;
					}
				} else {
					container = (Container) target;
					menuProvider = (MenuProvider) target;
				}

				switch (gemType) {
					case EMBER_GEM:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_EMBER_GEM_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_EMBER_GEM_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
						if (target instanceof RandomizableContainerBlockEntity rndContainer) {
							rndContainer.unpackLootTable(player);
						}
						container.clearContent();
						container.setChanged();
						break;

					case ENDER_EYE:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_ENDER_EYE_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_ENDER_EYE_CAST.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
						addStaffReachModifier(player);
						BlockState state = player.level().getBlockState(pos);
						Block block = state.getBlock();
						BlockHitResult hitResult = new BlockHitResult(
								new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
								Direction.UP, pos, false
						);
						InteractionResult result = block.use(state, player.level(), pos, player, player.getUsedItemHand(), hitResult);

						if (!result.consumesAction()) {
							player.openMenu(menuProvider);
						}
						if (container instanceof CompoundContainer compoundContainer) {
							addOpenerForContainerPart(compoundContainer.container1, player);
							addOpenerForContainerPart(compoundContainer.container2, player);
						} else {
							RemoteOpenContainerRegistry.addOpener(player.level(), pos, player);
						}
						break;

					case HEART_OF_THE_SEA:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
								SoundSource.PLAYERS, 1.0F, 1.0F);
						player.gameEvent(GameEvent.SPLASH);
						spawnBubblesAt(player.level(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
						for (int i = 0; i < container.getContainerSize(); i++) {
							ItemStack stack = container.getItem(i);
							if (!stack.isEmpty()) {
								container.setItem(i, ItemStack.EMPTY);
								player.getInventory().add(stack);
								if (!stack.isEmpty()) {
									player.drop(stack, false);
								}
							}
						}
						container.setChanged();
						break;

					case NETHER_STAR:
						player.level().playSound(null,
								player.getX(), player.getY(), player.getZ(),
								RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
								SoundSource.PLAYERS, 0.5F, 1.0F);
						player.level().playSound(null,
								pos.getX(), pos.getY(), pos.getZ(),
								RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
								SoundSource.PLAYERS, 0.5F, 1.0F);
						player.level().gameEvent(player, GameEvent.EXPLODE, new Vec3(player.getX(), player.getY(), player.getZ()));
						int totalSlots = container.getContainerSize();
						int filledSlots = 0;
						for (int i = 0; i < totalSlots; i++) {
							if (!container.getItem(i).isEmpty()) filledSlots++;
						}
						float power = 2.0F * (filledSlots / (float) totalSlots);
						player.level().explode(player, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, power, Level.ExplosionInteraction.BLOCK);
						break;
				}
			}
		}

		item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
	}

	private void addOpenerForContainerPart(Container part, Player player) {
		if (part instanceof BaseContainerBlockEntity blockEntity) {
			RemoteOpenContainerRegistry.addOpener(player.level(), blockEntity.getBlockPos(), player);
		}
	}

	private void sortContainerEntityIntoNearbyChests(Player player, ContainerEntity source) {
		Level level = player.level();
		if (level.isClientSide) return;

		List<ChestInfo> chests = findNearbyChests(player, null);
		for (int i = 0; i < source.getContainerSize(); i++) {
			ItemStack stack = source.getChestVehicleItem(i);
			if (stack.isEmpty()) continue;

			ItemStack remaining = tryInsertIntoNearbyChests(stack.copy(), chests);
			if (remaining.getCount() != stack.getCount()) {
				source.setChestVehicleItem(i, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
			}
		}
		openModifiedChests(player, chests);
	}

	private void sortContainerIntoNearbyChests(Player player, Container source, BlockPos sourcePos) {
		Level level = player.level();
		if (level.isClientSide) return;

		List<ChestInfo> chests = findNearbyChests(player, sourcePos);
		boolean sourceChanged = false;

		for (int i = 0; i < source.getContainerSize(); i++) {
			ItemStack stack = source.getItem(i);
			if (stack.isEmpty()) continue;

			ItemStack remaining = tryInsertIntoNearbyChests(stack.copy(), chests);
			if (remaining.getCount() != stack.getCount()) {
				source.setItem(i, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
				sourceChanged = true;
			}
		}

		if (sourceChanged) {
			source.setChanged();
		}
		openModifiedChests(player, chests);
	}

	private ItemStack tryInsertIntoNearbyChests(ItemStack stack, List<ChestInfo> chests) {
		ItemStack remaining = stack.copy();
		if (remaining.isEmpty()) return remaining;

		for (ChestInfo chestInfo : chests) {
			if (remaining.isEmpty()) break;
			if (!hasMatchingItem(chestInfo.container, remaining, true)) continue;

			int before = remaining.getCount();
			remaining = addItemsToContainer(chestInfo.container, remaining);
			if (remaining.getCount() < before) {
				chestInfo.wasModified = true;
			}
		}

		for (ChestInfo chestInfo : chests) {
			if (remaining.isEmpty()) break;
			if (!hasMatchingItem(chestInfo.container, remaining, false)) continue;

			int before = remaining.getCount();
			remaining = addItemsToContainer(chestInfo.container, remaining);
			if (remaining.getCount() < before) {
				chestInfo.wasModified = true;
			}
		}

		for (ChestInfo chestInfo : chests) {
			if (remaining.isEmpty()) break;
			if (!isContainerEmpty(chestInfo.container)) continue;

			int before = remaining.getCount();
			remaining = addItemsToContainer(chestInfo.container, remaining);
			if (remaining.getCount() < before) {
				chestInfo.wasModified = true;
			}
		}

		return remaining;
	}

	private List<ChestInfo> findNearbyChests(Player player, BlockPos excludePos) {
		Level level = player.level();
		BlockPos center = player.blockPosition();
		int radius = 16;
		Vec3 playerPos = player.position();

		Set<BlockPos> processedPositions = new HashSet<>();
		if (excludePos != null) {
			BlockPos immutableExclude = excludePos.immutable();
			processedPositions.add(immutableExclude);
			BlockState excludeState = level.getBlockState(immutableExclude);
			if (excludeState.getBlock() instanceof ChestBlock && excludeState.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
				processedPositions.add(immutableExclude.relative(ChestBlock.getConnectedDirection(excludeState)));
			}
		}

		List<ChestInfo> chests = new ArrayList<>();

		for (BlockPos pos : BlockPos.betweenClosed(
				center.offset(-radius, -radius, -radius),
				center.offset(radius, radius, radius))) {

			BlockPos immutablePos = pos.immutable();
			if (processedPositions.contains(immutablePos)) continue;

			BlockState state = level.getBlockState(immutablePos);
			if (!(state.getBlock() instanceof ChestBlock chestBlock)) continue;

			processedPositions.add(immutablePos);

			if (ChestBlock.isChestBlockedAt(level, immutablePos)) continue;

			if (state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
				BlockPos connected = immutablePos.relative(ChestBlock.getConnectedDirection(state));
				processedPositions.add(connected);
			}

			Container container = ChestBlock.getContainer(chestBlock, state, level, immutablePos, false);
			if (container == null) continue;

			double dx = (immutablePos.getX() + 0.5) - playerPos.x;
			double dy = (immutablePos.getY() + 0.5) - playerPos.y;
			double dz = (immutablePos.getZ() + 0.5) - playerPos.z;
			double distanceSq = dx * dx + dy * dy + dz * dz;

			chests.add(new ChestInfo(immutablePos, container, distanceSq));
		}

		chests.sort(Comparator.comparingDouble(c -> c.distanceSq));
		return chests;
	}

	private void openModifiedChests(Player player, List<ChestInfo> chests) {
		for (ChestInfo chestInfo : chests) {
			if (chestInfo.wasModified) {
				chestInfo.container.startOpen(player);
			}
		}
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
		return pRepair.is(Items.HORN_CORAL) || super.isValidRepairItem(pToRepair, pRepair);
	}

	@Override
	public boolean highlightItemStorages(ItemStack stack, Player player) {
		return isOffCooldown(stack, player) && player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUseItem() == stack;
	}

	public float getY(ItemStack stack, Entity entity, boolean rightHand) {
		return 0.4F;
	}

	public float getZ(ItemStack stack, Entity entity, boolean rightHand) {
		if (getGemType(stack) == GemType.EMBER_GEM)
			return -1.05F;
		else if (getGemType(stack) == GemType.HEART_OF_THE_SEA)
			return -0.95F;
		else if (getGemType(stack) == GemType.NETHER_STAR)
			return -0.95F;
		else if (getGemType(stack) == GemType.ENDER_EYE)
			return -0.95F;
		else
			return -0.95F;
	}

	public float getX(ItemStack stack, Entity entity, boolean rightHand) {
		return rightHand ? 0.0F : -0.1F;
	}

	private static class ChestInfo {
		final BlockPos pos;
		final Container container;
		final double distanceSq;
		boolean wasModified = false;

		ChestInfo(BlockPos pos, Container container, double distanceSq) {
			this.pos = pos;
			this.container = container;
			this.distanceSq = distanceSq;
		}
	}
}