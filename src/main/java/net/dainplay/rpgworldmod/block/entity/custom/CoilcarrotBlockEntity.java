package net.dainplay.rpgworldmod.block.entity.custom;

import net.dainplay.rpgworldmod.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

public class CoilcarrotBlockEntity extends BlockEntity {

	public static final int ANIMATION_DURATION_TICKS = 10;
	public static final int MAX_STAGE = 3;

	private int stage = 0;
	private Direction expectedDirection = null;

	private float prevAnimationProgress = 1f;
	private float animationProgress = 1f;

	public CoilcarrotBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COILCARROTS_BLOCK_ENTITY.get(), pos, state);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, CoilcarrotBlockEntity be) {
		be.prevAnimationProgress = be.animationProgress;
		if (be.animationProgress < 1f) {
			be.animationProgress = Math.min(1f,
					be.animationProgress + 1f / ANIMATION_DURATION_TICKS);
		}
	}

	public int getStage() {
		return stage;
	}

	public float getPrevAnimationProgress() {
		return prevAnimationProgress;
	}

	public float getAnimationProgress() {
		return animationProgress;
	}

	public float getRotationStart() {
		return stage > 0 ? (stage - 1) * 90f : 0f;
	}

	public float getRotationEnd() {
		return stage * 90f;
	}

	public float getOffsetStart() {
		return stage > 0 ? -2f / 16f : 0f;
	}

	public float getOffsetEnd() {
		return 0f;
	}

	public boolean canClick(Direction clicked) {
		if (clicked.getAxis().isVertical()) return false;
		if (expectedDirection == null) return true;
		return clicked == expectedDirection;
	}

	public boolean tryClick(Direction clicked) {
		if (!canClick(clicked)) return false;

		if (expectedDirection == null) {
			expectedDirection = clicked;
		}

		if (stage >= MAX_STAGE) {
			return true;
		}

		stage++;
		expectedDirection = getNextClockwise(expectedDirection);

		setChanged();
		if (level != null && !level.isClientSide) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
		return true;
	}

	private Direction getNextClockwise(Direction dir) {
		return switch (dir) {
			case NORTH -> Direction.EAST;
			case EAST -> Direction.SOUTH;
			case SOUTH -> Direction.WEST;
			case WEST -> Direction.NORTH;
			default -> dir;
		};
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putInt("Stage", stage);
		if (expectedDirection != null) {
			tag.putString("ExpectedDirection", expectedDirection.getName());
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		stage = tag.getInt("Stage");
		if (tag.contains("ExpectedDirection")) {
			expectedDirection = Direction.byName(tag.getString("ExpectedDirection"));
		}
	}

	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag tag = new CompoundTag();
		saveAdditional(tag);
		return tag;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
		int oldStage = this.stage;
		CompoundTag tag = pkt.getTag();
		if (tag != null) {
			load(tag);
		}
		if (oldStage != this.stage) {
			animationProgress = 0f;
			prevAnimationProgress = 0f;
		}
	}

	@Override
	public @NotNull ModelData getModelData() {
		return ModelData.EMPTY;
	}
}