package net.dainplay.rpgworldmod.block.custom;

import net.dainplay.rpgworldmod.block.entity.ModBlockEntities;
import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.dainplay.rpgworldmod.item.ModItems;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
	protected static final VoxelShape SHAPE_0 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 8.0D, 15.0D);
	protected static final VoxelShape SHAPE_1 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 10.0D, 15.0D);
	protected static final VoxelShape SHAPE_2 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 12.0D, 15.0D);
	protected static final VoxelShape SHAPE_3 = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
	public static final int MAX_STAGE = 3;

	public CoilcarrotBlock(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter pLevel, BlockPos pPos, BlockState pState) {
		return new ItemStack(ModItems.COILCARROT.get());
	}

	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		BlockEntity be = pLevel.getBlockEntity(pPos);
		if (be instanceof CoilcarrotBlockEntity coil) {
			switch (coil.getStage()) {
				case 0: return SHAPE_0;
				case 1: return SHAPE_1;
				case 2: return SHAPE_2;
				case 3: return SHAPE_3;
			}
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
		return null;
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
			if (be instanceof CoilcarrotBlockEntity coil && coil.canClick(clickedSide)) {
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		}

		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof CoilcarrotBlockEntity coil)) {
			return InteractionResult.PASS;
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

	private static void spawnDiggingParticles(ServerLevel level, BlockPos pos) {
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

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(STAGE);
	}
}