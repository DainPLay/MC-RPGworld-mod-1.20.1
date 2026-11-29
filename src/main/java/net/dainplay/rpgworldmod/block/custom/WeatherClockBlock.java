package net.dainplay.rpgworldmod.block.custom;

import net.dainplay.rpgworldmod.block.entity.ModBlockEntities;
import net.dainplay.rpgworldmod.block.entity.custom.WeatherClockBlockEntity;
import net.dainplay.rpgworldmod.data.ModAdvancements;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.dainplay.rpgworldmod.util.WeatherChunkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WeatherClockBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
	public static final BooleanProperty BROKEN = BooleanProperty.create("broken");
	public static final IntegerProperty WEATHER = IntegerProperty.create("weather", 1, 4);

	private static final VoxelShape NORTH_SHAPE = Block.box(1.0D, 1.0D, 14.0D, 15.0D, 15.0D, 16.0D);
	private static final VoxelShape SOUTH_SHAPE = Block.box(1.0D, 1.0D, 0.0D, 15.0D, 15.0D, 2.0D);
	private static final VoxelShape EAST_SHAPE = Block.box(0.0D, 1.0D, 1.0D, 2.0D, 15.0D, 15.0D);
	private static final VoxelShape WEST_SHAPE = Block.box(14.0D, 1.0D, 1.0D, 16.0D, 15.0D, 15.0D);

	public WeatherClockBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(ACTIVE, Boolean.FALSE)
				.setValue(BROKEN, Boolean.FALSE)
				.setValue(WEATHER, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ACTIVE, BROKEN, WEATHER);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case SOUTH -> SOUTH_SHAPE;
			case EAST -> EAST_SHAPE;
			case WEST -> WEST_SHAPE;
			default -> NORTH_SHAPE;
		};
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState();
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();

		for (Direction direction : context.getNearestLookingDirections()) {
			if (direction.getAxis().isHorizontal()) {
				Direction facing = direction.getOpposite();
				state = state.setValue(FACING, facing);
				if (state.canSurvive(level, pos)) {
					boolean broken = level.dimension() != Level.OVERWORLD;
					boolean active = !broken && level.hasNeighborSignal(pos);
					return state.setValue(ACTIVE, active).setValue(BROKEN, broken);
				}
			}
		}
		return null;
	}


	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		if (level.isClientSide || state.getValue(BROKEN)) return;
		if (level.dimension() != Level.OVERWORLD) {
			level.scheduleTick(pos, this, 1);
			return;
		}

		WeatherChunkManager manager = WeatherChunkManager.get(level);
		int weather = state.getValue(WEATHER);
		boolean active = state.getValue(ACTIVE);

		manager.addClock(pos, weather, active, level.dimension());

		boolean isNewClock = !(oldState.getBlock() instanceof WeatherClockBlock);
		if (isNewClock) {


			manager.syncWeatherFromClock(pos, weather, level.dimension(), (ServerLevel) level, true);
		}
		manager.notifyChanged((ServerLevel) level);
	}


	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (level.isClientSide || level.dimension() != Level.OVERWORLD) return;

		WeatherChunkManager manager = WeatherChunkManager.get(level);
		List<BlockPos> changes = manager.takePendingSyncChanges(pos);
		if (!changes.isEmpty() && placer instanceof ServerPlayer player) {
			ModAdvancements.SYNC_WEATHER_CLOCK_TRIGGER.trigger(player);
		}
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
		if (!level.isClientSide && level.dimension() == Level.OVERWORLD
				&& !(newState.getBlock() instanceof WeatherClockBlock)) {
			WeatherChunkManager manager = WeatherChunkManager.get(level);
			manager.removeClock(pos, level.dimension());
			manager.notifyChanged((ServerLevel) level);
		}
		super.onRemove(state, level, pos, newState, isMoving);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.dimension() != Level.OVERWORLD) {
			if (!state.getValue(BROKEN)) {
				level.setBlock(pos, state.setValue(BROKEN, true).setValue(ACTIVE, false), Block.UPDATE_ALL);
			}
			return;
		}

		if (state.getValue(BROKEN)) return;

		if (!(level.getBlockEntity(pos) instanceof WeatherClockBlockEntity clock)) return;

		long lastChange = clock.getLastWeatherChangeTick();
		if (lastChange < 0L) return;

		long elapsed = level.getGameTime() - lastChange;

		if (elapsed < WeatherClockBlockEntity.ANIMATION_DURATION_TICKS) {
			level.scheduleTick(pos, this,
					(int) (WeatherClockBlockEntity.ANIMATION_DURATION_TICKS - elapsed));
		} else {
			level.playSound(null, pos, RPGSounds.WEATHER_CLOCK_DING.get(),
					SoundSource.BLOCKS, 2f, (level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F);
			clock.setLastWeatherChangeTick(-1L);
		}
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction facing = state.getValue(FACING);
		BlockPos supportPos = pos.relative(facing.getOpposite());
		return canSupportCenter(level, supportPos, facing);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
								  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		Direction facing = state.getValue(FACING);
		if (direction == facing.getOpposite() && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
								BlockPos fromPos, boolean isMoving) {
		if (level.isClientSide) return;

		boolean shouldBeActive = !state.getValue(BROKEN) && level.hasNeighborSignal(pos);
		if (state.getValue(ACTIVE) != shouldBeActive) {
			level.setBlock(pos, state.setValue(ACTIVE, shouldBeActive), Block.UPDATE_ALL);

		}
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
								 InteractionHand hand, BlockHitResult hit) {
		if (state.getValue(BROKEN)) return InteractionResult.PASS;
		if (level.isClientSide) return InteractionResult.SUCCESS;

		int weather = state.getValue(WEATHER);
		int next = player.isShiftKeyDown()
				? (weather <= 1 ? 4 : weather - 1)
				: (weather >= 4 ? 1 : weather + 1);

		level.setBlock(pos, state.setValue(WEATHER, next), Block.UPDATE_ALL);

		switch (next) {
			case 1 -> level.playSound(null, pos, RPGSounds.WEATHER_CLOCK_SWITCH_1.get(), SoundSource.BLOCKS, 0.4f, 1f);
			case 2 -> level.playSound(null, pos, RPGSounds.WEATHER_CLOCK_SWITCH_2.get(), SoundSource.BLOCKS, 0.4f, 1f);
			case 3 -> level.playSound(null, pos, RPGSounds.WEATHER_CLOCK_SWITCH_3.get(), SoundSource.BLOCKS, 0.4f, 1f);
			case 4 -> level.playSound(null, pos, RPGSounds.WEATHER_CLOCK_SWITCH_4.get(), SoundSource.BLOCKS, 0.4f, 1f);
		}

		if (level.getBlockEntity(pos) instanceof WeatherClockBlockEntity clock) {
			clock.setLastWeatherChangeTick(level.getGameTime());
			level.scheduleTick(pos, this, WeatherClockBlockEntity.ANIMATION_DURATION_TICKS);
		}

		if (level.dimension() == Level.OVERWORLD) {
			WeatherChunkManager manager = WeatherChunkManager.get(level);


			manager.addClock(pos, next, state.getValue(ACTIVE), level.dimension());

			List<BlockPos> changed = manager.syncWeatherFromClock(
					pos, next, level.dimension(), (ServerLevel) level);
			manager.notifyChanged((ServerLevel) level);

			if (!changed.isEmpty() && player instanceof ServerPlayer serverPlayer) {
				ModAdvancements.SYNC_WEATHER_CLOCK_TRIGGER.trigger(serverPlayer);
			}
		}

		return InteractionResult.SUCCESS;
	}


	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WeatherClockBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
																  BlockEntityType<T> type) {
		if (type != ModBlockEntities.WEATHER_CLOCK_BLOCK_ENTITY.get()) {
			return null;
		}
		if (level.isClientSide) {
			return (lvl, pos, st, be) -> {
				if (be instanceof WeatherClockBlockEntity clock) {
					WeatherClockBlockEntity.clientTick(lvl, pos, st, clock);
				}
			};
		}
		return null;
	}
}