package net.dainplay.rpgworldmod.block.custom;

import net.dainplay.rpgworldmod.block.entity.ModBlockEntities;
import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.dainplay.rpgworldmod.data.ModAdvancements;
import net.dainplay.rpgworldmod.entity.projectile.ThrownHurricarrot;
import net.dainplay.rpgworldmod.item.ModItems;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CoilcarrotBlock extends BushBlock implements EntityBlock {
	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
	public static final int MAX_STAGE = 3;
	protected static final VoxelShape SHAPE_0 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 8.0D, 15.0D);
	protected static final VoxelShape SHAPE_1 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 10.0D, 15.0D);
	protected static final VoxelShape SHAPE_2 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 12.0D, 15.0D);
	protected static final VoxelShape SHAPE_3 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);
	private static final int FLEE_RADIUS = 25;

	public CoilcarrotBlock(Properties properties) {
		super(properties);
	}

	public static void spawnDiggingParticles(ServerLevel level, BlockPos pos) {
		BlockState belowState = level.getBlockState(pos.below());
		if (belowState.getRenderShape() == RenderShape.INVISIBLE) {
			belowState = Blocks.DIRT.defaultBlockState();
		}
		BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, belowState);
		level.sendParticles(
				particle,
				pos.getX() + 0.5D, pos.getY() + 0.15D, pos.getZ() + 0.5D,
				20,
				0.3D, 0.05D, 0.3D,
				0.1D
		);
	}

	private static void triggerNearbyFlee(ServerLevel level, BlockPos origin, Player player) {
		boolean playedSound = false;
		for (BlockPos p : BlockPos.betweenClosed(
				origin.offset(-FLEE_RADIUS, -FLEE_RADIUS, -FLEE_RADIUS),
				origin.offset(FLEE_RADIUS, FLEE_RADIUS, FLEE_RADIUS))) {
			if (p.equals(origin)) continue;
			BlockEntity be = level.getBlockEntity(p);
			if (be instanceof CoilcarrotBlockEntity coil && coil.isInacarrot() && !coil.isFleeing()) {
				if (!playedSound) {
					level.playSound(null, origin, RPGSounds.INACARROT_FLEE.get(),
							SoundSource.BLOCKS, 1.0F, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F);
					playedSound = true;
				}
				coil.startFleeing();
				if (player instanceof ServerPlayer serverPlayer) {
					ModAdvancements.FRIGHTEN_INACARROTS_TRIGGER.trigger(serverPlayer);
				}
			}
		}
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter pLevel, BlockPos pPos, BlockState pState) {
		return new ItemStack(ModItems.COILCARROT.get());
	}

	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		BlockEntity be = pLevel.getBlockEntity(pPos);
		if (be instanceof CoilcarrotBlockEntity coil) {
			return switch (coil.getStage()) {
				case 1 -> SHAPE_1;
				case 2 -> SHAPE_2;
				case 3 -> SHAPE_3;
				default -> SHAPE_0;
			};
		}
		return SHAPE_0;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CoilcarrotBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
																  BlockEntityType<T> type) {
		if (type != ModBlockEntities.COILCARROTS_BLOCK_ENTITY.get()) {
			return null;
		}
		if (level.isClientSide) {
			return (lvl, pos, st, be) -> {
				if (be instanceof CoilcarrotBlockEntity coil) {
					CoilcarrotBlockEntity.clientTick(lvl, pos, st, coil);
				}
			};
		}
		return (lvl, pos, st, be) -> {
			if (be instanceof CoilcarrotBlockEntity coil) {
				CoilcarrotBlockEntity.serverTick(lvl, pos, st, coil);
			}
		};
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos,
								 Player player, InteractionHand hand, BlockHitResult hit) {

		Direction clickedSide = hit.getDirection();
		if (clickedSide.getAxis().isVertical()) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide) {
			BlockEntity be = level.getBlockEntity(pos);
			if (be instanceof CoilcarrotBlockEntity coil) {
				if (coil.isInserting()) {
					return InteractionResult.PASS;
				}
				if (coil.isInacarrot() && coil.getStage() >= 1 && coil.canClick(clickedSide)) {
					return InteractionResult.SUCCESS;
				}
				if (coil.canClick(clickedSide)) {
					return InteractionResult.SUCCESS;
				}
			}
			return InteractionResult.PASS;
		}

		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof CoilcarrotBlockEntity coil)) {
			return InteractionResult.PASS;
		}

		if (coil.isInserting()) {
			return InteractionResult.PASS;
		}


		if (coil.isInacarrot() && coil.getStage() >= 1 && coil.canClick(clickedSide)) {
			if (!(level instanceof ServerLevel serverLevel)) {
				return InteractionResult.CONSUME;
			}

			Vec3 spawnPos = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
			ThrownHurricarrot trap = ThrownHurricarrot.createInacarrotTrap(
					level, spawnPos, player, spawnPos);
			level.addFreshEntity(trap);

			level.removeBlock(pos, false);

			return InteractionResult.CONSUME;
		}

		if (!coil.canClick(clickedSide)) {
			return InteractionResult.FAIL;
		}

		boolean isFinalClick = coil.getStage() >= MAX_STAGE;

		if (!coil.tryClick(clickedSide)) {
			return InteractionResult.FAIL;
		}

		if (isFinalClick) {
			level.playSound(null, pos, RPGSounds.COILCARROT_PULL.get(),
					SoundSource.BLOCKS, 1.0F, 1.0F);
			level.destroyBlock(pos, false);
			Block.popResource(level, pos, new ItemStack(ModItems.COILCARROT.get()));
		} else {
			int newStage = coil.getStage();

			float pitch = 0.7F + newStage * 0.2F;
			level.playSound(null, pos, RPGSounds.COILCARROT_DIG.get(),
					SoundSource.BLOCKS, 1.0F, pitch);

			if (level instanceof ServerLevel serverLevel) {
				spawnDiggingParticles(serverLevel, pos);
			}

			level.setBlock(pos, state.setValue(STAGE, newStage), 3);
		}

		return InteractionResult.CONSUME;
	}

	@Override
	public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
							  @Nullable BlockEntity be, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, be, tool);

		if (be instanceof CoilcarrotBlockEntity coil && coil.isInacarrot()) {
			level.playSound(null, pos, RPGSounds.INACARROT_DEATH.get(),
					SoundSource.BLOCKS, 1.0F, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F);

			if (player instanceof ServerPlayer serverPlayer) {
				ModAdvancements.SILVER_INACARROT_TRIGGER.trigger(serverPlayer);
			}

			if (EnchantmentHelper.hasSilkTouch(tool)) {
				Block.popResource(level, pos, new ItemStack(ModItems.HURRICARROT.get()));

				if (player instanceof ServerPlayer serverPlayer) {
					ModAdvancements.GOLDEN_INACARROT_TRIGGER.trigger(serverPlayer);
					ModAdvancements.SILK_TOUCH_INACARROT_TRIGGER.trigger(serverPlayer);
				}
			}
		}

		if (level instanceof ServerLevel serverLevel) {
			triggerNearbyFlee(serverLevel, pos, player);
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}
}