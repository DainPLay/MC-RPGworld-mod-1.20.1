package net.dainplay.rpgworldmod.features;

import net.dainplay.rpgworldmod.block.custom.CoilcarrotBlock;
import net.dainplay.rpgworldmod.block.entity.custom.CoilcarrotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

/**
 * Полностью повторяет логику ванильного SimpleBlockFeature,
 * но если размещаемый блок — CoilcarrotBlock, с шансом 10% помечает его inacarrot.
 */
public class CoilcarrotAwareSimpleBlockFeature extends Feature<SimpleBlockConfiguration> {

    private static final float INACARROT_CHANCE = 0.10f;

    public CoilcarrotAwareSimpleBlockFeature() {
        super(SimpleBlockConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
        SimpleBlockConfiguration config = context.config();
        BlockPos pos = context.origin();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        BlockState state = config.toPlace().getState(random, pos);
        if (state.isAir()) {
            return false;
        }
        if (!state.canSurvive(level, pos)) {
            return false;
        }

        level.setBlock(pos, state, 2);

        if (state.getBlock() instanceof CoilcarrotBlock) {
            if (random.nextFloat() < INACARROT_CHANCE) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CoilcarrotBlockEntity coil) {
                    coil.setInacarrot(true);
                }
            }
        }

        return true;
    }
}