package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.block.ModBlocks;
import net.dainplay.rpgworldmod.block.custom.CoilcarrotBlock;
import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CoilcarrotItem extends Item {
	public CoilcarrotItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clickedPos = context.getClickedPos();
		Direction face = context.getClickedFace();


		if (face != Direction.UP) {
			return InteractionResult.PASS;
		}

		if (!level.getBlockState(clickedPos).is(Blocks.FARMLAND)) {
			return InteractionResult.PASS;
		}

		BlockPos placePos = clickedPos.above();
		if (!level.getBlockState(placePos).isAir()) {
			return InteractionResult.PASS;
		}

		BlockState coilState = ModBlocks.COILCARROTS.get()
				.defaultBlockState()
				.setValue(CoilcarrotBlock.STAGE, CoilcarrotBlock.MAX_STAGE);

		if (!coilState.canSurvive(level, placePos)) {
			return InteractionResult.PASS;
		}


		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}


		if (!level.setBlock(placePos, coilState, 3)) {


			return InteractionResult.PASS;
		}


		level.setBlock(clickedPos, Blocks.DIRT.defaultBlockState(), 3);

		BlockEntity be = level.getBlockEntity(placePos);
		if (be instanceof CoilcarrotBlockEntity coil) {
			coil.startInsertion(CoilcarrotBlock.MAX_STAGE, 0);
		}

		level.playSound(null, placePos, RPGSounds.COILCARROT_INSERT.get(),
				SoundSource.BLOCKS, 1.0F, 1.0F);

		if (level instanceof ServerLevel serverLevel) {
			CoilcarrotBlock.spawnDiggingParticles(serverLevel, placePos);
		}

		Player player = context.getPlayer();
		ItemStack stack = context.getItemInHand();
		if (player == null || !player.getAbilities().instabuild) {
			stack.shrink(1);
		}

		return InteractionResult.CONSUME;
	}
}