package net.dainplay.rpgworldmod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dainplay.rpgworldmod.block.ModBlocks;
import net.dainplay.rpgworldmod.block.custom.WeatherClockBlock;
import net.dainplay.rpgworldmod.block.entity.custom.WeatherClockBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class WeatherClockBlockRenderer implements BlockEntityRenderer<WeatherClockBlockEntity> {

    private static final float EPSILON = 0.001f;
    private static final float ARM_SCALE = 1f;

    private static final float PIVOT_OFFSET_X = 1f / 32f;
    private static final float PIVOT_OFFSET_Y = -1f / 32f;
    private static final float PIVOT_OFFSET_Z = 0f;

    private final ItemRenderer itemRenderer;

    public WeatherClockBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(WeatherClockBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

        BlockState state = be.getBlockState();
        Direction facing = state.getValue(WeatherClockBlock.FACING);
        float angle = be.getInterpolatedAngle(partialTick);

        poseStack.pushPose();

        switch (facing) {
            case NORTH -> {
                poseStack.translate(0.5, 0.5, 13.75f / 16f - EPSILON);
                poseStack.mulPose(Axis.YP.rotationDegrees(180f));
            }
            case SOUTH -> {
                poseStack.translate(0.5, 0.5, 2.25f / 16f + EPSILON);
            }
            case EAST -> {
                poseStack.translate(2.325f / 16f + EPSILON, 0.5, 0.5);
                poseStack.mulPose(Axis.YP.rotationDegrees(90f));
            }
            case WEST -> {
                poseStack.translate(13.75f / 16f - EPSILON, 0.5, 0.5);
                poseStack.mulPose(Axis.YP.rotationDegrees(-90f));
            }
            default -> { }
        }

        poseStack.scale(ARM_SCALE, ARM_SCALE, ARM_SCALE/2);

        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.translate(PIVOT_OFFSET_X, PIVOT_OFFSET_Y, PIVOT_OFFSET_Z);

        ItemStack armStack = new ItemStack(ModBlocks.WEATHER_CLOCK.get());
        CompoundTag rotNbt = new CompoundTag();
        rotNbt.putInt("Arm", 1);
        armStack.setTag(rotNbt);

        this.itemRenderer.renderStatic(
                armStack,
                ItemDisplayContext.FIXED,
                combinedLight,
                combinedOverlay,
                poseStack,
                buffer,
                be.getLevel(),
                0
        );

        poseStack.popPose();
    }
}