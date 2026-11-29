package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.block.ModBlocks;
import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.dainplay.rpgworldmod.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeSpawnEggItem;
import org.jetbrains.annotations.Nullable;

public class InacarrotSpawnEggItem extends ForgeSpawnEggItem {

	public InacarrotSpawnEggItem(int backgroundColor, int highlightColor, Properties props) {
		super(ModEntities.BIBBIT, backgroundColor, highlightColor, props);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clickedPos = context.getClickedPos();
		Direction direction = context.getClickedFace();
		BlockState clickedState = level.getBlockState(clickedPos);


		if (clickedState.is(Blocks.SPAWNER)) {
			return InteractionResult.PASS;
		}


		BlockPos placePos;
		if (clickedState.getCollisionShape(level, clickedPos).isEmpty()) {
			placePos = clickedPos;
		} else {
			placePos = clickedPos.relative(direction);
		}


		if (!level.getBlockState(placePos).canBeReplaced()) {
			return InteractionResult.FAIL;
		}


		BlockState coilState = ModBlocks.COILCARROTS.get().defaultBlockState();
		if (!coilState.canSurvive(level, placePos)) {
			return InteractionResult.FAIL;
		}


		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}


		ServerLevel serverLevel = (ServerLevel) level;
		level.setBlock(placePos, coilState, 3);

		BlockEntity be = level.getBlockEntity(placePos);
		if (!(be instanceof CoilcarrotBlockEntity coil)) {
			level.removeBlock(placePos, false);
			return InteractionResult.FAIL;
		}

		coil.setInacarrot(true);
		level.sendBlockUpdated(placePos, coilState, coilState, 3);

		level.playSound(
				null,
				placePos,
				coilState.getSoundType().getPlaceSound(),
				SoundSource.BLOCKS,
				1.0F,
				1.0F
		);

		ItemStack stack = context.getItemInHand();
		if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
			stack.shrink(1);
		}

		return InteractionResult.CONSUME;
	}

	@Nullable
	@Override
	protected DispenseItemBehavior createDispenseBehavior() {
		return new InacarrotEggDispenseBehavior();
	}

	private class InacarrotEggDispenseBehavior implements DispenseItemBehavior {
		@Override
		public ItemStack dispense(BlockSource source, ItemStack stack) {
			ServerLevel level = source.getLevel();
			BlockState state = source.getBlockState();

			if (!(state.getBlock() instanceof DispenserBlock)) {
				return stack;
			}

			Direction direction = state.getValue(DispenserBlock.FACING);
			BlockPos pos = source.getPos().relative(direction);


			if (!level.getBlockState(pos).canBeReplaced()) {
				playSound(source);
				playAnimation(source, direction);
				return stack;
			}

			BlockState coilState = ModBlocks.COILCARROTS.get().defaultBlockState();


			if (!coilState.canSurvive(level, pos)) {
				playSound(source);
				playAnimation(source, direction);
				return stack;
			}

			level.setBlock(pos, coilState, 3);

			BlockEntity be = level.getBlockEntity(pos);
			if (!(be instanceof CoilcarrotBlockEntity coil)) {
				level.removeBlock(pos, false);


				playSound(source);
				playAnimation(source, direction);
				return stack;
			}


			coil.setInacarrot(true);
			level.sendBlockUpdated(pos, coilState, coilState, 3);

			stack.shrink(1);
			playSound(source);
			playAnimation(source, direction);

			return stack;
		}

		private void playSound(BlockSource source) {
			source.getLevel().levelEvent(1000, source.getPos(), 0);
		}

		private void playAnimation(BlockSource source, Direction direction) {
			source.getLevel().levelEvent(2000, source.getPos(), direction.get3DDataValue());
		}
	}
}