package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.particle.ModParticles;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BrainCoralStaffItem extends StaffItem implements ChooseTargetItem {

	private static final double MATCH_RADIUS = 8.0D;

	public BrainCoralStaffItem(Properties properties) {
		super(properties);
	}

	private static void spawnDisappearAt(Level level, ItemEntity target) {
		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
					ModParticles.DISAPPEAR.get(),
					target.getX(), target.getY() + 0.1, target.getZ(),
					1, 0.0, 0.0, 0.0, 0.0
			);
		}
	}

	private static void spawnBubblesAt(Level level, ItemEntity target) {
		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
					ParticleTypes.BUBBLE_POP,
					target.getX(), target.getY() + 0.1, target.getZ(),
					8, 0.2, 0.2, 0.2, 0.03
			);
		}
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

	public void cast(Player player, List<ItemEntity> targets, ItemStack item) {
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

		List<ItemEntity> effectiveTargets = expandTargets(player, targets);
		GemType gemType = getGemType(item);

		if (gemType == GemType.BOTTOMLESS_STONE) {
			player.level().playSound(null,
					player.getX(), player.getY(), player.getZ(),
					RPGSounds.STAFF_BOTTOMLESS_STONE_ITEM.get(),
					SoundSource.PLAYERS, 1.2F, 1.0F
			);
			castBottomlessStone(player, effectiveTargets);
			item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
			return;
		}

		playPlayerCastSound(player, item);

		if (!targets.isEmpty()) {
			ItemEntity firstTarget = targets.get(0);
			if (firstTarget != null) {
				playTargetCastSound(firstTarget, item);
			}
		}

		for (ItemEntity target : effectiveTargets) {
			switch (gemType) {
				case EMBER_GEM: {
					player.gameEvent(GameEvent.ENTITY_INTERACT, player);
					if (target != null) {
						if (!target.fireImmune()) {
							target.setSecondsOnFire(5);
						}
						target.hurt(player.level().damageSources().inFire(), 1F);
					}
				}
				break;
				case ENDER_EYE: {
					player.gameEvent(GameEvent.ENTITY_INTERACT, player);
					if (target != null) {
						target.setGlowingTag(true);
					}
				}
				break;
				case HEART_OF_THE_SEA: {
					player.gameEvent(GameEvent.SPLASH);
					if (target != null) {
						spawnBubblesAt(player.level(), target);
						ItemStack itemStack = target.getItem();
						player.getInventory().add(itemStack);
						if (!itemStack.isEmpty()) {
							player.drop(itemStack, false);
						}
						target.discard();
					}
				}
				break;
				case NETHER_STAR: {
					player.level().gameEvent(player, GameEvent.EXPLODE, new Vec3(player.getX(), player.getY(), player.getZ()));
					if (target != null) {
						ItemStack targetStack = target.getItem();
						float power = ((float) targetStack.getCount() / targetStack.getMaxStackSize()) * 2.0F;
						target.level().explode(target, target.getX(), target.getY(), target.getZ(), power, Level.ExplosionInteraction.MOB);
						target.discard();
					}
				}
				break;
			}
		}
		item.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
	}

	private void playPlayerCastSound(Player player, ItemStack item) {
		switch (getGemType(item)) {
			case EMBER_GEM:
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_EMBER_GEM_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
			case ENDER_EYE:
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_ENDER_EYE_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
			case HEART_OF_THE_SEA:
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
			case NETHER_STAR:
				player.level().playSound(null,
						player.getX(), player.getY(), player.getZ(),
						RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
		}
	}

	private void playTargetCastSound(ItemEntity target, ItemStack item) {
		switch (getGemType(item)) {
			case EMBER_GEM:
				target.level().playSound(null,
						target.getX(), target.getY(), target.getZ(),
						RPGSounds.STAFF_EMBER_GEM_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
			case ENDER_EYE:
				target.level().playSound(null,
						target.getX(), target.getY(), target.getZ(),
						RPGSounds.STAFF_ENDER_EYE_CAST.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
			case HEART_OF_THE_SEA:
				target.level().playSound(null,
						target.getX(), target.getY(), target.getZ(),
						RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM.get(),
						SoundSource.PLAYERS, 1.0F, 1.0F);
				break;
			case NETHER_STAR:
				target.level().playSound(null,
						target.getX(), target.getY(), target.getZ(),
						RPGSounds.STAFF_NETHER_STAR_ITEM.get(),
						SoundSource.PLAYERS, 0.5F, 1.0F);
				break;
		}
	}

	private List<ItemEntity> expandTargets(Player player, List<ItemEntity> targets) {
		if (targets.isEmpty()) return targets;

		ItemEntity primary = targets.get(0);
		if (primary == null || !primary.isAlive()) return targets;

		ItemStack primaryStack = primary.getItem();
		if (primaryStack.isEmpty()) return targets;

		final Item selectedItem = primaryStack.getItem();

		return player.level().getEntitiesOfClass(
				ItemEntity.class,
				primary.getBoundingBox().inflate(MATCH_RADIUS),
				e -> e.isAlive()
						&& !e.getItem().isEmpty()
						&& e.getItem().getItem() == selectedItem
		);
	}

	private void castBottomlessStone(Player player, List<ItemEntity> targets) {
		if (targets.isEmpty()) return;

		Level level = player.level();
		if (level.isClientSide) return;

		BlockPos center = player.blockPosition();
		int radius = 16;
		Vec3 playerPos = player.position();

		Set<BlockPos> processedPositions = new HashSet<>();
		List<ChestInfo> chestInfos = new ArrayList<>();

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

			chestInfos.add(new ChestInfo(immutablePos, container, distanceSq));
		}

		chestInfos.sort(Comparator.comparingDouble(c -> c.distanceSq));

		player.gameEvent(GameEvent.TELEPORT, player);

		List<ItemEntity> leftoverEntities = new ArrayList<>();

		for (ItemEntity target : targets) {
			if (target == null || target.isRemoved()) continue;
			ItemStack targetStack = target.getItem();
			if (targetStack.isEmpty()) continue;

			ItemStack remaining = targetStack.copy();

			for (ChestInfo chestInfo : chestInfos) {
				if (remaining.isEmpty()) break;
				if (!hasMatchingItem(chestInfo.container, remaining, true)) continue;

				int before = remaining.getCount();
				remaining = addItemsToContainer(chestInfo.container, remaining);
				if (remaining.getCount() < before) {
					chestInfo.wasModified = true;
				}
			}

			if (remaining.isEmpty()) {
				spawnDisappearAt(level, target);
				target.discard();
			} else {
				targetStack.setCount(remaining.getCount());
				leftoverEntities.add(target);
			}
		}

		if (!leftoverEntities.isEmpty()) {
			Iterator<ItemEntity> it = leftoverEntities.iterator();
			while (it.hasNext()) {
				ItemEntity target = it.next();
				if (target == null || target.isRemoved()) {
					it.remove();
					continue;
				}
				ItemStack targetStack = target.getItem();
				if (targetStack.isEmpty()) {
					it.remove();
					continue;
				}

				ItemStack remaining = targetStack.copy();

				for (ChestInfo chestInfo : chestInfos) {
					if (remaining.isEmpty()) break;
					if (!hasMatchingItem(chestInfo.container, remaining, false)) continue;

					int before = remaining.getCount();
					remaining = addItemsToContainer(chestInfo.container, remaining);
					if (remaining.getCount() < before) {
						chestInfo.wasModified = true;
					}
				}

				if (remaining.isEmpty()) {
					spawnDisappearAt(level, target);
					target.discard();
					it.remove();
				} else {
					targetStack.setCount(remaining.getCount());
				}
			}
		}

		for (ChestInfo chestInfo : chestInfos) {
			if (leftoverEntities.isEmpty()) break;
			if (!isContainerEmpty(chestInfo.container)) continue;

			Container container = chestInfo.container;
			Iterator<ItemEntity> it = leftoverEntities.iterator();
			while (it.hasNext()) {
				ItemEntity target = it.next();
				if (target == null || target.isRemoved()) {
					it.remove();
					continue;
				}
				ItemStack targetStack = target.getItem();
				if (targetStack.isEmpty()) {
					it.remove();
					continue;
				}

				int before = targetStack.getCount();
				ItemStack remaining = addItemsToContainer(container, targetStack.copy());
				if (remaining.getCount() < before) {
					chestInfo.wasModified = true;
				}

				if (remaining.isEmpty()) {
					spawnDisappearAt(level, target);
					target.discard();
					it.remove();
				} else {
					targetStack.setCount(remaining.getCount());
				}
			}
		}

		for (ChestInfo chestInfo : chestInfos) {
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
		return 100;
	}

	public boolean isValidRepairItem(ItemStack pToRepair, ItemStack pRepair) {
		return pRepair.is(Items.BRAIN_CORAL) || super.isValidRepairItem(pToRepair, pRepair);
	}

	@Override
	public boolean highlightSpecificItemTarget(ItemStack stack, Player player) {
		return isOffCooldown(stack, player) && player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUseItem() == stack;
	}

	@Override
	public float get1XOffset(ItemStack stack, Entity entity, boolean righthand) {
		return 0.25F;
	}

	public float getY(ItemStack stack, Entity entity, boolean rightHand) {
		return 0.58F;
	}

	@Override
	public float getX(ItemStack stack, Entity entity, boolean righthand) {
		return -0.065F;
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