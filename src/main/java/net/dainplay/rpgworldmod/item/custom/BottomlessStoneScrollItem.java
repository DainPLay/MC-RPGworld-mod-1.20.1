package net.dainplay.rpgworldmod.item.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dainplay.rpgworldmod.damage.ModDamageTypes;
import net.dainplay.rpgworldmod.data.ModAdvancements;
import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.item.ModItems;
import net.dainplay.rpgworldmod.network.ClientBottomlessStoneData;
import net.dainplay.rpgworldmod.network.ClientManaData;
import net.dainplay.rpgworldmod.network.ModMessages;
import net.dainplay.rpgworldmod.network.PlayerManaProvider;
import net.dainplay.rpgworldmod.network.S2CRenderAlterationBlocksPacket;
import net.dainplay.rpgworldmod.network.S2CRenderWhiteBlocksPacket;
import net.dainplay.rpgworldmod.network.SummonCobblestonePacket;
import net.dainplay.rpgworldmod.network.UpdateItemTagMessage;
import net.dainplay.rpgworldmod.render.ConjurationPreviewRenderHandler;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.dainplay.rpgworldmod.util.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class BottomlessStoneScrollItem extends ScrollItem {
	private static final Map<UUID, PlayerUseData> playerUseData = new HashMap<>();

	private static final double MAX_BREATH_DISTANCE = 5.0D;
	private static final float CLOUD_MIN_RADIUS = 1.0F;
	private static final float CLOUD_MAX_RADIUS = 5.0F;
	private static final int CLOUD_DURATION = 200;
	private static final float RADIUS_INCREMENT_PER_TICK = 0.05F;


	private static final int MAX_CHAIN_REACTION_BLOCKS = 210;


	private static final Set<String> ROTATABLE_PROPERTY_NAMES = Set.of(
			"facing", "axis", "rotation", "orientation",
			"horizontal_facing", "vertical_direction", "face"
	);

	public BottomlessStoneScrollItem(Properties pProperties) {
		super(pProperties);
	}

	public static ItemStack createForEnchantment(EnchantmentInstance pInstance) {
		ItemStack itemstack = new ItemStack(ModItems.BOTTOMLESS_STONE_SCROLL.get());
		itemstack.enchant(pInstance.enchantment, pInstance.level);
		return itemstack;
	}

	public static void setUseTime(ItemStack stack, int useTime) {
		CompoundTag tag = stack.getOrCreateTag();
		tag.putInt("PrevUseTime", getUseTime(stack));
		tag.putInt("UseTime", useTime);
	}

	public static int getUseTime(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag != null ? tag.getInt("UseTime") : 0;
	}

	public static PlayerUseData getPlayerUseData(UUID playerId) {
		return playerUseData.get(playerId);
	}

	public static PlayerUseData getOrCreatePlayerData(UUID playerId, long gameTime) {
		return playerUseData.computeIfAbsent(playerId, id -> new PlayerUseData(id, gameTime));
	}

	public static void clearPlayerData(UUID playerId) {
		playerUseData.remove(playerId);
	}

	public static void processChainReactions(ServerLevel level) {

		for (PlayerUseData data : playerUseData.values()) {
			if (!data.chainReactionActive) continue;
			if (data.lastChainReactionTick == level.getGameTime()) continue;


			ServerPlayer player = level.getServer().getPlayerList().getPlayer(data.playerId);
			if (player == null || player.serverLevel() != level) {
				continue;
			}
			if (player.isRemoved() || !player.isAlive()) {
				data.chainReactionActive = false;
				continue;
			}
			data.lastChainReactionTick = level.getGameTime();
			processChainReactionForPlayer(level, player, data);
		}
	}

	private static void stopPlayerUse(ServerLevel level, Player player, ItemStack usingItem, boolean damageDealt) {
		if (player == null) return;
		player.stopUsingItem();

		PlayerUseData data = getPlayerUseData(player.getUUID());
		if (data != null) {
			data.active = false;
		}

		if (usingItem.getItem() instanceof BottomlessStoneScrollItem scroll) {
			scroll.stopEnchantmentSounds(level, player, usingItem);
		}

		player.getCooldowns().addCooldown(usingItem.getItem(), 15);
	}


	public static void processPlayerUsageStatic(ServerLevel level, ServerPlayer player) {
		if (player == null) return;

		PlayerUseData data = getPlayerUseData(player.getUUID());
		if (data == null || !data.active) {
			return;
		}

		if (player.isRemoved() || !player.isAlive()) {
			data.active = false;
			return;
		}

		data.ownedClouds.removeIf(cloudId -> {
			Entity e = level.getEntity(cloudId);
			return !(e instanceof AreaEffectCloud) || !e.isAlive();
		});

		if (!player.isUsingItem()) {
			data.active = false;
			return;
		}

		ItemStack usingItem = player.getUseItem();
		if (!(usingItem.getItem() instanceof BottomlessStoneScrollItem)) {
			data.active = false;
			player.stopUsingItem();
			return;
		}

		if (!hasAnyEnchantForContinuation(usingItem)) {
			data.active = false;
			stopPlayerUse(level, player, usingItem, false);
			return;
		}

		data.tick();

		if (data.shouldConsumeMana(usingItem, level)) {
			if (!player.getAbilities().instabuild) {
				AtomicBoolean hasMana = new AtomicBoolean(true);
				player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
					if (usingItem.getItem() instanceof ManaCostItem manaCostItem) {
						if (mana.getMana() < manaCostItem.getManaCost(usingItem, player)) {
							hasMana.set(false);
						} else {
							int cost = manaCostItem.getManaCost(usingItem, player);
							if (usingItem.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) > 0) {
								cost = 1;
							}
							mana.reduceMana(player, cost);
						}
					}
				});
				if (!hasMana.get()) {
					data.active = false;
					stopPlayerUse(level, player, usingItem, false);
					return;
				}
			}
		}

		if (usingItem.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) > 0) {
			if (!player.getAbilities().instabuild) {
				AtomicBoolean hasMana = new AtomicBoolean(true);
				player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
					if (usingItem.getItem() instanceof ManaCostItem manaCostItem) {
						if (mana.getMana() < manaCostItem.getManaCost(usingItem, player)) {
							hasMana.set(false);
						}
					}
				});
				if (!hasMana.get()) {
					data.active = false;
					stopPlayerUse(level, player, usingItem, false);
					return;
				}
			}
		}

		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), usingItem) > 0) {
			int healInterval = 10;
			double searchRadius = 32.0D;

			if (data.nearestCrystalId == null) {
				List<EndCrystal> crystals = level.getEntitiesOfClass(EndCrystal.class, player.getBoundingBox().inflate(searchRadius));
				EndCrystal nearest = null;
				double nearestDistSq = Double.MAX_VALUE;
				for (EndCrystal c : crystals) {
					double distSq = c.distanceToSqr(player);
					if (distSq < nearestDistSq) {
						nearestDistSq = distSq;
						nearest = c;
					}
				}
				if (nearest != null) {
					data.nearestCrystalId = nearest.getUUID();
					data.wasCrystalAliveLastTick = true;
				}
			}

			if (data.nearestCrystalId != null) {
				Entity crystalEntity = level.getEntity(data.nearestCrystalId);
				if (crystalEntity instanceof EndCrystal crystal) {
					double distanceSq = crystal.distanceToSqr(player);
					if (distanceSq > searchRadius * searchRadius) {
						data.nearestCrystalId = null;
						data.wasCrystalAliveLastTick = false;
					} else {
						boolean alive = crystal.isAlive();

						if (!alive && data.wasCrystalAliveLastTick) {
							float damageAmount = 10.0F;
							player.hurt(level.damageSources().explosion(crystal, null), damageAmount);
						}

						if (alive) {
							data.wasCrystalAliveLastTick = true;

							long gameTime = level.getGameTime();
							if (gameTime - data.lastHealGameTime >= healInterval && player.getHealth() < player.getMaxHealth()) {
								player.heal(1.0F);
								ModAdvancements.SPELL_RESTORATION_ENDER_EYE_TRIGGER.trigger(player);
								data.lastHealGameTime = gameTime;
							}
						} else {
							data.nearestCrystalId = null;
							data.wasCrystalAliveLastTick = false;
						}
					}
				} else {
					if (data.wasCrystalAliveLastTick) {
						player.hurt(level.damageSources().explosion(null, null), 10.0F);
					}
					data.nearestCrystalId = null;
					data.wasCrystalAliveLastTick = false;
				}
			}
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), usingItem) > 0) {
			processDestructionBreath(level, player, data, usingItem);
		}
	}

	private static boolean hasAnyEnchantForContinuation(ItemStack stack) {
		return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0;
	}

	private static void processDestructionBreath(ServerLevel level, Player player, PlayerUseData useData, ItemStack stack) {
		Vec3 eyePos = player.getEyePosition(1.0F);
		Vec3 lookVec = player.getLookAngle().normalize();
		Vec3 maxEnd = eyePos.add(lookVec.scale(MAX_BREATH_DISTANCE));
		if (player instanceof ServerPlayer serverPlayer) {
			ModAdvancements.SPELL_DESTRUCTION_ENDER_EYE_TRIGGER.trigger(serverPlayer);
		}

		double closestCloudDist = Double.MAX_VALUE;
		AreaEffectCloud closestCloud = null;
		for (UUID cloudId : useData.ownedClouds) {
			Entity entity = level.getEntity(cloudId);
			if (entity instanceof AreaEffectCloud cloud && cloud.isAlive()) {
				Optional<Vec3> hit = cloud.getBoundingBox().clip(eyePos, maxEnd);
				if (hit.isPresent()) {
					double dist = eyePos.distanceToSqr(hit.get());
					if (dist < closestCloudDist) {
						closestCloudDist = dist;
						closestCloud = cloud;
					}
				}
			}
		}

		BlockHitResult blockHit = level.clip(new ClipContext(eyePos, maxEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		double blockDist = blockHit.getType() == HitResult.Type.BLOCK ? eyePos.distanceToSqr(blockHit.getLocation()) : Double.MAX_VALUE;

		Vec3 targetPos;
		BlockPos targetBlockPos;
		AreaEffectCloud targetCloud = null;

		if (blockDist < closestCloudDist) {
			targetPos = blockHit.getLocation();
			targetBlockPos = blockHit.getBlockPos();

			for (UUID cloudId : useData.ownedClouds) {
				Entity entity = level.getEntity(cloudId);
				if (entity instanceof AreaEffectCloud cloud && cloud.isAlive()) {
					if (cloud.position().distanceToSqr(targetPos) <= 1.0) {
						targetCloud = cloud;
						break;
					}
				}
			}
		} else if (closestCloud != null) {
			targetPos = eyePos.add(lookVec.scale(Math.sqrt(closestCloudDist)));
			targetBlockPos = new BlockPos((int) targetPos.x(), (int) targetPos.y(), (int) targetPos.z());
			targetCloud = closestCloud;
		} else {
			targetPos = maxEnd;
			targetBlockPos = new BlockPos((int) targetPos.x(), (int) targetPos.y(), (int) targetPos.z());
		}

		if (targetCloud == null) {
			if (useData.ownedClouds.size() < 64) {
				AreaEffectCloud cloud = new AreaEffectCloud(level, targetPos.x, targetPos.y, targetPos.z);
				cloud.setOwner(player);
				cloud.setRadius(CLOUD_MIN_RADIUS);
				cloud.setDuration(CLOUD_DURATION);
				cloud.setParticle(ParticleTypes.DRAGON_BREATH);
				cloud.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0));
				level.addFreshEntity(cloud);
				useData.ownedClouds.add(cloud.getUUID());
				useData.lastBreathTargetPos = targetBlockPos;
				useData.breathProgress = 0;

				level.sendParticles(ParticleTypes.DRAGON_BREATH, targetPos.x, targetPos.y, targetPos.z, 10, 0.5, 0.5, 0.5, 0.1);
			}
		} else {
			boolean sameTarget = useData.lastBreathTargetPos != null && useData.lastBreathTargetPos.equals(targetBlockPos);
			if (!sameTarget) {
				useData.lastBreathTargetPos = targetBlockPos;
				useData.breathProgress = 0;
			}

			useData.breathProgress++;

			float currentRadius = targetCloud.getRadius();
			if (currentRadius < CLOUD_MAX_RADIUS) {
				float newRadius = Math.min(currentRadius + RADIUS_INCREMENT_PER_TICK, CLOUD_MAX_RADIUS);
				targetCloud.setRadius(newRadius);
			}

			targetCloud.setDuration(targetCloud.tickCount + CLOUD_DURATION);
		}
	}

	private static void sendMessage(Player player, String translationKey) {
		Component message = Component.translatable(translationKey);
		if (player.level().isClientSide) {
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
				Minecraft mc = Minecraft.getInstance();
				if (mc.gui != null) {
					mc.gui.setOverlayMessage(message, false);
				}
			});
		} else {
			player.displayClientMessage(message, true);
		}
	}

	private static boolean canBeMinedWithStoneTool(Player player, Level level, BlockPos pos, BlockState state) {
		if (state.isAir()) return false;
		if (state.getDestroySpeed(level, pos) < 0) return false;
		if (state.getDestroyProgress(player, level, pos) <= 0) return false;
		if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) return false;
		return !state.is(BlockTags.NEEDS_IRON_TOOL);
	}

	private static boolean isMultiBlockStructure(Block block) {
		return block instanceof DoorBlock
				|| block instanceof BedBlock
				|| block instanceof DoublePlantBlock
				|| block instanceof net.dainplay.rpgworldmod.block.custom.FireCatcherBlock;
	}

	private static void processChainReactionForPlayer(ServerLevel level, Player player, PlayerUseData data) {
		if (!data.chainReactionActive) {
			return;
		}

		if (data.chainReactionBlockCount >= MAX_CHAIN_REACTION_BLOCKS) {
			data.chainReactionActive = false;
			return;
		}

		if (player.isRemoved() || !player.isAlive()) {
			data.chainReactionActive = false;
			return;
		}


		BlockPos targetPos = null;
		while (!data.chainReactionQueue.isEmpty()) {
			BlockPos candidate = data.chainReactionQueue.remove(0);
			if (data.chainReactionVisited.contains(candidate)) {
				continue;
			}
			data.chainReactionVisited.add(candidate);

			BlockState state = level.getBlockState(candidate);
			if (state.getBlock() == data.chainReactionOriginalState.getBlock()) {
				targetPos = candidate;
				break;
			}
		}

		if (targetPos == null) {
			data.chainReactionActive = false;
			return;
		}


		Optional<ItemStack> currentTemplate = BottomlessStoneItem.getStoredTemplate(player);
		if (currentTemplate.isEmpty() || !ItemStack.isSameItemSameTags(currentTemplate.get(), data.chainReactionStoredTemplate)) {
			data.chainReactionActive = false;
			return;
		}


		if (BottomlessStoneItem.getStoredCount(player) <= 0) {
			data.chainReactionActive = false;
			return;
		}


		if (!player.getAbilities().instabuild) {
			AtomicBoolean hasMana = new AtomicBoolean(false);
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				hasMana.set(mana.getMana() >= data.chainReactionManaCost);
			});
			if (!hasMana.get()) {
				data.chainReactionActive = false;
				return;
			}
		}


		BlockState currentState = level.getBlockState(targetPos);
		if (currentState.getBlock() != data.chainReactionOriginalState.getBlock()) {
			addNeighborsToQueue(data, targetPos);
			return;
		}

		ItemStack template = currentTemplate.get();
		if (!(template.getItem() instanceof BlockItem blockItem)) {
			data.chainReactionActive = false;
			return;
		}

		Block newBlock = blockItem.getBlock();


		if (isMultiBlockStructure(newBlock)) {
			addNeighborsToQueue(data, targetPos);
			return;
		}


		BlockState candidateState = buildPlacementState(level, player, targetPos, currentState,
				newBlock, template);
		candidateState = copyMatchingProperties(currentState, candidateState);


		if (candidateState.is(ModTags.Blocks.UNEXCHANGEABLE)) {
			addNeighborsToQueue(data, targetPos);
			return;
		}


		BlockState finalState = findSurvivableState(level, targetPos, candidateState);
		if (finalState == null) {
			addNeighborsToQueue(data, targetPos);
			return;
		}


		int consumedCount = computeConsumedCount(finalState);


		if (!player.getAbilities().instabuild) {
			long available = BottomlessStoneItem.getStoredCount(player);
			if (available < consumedCount) {
				if (finalState.getBlock() instanceof SlabBlock
						&& finalState.getValue(SlabBlock.TYPE) == SlabType.DOUBLE
						&& available >= 1) {
					finalState = finalState.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
					if (!finalState.canSurvive(level, targetPos)) {
						addNeighborsToQueue(data, targetPos);
						return;
					}
					consumedCount = 1;
				} else {
					data.chainReactionActive = false;
					return;
				}
			}
		}


		ItemStack taken;
		if (player.getAbilities().instabuild) {
			taken = template.copyWithCount(consumedCount);
		} else {
			taken = BottomlessStoneItem.takeFromStorage(player, consumedCount);
			if (taken.getCount() < consumedCount) {
				if (!taken.isEmpty()) BottomlessStoneItem.addToStorage(player, taken);
				data.chainReactionActive = false;
				return;
			}
		}


		level.levelEvent(2001, targetPos, Block.getId(currentState));

		if (!player.getAbilities().instabuild) {
			BlockEntity blockEntity = currentState.hasBlockEntity() ? level.getBlockEntity(targetPos) : null;
			Block.dropResources(currentState, level, targetPos, blockEntity, player, new ItemStack(Items.STONE_PICKAXE));
		}

		if (!level.setBlock(targetPos, finalState, 11)) {
			if (!player.getAbilities().instabuild && !taken.isEmpty()) {
				BottomlessStoneItem.addToStorage(player, taken);
			}
			addNeighborsToQueue(data, targetPos);
			return;
		}


		finalState.getBlock().setPlacedBy(level, targetPos, finalState, player, template);


		BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, targetPos);
		BlockEvent.EntityPlaceEvent placeEvent = new BlockEvent.EntityPlaceEvent(
				snapshot,
				level.getBlockState(targetPos.below()),
				player
		);
		MinecraftForge.EVENT_BUS.post(placeEvent);


		if (placeEvent.isCanceled()) {
			level.setBlock(targetPos, currentState, 3);
			if (!player.getAbilities().instabuild && !taken.isEmpty()) {
				BottomlessStoneItem.addToStorage(player, taken);
			}
			addNeighborsToQueue(data, targetPos);
			return;
		}


		level.scheduleTick(targetPos, finalState.getBlock(), 1);

		postBlockPlacement(level, targetPos, data, player, List.of(targetPos));
	}

	private static BlockState buildPlacementState(Level level, Player player, BlockPos targetPos,
												  BlockState originalState, Block newBlock,
												  ItemStack template) {


		Direction clickDir = Direction.UP;
		BlockPos clickedBlock = targetPos.relative(clickDir.getOpposite());
		Vec3 hitLocation = Vec3.atCenterOf(targetPos);

		BlockHitResult hitResult = new BlockHitResult(hitLocation, clickDir, clickedBlock, false);
		BlockPlaceContext placeContext = new BlockPlaceContext(
				level, player, player.getUsedItemHand(), template, hitResult);

		BlockState candidate = newBlock.getStateForPlacement(placeContext);
		if (candidate == null) {
			candidate = newBlock.defaultBlockState();
		}


		candidate = copyMatchingProperties(originalState, candidate);
		return candidate;
	}

	private static void postBlockPlacement(ServerLevel level, BlockPos mainPos, PlayerUseData data,
										   Player player, List<BlockPos> highlightedPositions) {

		if (!player.getAbilities().instabuild && player instanceof ServerPlayer serverPlayer) {
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				mana.reduceMana(serverPlayer, data.chainReactionManaCost);
			});
		}


		level.playSound(null, mainPos, RPGSounds.BOTTOMLESS_STONE_ALTERATE.get(),
				SoundSource.BLOCKS, 1.0F, 1.0F);


		long castId = System.currentTimeMillis();
		ModMessages.sendToNearbyPlayers(
				new S2CRenderAlterationBlocksPacket(castId, highlightedPositions),
				level,
				mainPos,
				64.0
		);


		data.chainReactionBlockCount += highlightedPositions.size();


		for (BlockPos hp : highlightedPositions) {
			addNeighborsToQueue(data, hp);
		}


		if (!player.getAbilities().instabuild && BottomlessStoneItem.getStoredCount(player) <= 0) {
			data.chainReactionActive = false;
		} else if (data.chainReactionBlockCount >= MAX_CHAIN_REACTION_BLOCKS) {
			data.chainReactionActive = false;
		}
	}

	private static void addNeighborsToQueue(PlayerUseData data, BlockPos center) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dy == 0 && dz == 0) continue;
					if (dx != 0 && dy != 0 && dz != 0) continue;
					BlockPos neighbor = center.offset(dx, dy, dz);
					if (!data.chainReactionVisited.contains(neighbor)) {
						data.chainReactionQueue.add(neighbor);
					}
				}
			}
		}
	}

	private static int computeConsumedCount(BlockState state) {
		if (state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.DOUBLE) {
			return 2;
		}
		return 1;
	}

	private static boolean isRotationProperty(Property<?> property) {
		return ROTATABLE_PROPERTY_NAMES.contains(property.getName());
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static BlockState findSurvivableState(Level level, BlockPos pos, BlockState candidate) {
		if (candidate.canSurvive(level, pos)) {
			return candidate;
		}

		List<Property<?>> rotProps = new ArrayList<>();
		for (Property<?> p : candidate.getProperties()) {
			if (isRotationProperty(p)) rotProps.add(p);
		}


		for (Property<?> prop : rotProps) {
			for (Object value : prop.getPossibleValues()) {
				BlockState rotated = candidate.setValue((Property) prop, (Comparable) value);
				if (rotated != candidate && rotated.canSurvive(level, pos)) {
					return rotated;
				}
			}
		}


		for (int i = 0; i < rotProps.size(); i++) {
			Property<?> p1 = rotProps.get(i);
			for (int j = i + 1; j < rotProps.size(); j++) {
				Property<?> p2 = rotProps.get(j);
				for (Object v1 : p1.getPossibleValues()) {
					for (Object v2 : p2.getPossibleValues()) {
						BlockState rotated = candidate
								.setValue((Property) p1, (Comparable) v1)
								.setValue((Property) p2, (Comparable) v2);
						if (rotated.canSurvive(level, pos)) {
							return rotated;
						}
					}
				}
			}
		}

		return null;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static BlockState copyMatchingProperties(BlockState from, BlockState to) {
		for (Property property : from.getProperties()) {
			if (to.hasProperty(property)) {
				Object value = from.getValue(property);
				if (property.getPossibleValues().contains(value)) {
					to = to.setValue(property, (Comparable) value);
				}
			}
		}
		return to;
	}

	private static boolean isPlayerUsingStack(ItemStack stack, Entity entity) {
		return entity instanceof Player player
				&& player.isUsingItem()
				&& player.getUseItem() == stack;
	}

	@Override
	public PoseStack getUsingPose(ItemStack stack, Player player, PoseStack poseStack, float flip) {
		if (stack.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) > 0
				|| stack.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) > 0) {
			poseStack.mulPose(Axis.ZP.rotationDegrees(flip * -10.0F));
			poseStack.mulPose(Axis.YP.rotationDegrees((-(float) Math.PI / 6F)));
			poseStack.translate(0F, 0.25F, 0F);
			float shakeRotY = (float) (Math.cos(player.getTicksUsingItem() * 1.5) * 0.3F);
			poseStack.mulPose(Axis.YP.rotationDegrees(shakeRotY));
		}
		if (stack.getEnchantmentLevel(ModEnchantments.ALTERATION.get()) > 0) {
			poseStack.mulPose(Axis.ZP.rotationDegrees(flip * 36.0F));
			poseStack.mulPose(Axis.XP.rotationDegrees(-7.0F));
			poseStack.mulPose(Axis.YP.rotationDegrees((-(float) Math.PI / 6F)));
			poseStack.translate(0F, 0.4F, 0F);
			float shakeRotY = (float) (Math.cos(player.getTicksUsingItem() * 1.5) * 0.3F);
			poseStack.mulPose(Axis.YP.rotationDegrees(shakeRotY));
		}
		if (stack.getEnchantmentLevel(ModEnchantments.RESTORATION.get()) > 0) {
			poseStack.mulPose(Axis.ZP.rotationDegrees(flip * 36.0F));
			poseStack.mulPose(Axis.XP.rotationDegrees(-7.0F));
			poseStack.mulPose(Axis.YP.rotationDegrees((-(float) Math.PI / 6F)));
			poseStack.translate(0F, 0.4F, 0F);
			float shakeRotY = (float) (Math.cos(player.getTicksUsingItem() * 1.5) * 0.3F);
			poseStack.mulPose(Axis.YP.rotationDegrees(shakeRotY));
		}
		if (stack.getEnchantmentLevel(ModEnchantments.ILLUSION.get()) > 0) {
			poseStack.mulPose(Axis.ZP.rotationDegrees(flip * -10.0F));
			poseStack.mulPose(Axis.YP.rotationDegrees((-(float) Math.PI / 6F)));
			poseStack.translate(0F, 0.25F, 0F);
			float shakeRotY = (float) (Math.cos(player.getTicksUsingItem() * 1.5) * 0.3F);
			poseStack.mulPose(Axis.YP.rotationDegrees(shakeRotY));
		}
		return poseStack;
	}

	@Override
	public boolean highlightAnimateTarget(ItemStack stack, Player player) {
		if (stack.getEnchantmentLevel(ModEnchantments.ILLUSION.get()) > 0) {
			return player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUseItem() == stack;
		}
		return false;
	}

	@Override
	public boolean canHighlightYourself(ItemStack stack, Player player) {
		return stack.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) <= 0;
	}

	@Override
	public PoseStack getEffectUsingPose(ItemStack stack, Player player, PoseStack poseStack, float flip) {
		if (stack.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) > 0
				|| stack.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) > 0) {
			poseStack.translate(flip * 0.05F, 0.05F, -0.31F);
		}
		if (stack.getEnchantmentLevel(ModEnchantments.ALTERATION.get()) > 0) {
			poseStack.translate(flip * 0.35F, 0.5F, 0F);
		}
		if (stack.getEnchantmentLevel(ModEnchantments.RESTORATION.get()) > 0) {
			poseStack.translate(flip * 0.35F, 0.5F, 0F);
		}
		if (stack.getEnchantmentLevel(ModEnchantments.ILLUSION.get()) > 0) {
			poseStack.translate(flip * 0.05F, 0.05F, -0.31F);
		}
		return poseStack;
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new IClientItemExtensions() {
			private static final HumanoidModel.ArmPose DESTRUCTION_POSE = HumanoidModel.ArmPose.create("DESTRUCTION", false, (model, entity, arm) -> {
				float xOffset = 0F;
				if (model.crouching) xOffset = -0.6f;
				if (model.swimAmount > 0.0F) xOffset = -1.185f;
				if (arm == HumanoidArm.RIGHT) {
					model.rightArm.xRot = (-(float) Math.PI / 2F) + model.head.xRot + xOffset;
					model.rightArm.yRot = -0.1F + model.head.yRot;
				} else {
					model.leftArm.xRot = (-(float) Math.PI / 2F) + model.head.xRot + xOffset;
					model.leftArm.yRot = 0.1F + model.head.yRot;
				}
			});

			private static final HumanoidModel.ArmPose ACTIVE_USE_POSE = HumanoidModel.ArmPose.create("ACTIVE_USE", false, (model, entity, arm) -> {
				if (arm == HumanoidArm.RIGHT) {
					model.rightArm.xRot = model.rightArm.xRot * 0.5F - ((float) Math.PI * 0.8F);
					model.rightArm.zRot = model.rightArm.zRot * 0.5F - ((float) Math.PI * 0.1F);
					model.rightArm.yRot = 0F;
				} else {
					model.leftArm.xRot = model.leftArm.xRot * 0.5F - ((float) Math.PI * 0.8F);
					model.leftArm.zRot = model.leftArm.zRot * 0.5F + ((float) Math.PI * 0.1F);
					model.leftArm.yRot = 0F;
				}
			});

			@Override
			public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
				if (!itemStack.isEmpty() && (itemStack.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) > 0
						|| itemStack.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) > 0)) {
					if (entityLiving.isUsingItem() && entityLiving.getUseItemRemainingTicks() > 0 && entityLiving.getUsedItemHand() == hand) {
						return DESTRUCTION_POSE;
					}
				}
				if (!itemStack.isEmpty() && itemStack.getEnchantmentLevel(ModEnchantments.ALTERATION.get()) > 0) {
					if (entityLiving.isUsingItem() && entityLiving.getUseItemRemainingTicks() > 0 && entityLiving.getUsedItemHand() == hand) {
						return ACTIVE_USE_POSE;
					}
				}
				if (!itemStack.isEmpty() && itemStack.getEnchantmentLevel(ModEnchantments.RESTORATION.get()) > 0) {
					if (entityLiving.isUsingItem() && entityLiving.getUseItemRemainingTicks() > 0 && entityLiving.getUsedItemHand() == hand) {
						return ACTIVE_USE_POSE;
					}
				}
				if (!itemStack.isEmpty() && itemStack.getEnchantmentLevel(ModEnchantments.ILLUSION.get()) > 0) {
					if (entityLiving.isUsingItem() && entityLiving.getUseItemRemainingTicks() > 0 && entityLiving.getUsedItemHand() == hand) {
						return DESTRUCTION_POSE;
					}
				}
				return HumanoidModel.ArmPose.ITEM;
			}
		});
	}

	@Override
	public int getColor(ItemStack stack, Entity entity) {
		return -65536;
	}

	@Override
	public String getDisplayManaCost(ItemStack item, Player player) {
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), item) > 0) {
			return "5";
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), item) > 0) {
			return "10";
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), item) > 0) {
			return "20";
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), item) > 0) {
			return "5";
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), item) > 0) {
			return "1";
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.NECROMANCY.get(), item) > 0) {
			return "4";
		}
		return "5";
	}

	@Override
	public int getManaCost(ItemStack item, Player player) {
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), item) > 0) {
			return 1;
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), item) > 0) {
			return 1;
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), item) > 0) {
			return 10;
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), item) > 0) {
			return 20;
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), item) > 0) {
			if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getItemInHand(player.getUsedItemHand()) == item)
				return 5;
			else return 1;
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.NECROMANCY.get(), item) > 0) {
			return 4;
		}
		return 5;
	}

	public Component getManaCostAdditionalLine(ItemStack item) {
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), item) > 0) {
			return Component.translatable("tooltip.rpgworldmod.cost_per_second").withStyle(ChatFormatting.BLUE);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), item) > 0) {
			return Component.translatable("tooltip.rpgworldmod.plus_cost_per_block_destroyed", "1").withStyle(ChatFormatting.BLUE);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), item) > 0) {
			return Component.translatable("tooltip.rpgworldmod.cost_per_second").withStyle(ChatFormatting.BLUE);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), item) > 0) {
			return Component.translatable("tooltip.rpgworldmod.double_cost_number", "5").withStyle(ChatFormatting.BLUE);
		}
		return Component.literal("");
	}

	@Override
	public InteractionResult useOn(UseOnContext pContext) {
		ItemStack stack = pContext.getItemInHand();
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), stack) > 0) {
			return tryStartAlteration(pContext, stack);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0) {
			return tryPlaceCobblestone(pContext, stack);
		}
		return super.useOn(pContext);
	}

	private InteractionResult tryPlaceCobblestone(UseOnContext pContext, ItemStack stack) {
		BlockPlaceContext placeContext = new BlockPlaceContext(pContext);

		if (!placeContext.canPlace()) {
			return InteractionResult.FAIL;
		}

		BlockState state = Blocks.COBBLESTONE.getStateForPlacement(placeContext);
		if (state == null) {
			return InteractionResult.FAIL;
		}

		Player player = placeContext.getPlayer();
		CollisionContext collisionContext = player == null
				? CollisionContext.empty()
				: CollisionContext.of(player);

		if (!state.canSurvive(placeContext.getLevel(), placeContext.getClickedPos())
				|| !placeContext.getLevel().isUnobstructed(state, placeContext.getClickedPos(), collisionContext)) {
			return InteractionResult.FAIL;
		}

		if (player != null && !player.getAbilities().instabuild) {
			int manaCost = getManaCost(stack, player);
			if (placeContext.getLevel().isClientSide) {
				if (ClientManaData.get() < manaCost) {
					return InteractionResult.FAIL;
				}
			} else {
				AtomicBoolean hasMana = new AtomicBoolean(false);
				player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
					hasMana.set(mana.getMana() >= manaCost);
				});
				if (!hasMana.get()) {
					return InteractionResult.FAIL;
				}
			}
		}

		if (!placeContext.getLevel().setBlock(placeContext.getClickedPos(), state, 11)) {
			return InteractionResult.FAIL;
		}

		if (!placeContext.getLevel().isClientSide
				&& player != null && !player.getAbilities().instabuild) {
			int manaCost = getManaCost(stack, player);
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				mana.reduceMana((ServerPlayer) player, manaCost);
			});
		}

		SoundType soundType = state.getSoundType();
		placeContext.getLevel().playSound(player, placeContext.getClickedPos(),
				soundType.getPlaceSound(), SoundSource.BLOCKS,
				(soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);

		placeContext.getLevel().playSound(player, placeContext.getClickedPos(), RPGSounds.BOTTOMLESS_STONE_CONJURE_SMALL.get(),
				SoundSource.BLOCKS, 0.8F,
				0.8F + placeContext.getLevel().getRandom().nextFloat() * 0.4F);

		placeContext.getLevel().gameEvent(GameEvent.BLOCK_PLACE, placeContext.getClickedPos(),
				GameEvent.Context.of(player, state));

		if (player instanceof ServerPlayer serverPlayer) {
			ModAdvancements.SPELL_CONJURATION_ENDER_EYE_TRIGGER.trigger(serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}

	private InteractionResult tryStartAlteration(UseOnContext pContext, ItemStack stack) {
		Level level = pContext.getLevel();
		BlockPos clickedPos = pContext.getClickedPos();
		Player player = pContext.getPlayer();

		if (player == null) {
			return InteractionResult.FAIL;
		}

		BlockState clickedState = level.getBlockState(clickedPos);
		int manaCost = getManaCost(stack, player);


		if (level.isClientSide) {
			if (!player.getAbilities().instabuild && ClientManaData.get() < manaCost) {
				return InteractionResult.FAIL;
			}
			Optional<ItemStack> clientStored = ClientBottomlessStoneData.getStoredTemplate();
			if (clientStored.isEmpty()) {
				level.playSound(player, clickedPos, RPGSounds.BOTTOMLESS_STONE_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
				sendMessage(player, "message.rpgworldmod.bottomless_stone_is_empty");
				return InteractionResult.FAIL;
			}
			if (!(clientStored.get().getItem() instanceof BlockItem bi)) {
				level.playSound(player, clickedPos, RPGSounds.BOTTOMLESS_STONE_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
				sendMessage(player, "message.rpgworldmod.bottomless_stone_not_block");
				return InteractionResult.FAIL;
			}
			if (bi.getBlock() == clickedState.getBlock()) {
				level.playSound(player, clickedPos, RPGSounds.BOTTOMLESS_STONE_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
				sendMessage(player, "message.rpgworldmod.already_same_block");
				return InteractionResult.FAIL;
			}
			if (!canBeMinedWithStoneTool(player, level, clickedPos, clickedState)) {
				level.playSound(player, clickedPos, RPGSounds.BOTTOMLESS_STONE_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
				sendMessage(player, "message.rpgworldmod.cannot_mine_with_stone");
				return InteractionResult.FAIL;
			}
			if (isMultiBlockStructure(bi.getBlock())) {
				level.playSound(player, clickedPos, RPGSounds.BOTTOMLESS_STONE_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
				sendMessage(player, "message.rpgworldmod.unexchangeable_block");
				return InteractionResult.FAIL;
			}
			if (bi.getBlock().defaultBlockState().is(ModTags.Blocks.UNEXCHANGEABLE)) {
				level.playSound(player, clickedPos, RPGSounds.BOTTOMLESS_STONE_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
				sendMessage(player, "message.rpgworldmod.unexchangeable_block");
				return InteractionResult.FAIL;
			}
			return InteractionResult.SUCCESS;
		}

		if (!player.getAbilities().instabuild) {
			AtomicBoolean hasMana = new AtomicBoolean(false);
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				hasMana.set(mana.getMana() >= manaCost);
			});
			if (!hasMana.get()) {
				return InteractionResult.FAIL;
			}
		}


		Optional<ItemStack> storedTemplate = BottomlessStoneItem.getStoredTemplate(player);
		if (storedTemplate.isEmpty()) {
			sendMessage(player, "message.rpgworldmod.bottomless_stone_is_empty");
			return InteractionResult.FAIL;
		}
		if (!(storedTemplate.get().getItem() instanceof BlockItem bi)) {
			sendMessage(player, "message.rpgworldmod.bottomless_stone_not_block");
			return InteractionResult.FAIL;
		}

		if (bi.getBlock() == clickedState.getBlock()) {
			sendMessage(player, "message.rpgworldmod.already_same_block");
			return InteractionResult.FAIL;
		}

		if (!canBeMinedWithStoneTool(player, level, clickedPos, clickedState)) {
			sendMessage(player, "message.rpgworldmod.cannot_mine_with_stone");
			return InteractionResult.FAIL;
		}

		if (isMultiBlockStructure(bi.getBlock())) {
			sendMessage(player, "message.rpgworldmod.unexchangeable_block");
			return InteractionResult.FAIL;
		}

		if (bi.getBlock().defaultBlockState().is(ModTags.Blocks.UNEXCHANGEABLE)) {
			sendMessage(player, "message.rpgworldmod.unexchangeable_block");
			return InteractionResult.FAIL;
		}

		if (!player.getAbilities().instabuild) {
			if (player instanceof ServerPlayer serverPlayer) {
				player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
					mana.reduceMana(serverPlayer, manaCost);
				});
			}
		}


		PlayerUseData data = getOrCreatePlayerData(player.getUUID(), level.getGameTime());

		data.chainReactionQueue.clear();
		data.chainReactionVisited.clear();
		data.chainReactionQueue.add(clickedPos.immutable());
		data.chainReactionOriginalState = clickedState;
		data.chainReactionStoredTemplate = storedTemplate.get().copyWithCount(1);
		data.chainReactionManaCost = 1;
		data.chainReactionActive = true;
		data.chainReactionBlockCount = 0;
		data.lastChainReactionTick = -1;

		level.playSound(null, clickedPos, RPGSounds.SPELL_ALTERATION_CAST.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

		if (player instanceof ServerPlayer serverPlayer) {
			ModAdvancements.SPELL_ALTERATION_ENDER_EYE_TRIGGER.trigger(serverPlayer);
		}

		return InteractionResult.SUCCESS;
	}

	@Nullable
	public BlockPos computeConjurationTarget(Player player) {
		if (player == null) return null;
		Level level = player.level();

		double reach = player.getBlockReach();
		Vec3 eyePos = player.getEyePosition(1.0F);
		Vec3 lookVec = player.getViewVector(1.0F).normalize();
		Vec3 endPos = eyePos.add(lookVec.scale(reach));

		BlockHitResult hit = level.clip(new ClipContext(
				eyePos, endPos,
				ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE,
				player
		));

		BlockPos targetPos;
		if (hit.getType() == HitResult.Type.BLOCK) {
			targetPos = hit.getBlockPos().relative(hit.getDirection());
		} else {
			targetPos = BlockPos.containing(endPos.x, endPos.y, endPos.z);
		}

		if (isValidConjurationTarget(level, player, targetPos)) {
			return targetPos;
		}

		if (isBlockedByEntity(level, player, targetPos)) {
			BlockPos closer = findCloserConjurationTarget(level, player, eyePos, targetPos);
			return closer;
		}

		return null;
	}

	private boolean isBlockedByEntity(Level level, Player player, BlockPos pos) {
		BlockState cobbleState = Blocks.COBBLESTONE.defaultBlockState();
		CollisionContext ctx = player == null ? CollisionContext.empty() : CollisionContext.of(player);
		return !level.isUnobstructed(cobbleState, pos, ctx);
	}

	@Nullable
	private BlockPos findCloserConjurationTarget(Level level, Player player, Vec3 eyePos, BlockPos startPos) {
		Vec3 startCenter = Vec3.atCenterOf(startPos);
		Vec3 toEye = eyePos.subtract(startCenter);
		double dist = toEye.length();
		if (dist < 0.001) return null;

		Vec3 dir = toEye.scale(1.0 / dist);

		double step = 0.25;
		BlockPos lastChecked = startPos;
		for (double t = step; t < dist; t += step) {
			Vec3 p = startCenter.add(dir.scale(t));
			BlockPos candidate = BlockPos.containing(p.x, p.y, p.z);
			if (candidate.equals(lastChecked)) continue;
			lastChecked = candidate;

			if (isValidConjurationTarget(level, player, candidate)) {
				return candidate;
			}
		}
		return null;
	}

	public boolean isValidConjurationTarget(Level level, Player player, BlockPos pos) {
		if (pos == null) return false;

		BlockState existingState = level.getBlockState(pos);
		if (!existingState.canBeReplaced()) return false;

		BlockState cobbleState = Blocks.COBBLESTONE.defaultBlockState();
		CollisionContext ctx = player == null ? CollisionContext.empty() : CollisionContext.of(player);
		if (!level.isUnobstructed(cobbleState, pos, ctx)) return false;

		return cobbleState.canSurvive(level, pos);
	}

	public InteractionResultHolder<ItemStack> handleConjurationLMBClient(Player player, ItemStack stack) {
		BlockPos targetPos = computeConjurationTarget(player);
		if (targetPos == null) {
			return InteractionResultHolder.fail(stack);
		}
		ModMessages.sendToServer(new SummonCobblestonePacket(player.getId(), targetPos));
		return InteractionResultHolder.success(stack);
	}

	public InteractionResultHolder<ItemStack> summonCobblestone(ServerPlayer player, ItemStack stack, BlockPos targetPos) {
		if (player == null || stack == null || targetPos == null) {
			return InteractionResultHolder.fail(stack);
		}

		ServerLevel level = player.serverLevel();

		double reach = player.getBlockReach();
		Vec3 eyePos = player.getEyePosition(1.0F);
		AABB blockBox = new AABB(targetPos);
		double cx = Mth.clamp(eyePos.x, blockBox.minX, blockBox.maxX);
		double cy = Mth.clamp(eyePos.y, blockBox.minY, blockBox.maxY);
		double cz = Mth.clamp(eyePos.z, blockBox.minZ, blockBox.maxZ);
		double distSq = eyePos.distanceToSqr(cx, cy, cz);
		double maxDist = reach + 1.5;
		if (distSq > maxDist * maxDist) {
			return InteractionResultHolder.fail(stack);
		}

		if (!isValidConjurationTarget(level, player, targetPos)) {
			return InteractionResultHolder.fail(stack);
		}

		int manaCost = getManaCost(stack, player);
		if (!player.getAbilities().instabuild) {
			AtomicBoolean hasMana = new AtomicBoolean(false);
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				hasMana.set(mana.getMana() >= manaCost);
			});
			if (!hasMana.get()) {
				return InteractionResultHolder.fail(stack);
			}
		}

		BlockState state = Blocks.COBBLESTONE.defaultBlockState();
		if (!level.setBlock(targetPos, state, 11)) {
			return InteractionResultHolder.fail(stack);
		}

		if (!player.getAbilities().instabuild) {
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				mana.reduceMana(player, manaCost);
			});
		}

		level.playSound(null, targetPos, RPGSounds.BOTTOMLESS_STONE_CONJURE_BIG.get(),
				SoundSource.BLOCKS, 1.0F, 1.0F);
		SoundType soundType = state.getSoundType();
		level.playSound(null, targetPos,
				soundType.getPlaceSound(), SoundSource.BLOCKS,
				(soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
		level.gameEvent(GameEvent.BLOCK_PLACE, targetPos, GameEvent.Context.of(player, state));
		player.swing(player.getUsedItemHand());

		long castId = System.currentTimeMillis();
		ModMessages.sendToNearbyPlayers(
				new S2CRenderWhiteBlocksPacket(castId, List.of(targetPos)),
				level,
				targetPos,
				64.0
		);

		ModAdvancements.SPELL_CONJURATION_ENDER_EYE_TRIGGER.trigger(player);

		return InteractionResultHolder.success(stack);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);

		if (!hasAnyEnchant(itemstack)) {
			return InteractionResultHolder.fail(itemstack);
		}

		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), itemstack) > 0) {
			return InteractionResultHolder.fail(itemstack);
		}

		if (!level.isClientSide) {
			if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.NECROMANCY.get(), itemstack) > 0) {
				return handleNecromancy(level, player, itemstack);
			}

			if (!canUse(player, itemstack)) {
				return InteractionResultHolder.fail(itemstack);
			}

			PlayerUseData data = getOrCreatePlayerData(player.getUUID(), level.getGameTime());
			data.startTime = level.getGameTime();
			data.useTicks = 0;
			data.lastManaTick = 0;
			data.breathProgress = 0;
			data.lastBreathTargetPos = null;
			data.active = true;
			data.nearestCrystalId = null;
			data.wasCrystalAliveLastTick = false;

			startEnchantmentSounds(level, player, itemstack);
			player.startUsingItem(hand);
		} else {
			if (!canUseClient(player, itemstack)) {
				return InteractionResultHolder.fail(itemstack);
			}
			if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.NECROMANCY.get(), itemstack) > 0) {
				return InteractionResultHolder.success(itemstack);
			}
			player.startUsingItem(hand);
		}

		return InteractionResultHolder.consume(itemstack);
	}

	public boolean hasAnyEnchant(ItemStack stack) {
		return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0 ||
				EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.NECROMANCY.get(), stack) > 0;
	}

	private InteractionResultHolder<ItemStack> handleNecromancy(Level level, Player player, ItemStack stack) {
		if (!player.getAbilities().instabuild) {
			int amp = getManaCost(stack, player);
			if (Mth.ceil(player.getHealth()) < amp) {
				return InteractionResultHolder.pass(stack);
			}
			if (player.getMaxHealth() <= amp) {
				player.hurt(ModDamageTypes.getDamageSource(player.level(), ModDamageTypes.NECROSIS), Float.MAX_VALUE);
			} else {
				player.hurt(ModDamageTypes.getDamageSource(player.level(), ModDamageTypes.NECROSIS), amp);
				if (player.hasEffect(ModEffects.NECROSIS.get()))
					amp += 1 + player.getEffect(ModEffects.NECROSIS.get()).getAmplifier();
				MobEffectInstance necrosis = new MobEffectInstance(ModEffects.NECROSIS.get(), 1200, amp - 1);
				necrosis.setCurativeItems(new ArrayList<>());
				player.addEffect(necrosis);
			}
		}
		player.getCooldowns().addCooldown(this, 15);
		level.playSound(null, player.blockPosition(),
				SoundEvents.ENDER_CHEST_OPEN,
				SoundSource.PLAYERS, 1.0F, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F
		);
		level.playSound(null, player.blockPosition(),
				RPGSounds.SPELL_NECROMANCY_CAST.get(),
				SoundSource.PLAYERS, 1.0F, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F
		);
		player.gameEvent(GameEvent.ENTITY_DAMAGE, player);
		player.level().gameEvent(player, GameEvent.CONTAINER_OPEN, player.blockPosition());
		if (player instanceof ServerPlayer serverPlayer) {
			ModAdvancements.SPELL_NECROMANCY_ENDER_EYE_TRIGGER.trigger(serverPlayer);
		}
		player.openMenu(new SimpleMenuProvider(
				(id, inv, p) -> ChestMenu.threeRows(id, inv, player.getEnderChestInventory()),
				Component.translatable("container.enderchest")
		));
		return InteractionResultHolder.success(stack);
	}

	private boolean canUse(Player player, ItemStack stack) {
		if (player.getAbilities().instabuild) return true;
		if (usesHealthInsteadOfMana(stack)) {
			return Mth.ceil(player.getHealth()) >= getManaCost(stack, player);
		} else {
			AtomicBoolean result = new AtomicBoolean(false);
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				if (mana.getMana() >= getManaCost(stack, player)) {
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), stack) == 0
							&& EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) == 0) {
						mana.reduceMana((ServerPlayer) player, getManaCost(stack, player));
					}
					if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0)
						result.set(mana.getMana() >= 5);
					else result.set(true);
				}
			});
			return result.get();
		}
	}

	private boolean canUseClient(Player player, ItemStack stack) {
		if (player.getAbilities().instabuild) return true;
		if (usesHealthInsteadOfMana(stack)) {
			return Mth.ceil(player.getHealth()) >= getManaCost(stack, player);
		} else {
			if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0)
				return ClientManaData.get() >= 5;
			return ClientManaData.get() >= getManaCost(stack, player);
		}
	}

	private void startEnchantmentSounds(Level level, Player player, ItemStack stack) {
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_DESTRUCTION_ENDER_EYE_START.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
			player.gameEvent(GameEvent.ENTITY_INTERACT, player);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_ALTERATION_START.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
			player.gameEvent(GameEvent.ENTITY_INTERACT, player);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_RESTORATION_START.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
			player.gameEvent(GameEvent.ENTITY_INTERACT, player);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_ILLUSION_START.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.BOTTOMLESS_STONE_CONJURE_START.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
	}

	public void cast(Player player, LivingEntity target, ItemStack item) {
		AtomicBoolean hasEnoughMana = new AtomicBoolean(true);
		if (!player.getAbilities().instabuild) {
			player.getCapability(PlayerManaProvider.PLAYER_MANA).ifPresent(mana -> {
				if (mana.getMana() < getManaCost(item, player)) {
					hasEnoughMana.set(false);
				} else {
					mana.reduceMana((ServerPlayer) player, getManaCost(item, player));
				}
			});
		}
		player.getCooldowns().addCooldown(item.getItem(), 15);
		player.swing(player.getUsedItemHand());
		if (hasEnoughMana.get()) {
			MobEffectInstance mobeffectinstance = new MobEffectInstance(ModEffects.PARANOIA.get(), 400);
			target.addEffect(mobeffectinstance);
			if (player instanceof ServerPlayer serverPlayer)
				ModAdvancements.SPELL_ILLUSION_ENDER_EYE_TRIGGER.trigger(serverPlayer);
			player.level().playSound(null,
					player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_ILLUSION_CAST.get(),
					SoundSource.PLAYERS, 1.0F, 1.0F
			);
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
		if (livingEntity instanceof Player player) {
			UUID playerId = player.getUUID();

			if (!level.isClientSide) {
				PlayerUseData data = getPlayerUseData(playerId);
				if (data != null) {
					data.active = false;
				}
				stopEnchantmentSounds(level, player, stack);
			} else {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ConjurationPreviewRenderHandler::clear);
				ModMessages.sendToServer(new UpdateItemTagMessage(player.getId(), stack));
			}
		}
		super.releaseUsing(stack, level, livingEntity, timeCharged);
	}

	private void stopEnchantmentSounds(Level level, Player player, ItemStack stack) {
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.DESTRUCTION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_DESTRUCTION_ENDER_EYE_STOP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ALTERATION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_ALTERATION_STOP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.RESTORATION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_RESTORATION_STOP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.ILLUSION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.SPELL_ILLUSION_STOP.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		if (EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.CONJURATION.get(), stack) > 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					RPGSounds.BOTTOMLESS_STONE_CONJURE_END.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		if (stack.getEnchantmentLevel(ModEnchantments.NECROMANCY.get()) > 0) return 0;
		return 72000;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean held) {
		super.inventoryTick(stack, level, entity, slot, held);

		if (level.isClientSide) {
			boolean using = entity instanceof LivingEntity living && living.getUseItem().equals(stack);
			int useTime = getUseTime(stack);
			CompoundTag tag = stack.getOrCreateTag();
			if (tag.getInt("PrevUseTime") != tag.getInt("UseTime")) {
				tag.putInt("PrevUseTime", getUseTime(stack));
			}
			if (using && useTime < 5.0F) setUseTime(stack, useTime + 1);
			if (!using && useTime > 0.0F) setUseTime(stack, useTime - 1);
		}
	}

	@Override
	public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
		super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);
		if (pLevel instanceof ServerLevel serverLevel
				&& pLivingEntity instanceof ServerPlayer serverPlayer) {
			processPlayerUsageStatic(serverLevel, serverPlayer);
		}
		if (pLivingEntity instanceof Player player && pLevel.isClientSide) {
			if (getEnchantmentLevel(pStack, ModEnchantments.CONJURATION.get()) > 0) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
					BlockPos target = computeConjurationTarget(player);
					ConjurationPreviewRenderHandler.setPreviewPos(target);
				});
			} else {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
						ConjurationPreviewRenderHandler.clear());
			}
			if (getEnchantmentLevel(pStack, ModEnchantments.DESTRUCTION.get()) > 0) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
						spawnDestructionParticles(pLevel, player)
				);
			}
		}
	}

	private Vec3 getMuzzlePositionForParticles(Player player) {
		Minecraft mc = Minecraft.getInstance();
		boolean firstPerson = mc.options.getCameraType().isFirstPerson();
		InteractionHand usedHand = player.getUsedItemHand();
		boolean mainHand = usedHand == InteractionHand.MAIN_HAND;
		HumanoidArm arm = mainHand ? player.getMainArm() : player.getMainArm().getOpposite();
		int side = arm == HumanoidArm.LEFT ? -1 : 1;

		if (player == mc.player && firstPerson) {
			Camera camera = mc.gameRenderer.getMainCamera();
			Vec3 cameraPos = camera.getPosition();
			double scale = 1000.0 / mc.getEntityRenderDispatcher().options.fov().get().intValue();
			Vec3 nearPoint = camera.getNearPlane().getPointOnPlane(side * 0.35F, -0.25F);
			nearPoint = nearPoint.scale(scale);
			return cameraPos.add(nearPoint);
		} else {
			float yBodyRot = Mth.lerp(1.0F, player.yBodyRotO, player.yBodyRot);
			double armOffsetX = player.getBbWidth() * -0.5 * side;
			double armOffsetY = player.getBbHeight() * 0.8;
			Vec3 offset = new Vec3(armOffsetX, armOffsetY, 0).yRot((float) Math.toRadians(-yBodyRot));
			Vec3 viewVec = player.getViewVector(1.0F).normalize().scale(1.5);
			return player.position().add(offset).add(viewVec);
		}
	}

	private void spawnDestructionParticles(Level level, Player player) {
		Vec3 lookVec = player.getLookAngle().normalize();
		Vec3 muzzlePos = getMuzzlePositionForParticles(player);
		RandomSource random = level.random;

		ClipContext context = new ClipContext(
				muzzlePos,
				muzzlePos.add(lookVec.scale(MAX_BREATH_DISTANCE)),
				ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE,
				player
		);
		BlockHitResult result = level.clip(context);

		double maxDist = MAX_BREATH_DISTANCE;
		if (result.getType() == HitResult.Type.BLOCK) {
			maxDist = muzzlePos.distanceTo(result.getLocation());

			if (maxDist < 0.5) return;
		}

		double baseSpeed = MAX_BREATH_DISTANCE / 8.5 * 15 * 0.03;
		double speedFactor = baseSpeed * (0.8 + random.nextDouble() * 0.4);

		int particleCount = 3 + random.nextInt(3);

		for (int i = 0; i < particleCount; i++) {
			double distFactor = random.nextDouble();
			double distAlong = maxDist * distFactor;
			Vec3 pos = muzzlePos.add(lookVec.scale(distAlong));

			Vec3 up = new Vec3(0, 1, 0);
			Vec3 right = lookVec.cross(up).normalize();
			if (right.lengthSqr() < 0.1) {
				right = new Vec3(1, 0, 0);
			}
			Vec3 upReal = right.cross(lookVec).normalize();

			double offsetX = (random.nextDouble() - 0.5) * 0.6;
			double offsetY = (random.nextDouble() - 0.5) * 0.6;
			pos = pos.add(right.scale(offsetX)).add(upReal.scale(offsetY));

			double velX = lookVec.x * speedFactor + (random.nextDouble() - 0.5) * 0.05;
			double velY = lookVec.y * speedFactor + (random.nextDouble() - 0.5) * 0.05;
			double velZ = lookVec.z * speedFactor + (random.nextDouble() - 0.5) * 0.05;

			level.addParticle(ParticleTypes.DRAGON_BREATH,
					pos.x, pos.y, pos.z,
					velX, velY, velZ);
		}
	}

	public String getFirstPredicate(ItemStack item) {
		return Minecraft.getInstance().options.keyShift.getKey().getDisplayName().getString();
	}

	public String getSecondPredicate(ItemStack item) {
		return Minecraft.getInstance().options.keyAttack.getKey().getDisplayName().getString();
	}

	public boolean hasControls(ItemStack item) {
		return item.getEnchantmentLevel(ModEnchantments.ILLUSION.get()) > 0
				|| item.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) > 0;
	}

	public boolean useOutlineEffect(ItemStack stack, Entity entity) {
		return true;
	}

	@Override
	public float get1YOffset(ItemStack stack, Entity entity) {
		return 0.2F;
	}

	@Override
	public float get1XOffset(ItemStack stack, Entity entity) {
		return 0.2F;
	}

	@Override
	public float getSize(ItemStack stack, Entity entity) {
		return 0.15F;
	}

	@Override
	public float get1Size(ItemStack stack, Entity entity) {
		return 0.3F;
	}

	@Override
	public float getZOffset(ItemStack stack, Entity entity) {
		return 0.05F;
	}

	@Override
	public float getZ(ItemStack stack, Entity entity) {
		return -0.15F;
	}

	@Override
	public String getTexture(ItemStack stack, Entity entity) {
		return isPlayerUsingStack(stack, entity)
				? "textures/entity/spells/bottomless_gradient"
				: "textures/entity/spells/bottomless_gradient_animated";
	}

	@Override
	public String getTopTexture(ItemStack stack, Entity entity) {
		return isPlayerUsingStack(stack, entity)
				? "textures/entity/spells/bottomless"
				: "textures/entity/spells/transparent";
	}

	@Override
	public boolean useOutlineAnimatedEffect(ItemStack stack, Entity entity) {
		return !isPlayerUsingStack(stack, entity);
	}

	@Override
	public int getOutlineAnimationLength(ItemStack stack, Entity entity) {
		return 129;
	}

	@Override
	public int getOutlineAnimationSpeed(ItemStack stack, Entity entity) {
		return 1;
	}

	@Override
	public float getOutlineFrameV(int frame, ItemStack stack, Entity entity) {
		return frame / 192.0f;
	}

	@Override
	public float getOutlineFrameVHeight(ItemStack stack, Entity entity) {
		return 64.0f / 192.0f;
	}

	@Override
	public float getOutlineTopFrameV(int frame, ItemStack stack, Entity entity) {
		return frame / 129.0f;
	}

	@Override
	public float getOutlineTopFrameVHeight(ItemStack stack, Entity entity) {
		return 1.0f / 129.0f;
	}

	@Override
	public String getOutlineOverlayTexture(ItemStack stack, Entity entity) {
		return isPlayerUsingStack(stack, entity)
				? null
				: "textures/entity/spells/bottomless_overlay";
	}

	public static class PlayerUseData {
		public final List<UUID> ownedClouds = new ArrayList<>();
		public final List<BlockPos> chainReactionQueue = new ArrayList<>();
		public final Set<BlockPos> chainReactionVisited = new HashSet<>();
		private final UUID playerId;
		public BlockPos lastBreathTargetPos;
		public int breathProgress;
		public boolean active;
		public UUID nearestCrystalId;
		public long lastHealGameTime;
		public boolean wasCrystalAliveLastTick;
		public BlockState chainReactionOriginalState;
		public ItemStack chainReactionStoredTemplate = ItemStack.EMPTY;
		public int chainReactionManaCost = 1;
		public boolean chainReactionActive = false;
		public int chainReactionBlockCount = 0;
		public long lastChainReactionTick = -1;
		private long startTime;
		private int useTicks;
		private int lastManaTick;

		public PlayerUseData(UUID playerId, long startTime) {
			this.playerId = playerId;
			this.startTime = startTime;
			this.useTicks = 0;
			this.lastManaTick = 0;
			this.breathProgress = 0;
			this.lastBreathTargetPos = null;
			this.active = true;
			this.nearestCrystalId = null;
			this.lastHealGameTime = 0;
			this.wasCrystalAliveLastTick = false;
		}

		public void tick() {
			useTicks++;
		}

		public boolean shouldConsumeMana(ItemStack item, Level level) {
			int tick = 4;
			if (item.getEnchantmentLevel(ModEnchantments.ALTERATION.get()) > 0) tick = 4;
			if (item.getEnchantmentLevel(ModEnchantments.RESTORATION.get()) > 0) tick = 4;
			if (item.getEnchantmentLevel(ModEnchantments.DESTRUCTION.get()) > 0) tick = 4;
			if (item.getEnchantmentLevel(ModEnchantments.ILLUSION.get()) > 0
					|| item.getEnchantmentLevel(ModEnchantments.NECROMANCY.get()) > 0
					|| item.getEnchantmentLevel(ModEnchantments.CONJURATION.get()) > 0)
				return false;
			if (useTicks - lastManaTick >= tick) {
				lastManaTick = useTicks;
				return true;
			}
			return false;
		}
	}
}