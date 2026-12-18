package net.dainplay.rpgworldmod.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

public class SmartFallingBlockEntity extends FallingBlockEntity {

	public SmartFallingBlockEntity(EntityType<? extends FallingBlockEntity> type, Level level) {
		super(type, level);
	}

	public SmartFallingBlockEntity(Level level, double x, double y, double z, BlockState state) {
		super(level, x, y, z, state);
	}

	@Override
	public void tick() {
		BlockState currentState = this.getBlockState();
		if (currentState.isAir()) {
			this.discard();
			return;
		}

		Block block = currentState.getBlock();
		++this.time;

		if (!this.isNoGravity()) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
		}

		this.move(MoverType.SELF, this.getDeltaMovement());

		if (!this.level().isClientSide) {
			BlockPos blockpos = this.blockPosition();

			if (!this.onGround()) {
				if ((this.time > 100 && (blockpos.getY() <= this.level().getMinBuildHeight()
						|| blockpos.getY() > this.level().getMaxBuildHeight())) || this.time > 600) {
					this.dropAndDiscard(block);
				}
			} else {
				BlockState replacedState = this.level().getBlockState(blockpos);
				this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));

				if (!replacedState.is(Blocks.MOVING_PISTON)) {
					boolean replaceableHere = replacedState.canBeReplaced(
							new DirectionalPlaceContext(this.level(), blockpos, Direction.DOWN,
									ItemStack.EMPTY, Direction.UP));
					boolean blockBelowFree = FallingBlock.isFree(
							this.level().getBlockState(blockpos.below()));
					boolean canSurviveHere = currentState.canSurvive(this.level(), blockpos) && !blockBelowFree;

					if (replaceableHere && canSurviveHere) {
						this.placeBlock(block, blockpos, replacedState);
					} else {
						BlockPos above = blockpos.above();
						BlockState aboveState = this.level().getBlockState(above);
						boolean replaceableAbove = aboveState.canBeReplaced(
								new DirectionalPlaceContext(this.level(), above, Direction.DOWN,
										ItemStack.EMPTY, Direction.UP));
						if (replaceableAbove) {
							this.placeBlock(block, above, aboveState);
						} else {
							this.dropAndDiscard(block);
						}
					}
				}
			}
		}

		this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
	}

	private void placeBlock(Block block, BlockPos pos, BlockState replacedState) {
		BlockState toPlace = this.getBlockState();
		if (toPlace.hasProperty(BlockStateProperties.WATERLOGGED)
				&& this.level().getFluidState(pos).getType() == Fluids.WATER) {
			toPlace = toPlace.setValue(BlockStateProperties.WATERLOGGED, true);
		}

		if (this.level().setBlock(pos, toPlace, 3)) {
			if (this.level() instanceof ServerLevel serverLevel) {
				serverLevel.getChunkSource().chunkMap.broadcast(
						this, new ClientboundBlockUpdatePacket(pos, this.level().getBlockState(pos)));
			}
			this.discard();

			if (block instanceof Fallable fallable) {
				fallable.onLand(this.level(), pos, toPlace, replacedState, this);
			}

			if (this.blockData != null && toPlace.hasBlockEntity()) {
				BlockEntity blockEntity = this.level().getBlockEntity(pos);
				if (blockEntity != null) {
					CompoundTag tag = blockEntity.saveWithoutMetadata();
					for (String key : this.blockData.getAllKeys()) {
						tag.put(key, this.blockData.get(key).copy());
					}
					try {
						blockEntity.load(tag);
					} catch (Exception ignored) {
					}
					blockEntity.setChanged();
				}
			}
		} else {
			this.dropAndDiscard(block);
		}
	}

	private void dropAndDiscard(Block block) {
		this.discard();
		if (this.dropItem && this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
			this.spawnAtLocation(block);
		}
	}
}