package net.dainplay.rpgworldmod.block.entity.custom;

import net.dainplay.rpgworldmod.block.custom.CoilcarrotBlock;
import net.dainplay.rpgworldmod.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

public class CoilcarrotBlockEntity extends BlockEntity {

	public static final int ANIMATION_DURATION_TICKS = 10;
	public static final int MAX_STAGE = 3;

	public static final int FLEE_ANIMATION_TICKS = 5;

	public static final int INSERT_ANIMATION_TICKS = 30;

	private boolean inserting = false;
	private long insertStartTime = 0L;
	private int insertFromStage = 0;
	private int insertToStage = 0;

	private int stage = 0;
	private Direction expectedDirection = null;

	private float prevAnimationProgress = 1f;
	private float animationProgress = 1f;

	private boolean inacarrot = false;

	private int chewTimer = 0;

	private boolean fleeing = false;
	private long fleeStartTime = 0L;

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

	public static void serverTick(Level level, BlockPos pos, BlockState state, CoilcarrotBlockEntity be) {
		if (be.fleeing) {
			if (level instanceof ServerLevel server) {
				BlockState below = server.getBlockState(pos.below());
				if (below.isAir() || below.getRenderShape() == RenderShape.INVISIBLE) {
					below = Blocks.DIRT.defaultBlockState();
				}
				BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, below);
				server.sendParticles(
						particle,
						pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5,
						6,
						0.3, 0.05, 0.3,
						0.1
				);
			}
			if (be.getFleeProgress() >= 1f) {
				level.removeBlock(pos, false);
			}
			return;
		}

		if (be.inserting) {
			if (level instanceof ServerLevel server && (level.getGameTime() & 1L) == 0L) {
				BlockState below = server.getBlockState(pos.below());
				if (below.isAir() || below.getRenderShape() == RenderShape.INVISIBLE) {
					below = Blocks.DIRT.defaultBlockState();
				}

				BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, below);
				server.sendParticles(
						particle,
						pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5,
						6,
						0.3, 0.05, 0.3,
						0.1
				);
			}

			if (be.getInsertProgress() >= 1f) {
				be.finishInsertion();

				BlockState current = level.getBlockState(pos);
				if (current.hasProperty(CoilcarrotBlock.STAGE)) {
					level.setBlock(
							pos,
							current.setValue(CoilcarrotBlock.STAGE, be.getStage()),
							3
					);
				}
			}

			return;
		}

		if (!be.inacarrot) return;
		if (be.getStage() != 1) return;
		be.chewTimer++;
		if (be.chewTimer >= 100 + level.random.nextInt(200)) {
			be.chewTimer = 0;
			level.playSound(null, pos, SoundEvents.GENERIC_EAT,
					SoundSource.BLOCKS,
					0.7f + level.random.nextFloat() * 0.2f,
					1.0f + level.random.nextFloat() * 0.3f);
		}
	}

	public int getStage() {
		return stage;
	}

	public boolean isInacarrot() {
		return inacarrot;
	}

	public void setInacarrot(boolean value) {
		this.inacarrot = value;
		this.setChanged();
	}

	public boolean isFleeing() {
		return fleeing;
	}


	public float getFleeProgress() {
		if (!fleeing || level == null) return 0f;
		long elapsed = level.getGameTime() - fleeStartTime;
		return Mth.clamp(elapsed / (float) FLEE_ANIMATION_TICKS, 0f, 1f);
	}

	public void startFleeing() {
		if (this.fleeing) return;
		this.fleeing = true;
		this.fleeStartTime = level != null ? level.getGameTime() : 0L;
		this.setChanged();
		if (level != null && !level.isClientSide) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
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
		tag.putBoolean("Inacarrot", inacarrot);
		tag.putBoolean("Fleeing", fleeing);
		tag.putLong("FleeStartTime", fleeStartTime);
		tag.putBoolean("Inserting", inserting);
		tag.putLong("InsertStartTime", insertStartTime);
		tag.putInt("InsertFromStage", insertFromStage);
		tag.putInt("InsertToStage", insertToStage);
		if (expectedDirection != null) {
			tag.putString("ExpectedDirection", expectedDirection.getName());
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		stage = tag.getInt("Stage");
		inacarrot = tag.getBoolean("Inacarrot");
		fleeing = tag.getBoolean("Fleeing");
		fleeStartTime = tag.getLong("FleeStartTime");
		inserting = tag.getBoolean("Inserting");
		insertStartTime = tag.getLong("InsertStartTime");
		insertFromStage = tag.getInt("InsertFromStage");
		insertToStage = tag.getInt("InsertToStage");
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

	public boolean isInserting() {
		return inserting;
	}

	public int getInsertFromStage() {
		return insertFromStage;
	}

	public int getInsertToStage() {
		return insertToStage;
	}

	public float getInsertProgress() {
		return getInsertProgress(0f);
	}

	public float getInsertProgress(float partialTick) {
		if (!inserting || level == null) {
			return 0f;
		}

		long elapsed = level.getGameTime() - insertStartTime;
		return Mth.clamp(
				(elapsed + partialTick) / (float) INSERT_ANIMATION_TICKS,
				0f,
				1f
		);
	}

	public void startInsertion(int fromStage, int toStage) {
		this.stage = fromStage;
		this.insertFromStage = fromStage;
		this.insertToStage = toStage;
		this.inserting = true;
		this.inacarrot = false;
		this.fleeing = false;
		this.chewTimer = 0;
		this.insertStartTime = level != null ? level.getGameTime() : 0L;

		this.setChanged();

		if (level != null && !level.isClientSide) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	private void finishInsertion() {
		this.stage = this.insertToStage;
		this.inserting = false;

		this.setChanged();

		if (level != null && !level.isClientSide) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}
}