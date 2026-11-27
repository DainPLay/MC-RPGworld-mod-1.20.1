package net.dainplay.rpgworldmod.features;

import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

/**
 * Размещает один блок Coilcarrot. С шансом 10% помечает его "inacarrot" = true.
 */
public class CoilcarrotFeature extends Feature<BlockStateConfiguration> {

	private static final float INACARROT_CHANCE = 0.10f;

	public CoilcarrotFeature() {
		super(BlockStateConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos pos = context.origin();
		BlockState state = context.config().state;

		if (!state.canSurvive(level, pos)) {
			return false;
		}

		level.setBlock(pos, state, 2);

		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof CoilcarrotBlockEntity coil) {
			RandomSource random = level.getRandom();
			if (random.nextFloat() < INACARROT_CHANCE) {
				coil.setInacarrot(true);
			}
			coil.setChanged();
		}

		return true;
	}
}