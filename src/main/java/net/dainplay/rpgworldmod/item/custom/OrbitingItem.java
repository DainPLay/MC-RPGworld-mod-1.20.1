package net.dainplay.rpgworldmod.item.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface OrbitingItem {
	default int getColor(ItemStack stack, Entity entity) {
		return -65536;
	}

	default boolean useCubeEffect(ItemStack stack, Entity entity) {
		return false;
	}

	default boolean useOutlineEffect(ItemStack stack, Entity entity) {
		return false;
	}


	default boolean useOutlineAnimatedEffect(ItemStack stack, Entity entity) {
		return useOutlineEffect(stack, entity);
	}


	default int getOutlineAnimationSpeed(ItemStack stack, Entity entity) {
		return getAnimationSpeed(stack, entity);
	}


	default int getOutlineAnimationLength(ItemStack stack, Entity entity) {
		return getAnimationLength(stack, entity);
	}


	default float getOutlineFrameV(int frame, ItemStack stack, Entity entity) {
		return frame / (float) getOutlineAnimationLength(stack, entity);
	}


	default float getOutlineTopFrameV(int frame, ItemStack stack, Entity entity) {
		return getOutlineFrameV(frame, stack, entity);
	}


	default float getOutlineTopFrameVHeight(ItemStack stack, Entity entity) {
		return getOutlineFrameVHeight(stack, entity);
	}


	default float getOutlineFrameVHeight(ItemStack stack, Entity entity) {
		return 1.0f / getOutlineAnimationLength(stack, entity);
	}

	default String getTexture(ItemStack stack, Entity entity) {
		return null;
	}

	default String getTopTexture(ItemStack stack, Entity entity) {
		return null;
	}

	default int getAnimationSpeed(ItemStack stack, Entity entity) {
		return 1;
	}

	default int getAnimationLength(ItemStack stack, Entity entity) {
		return 1;
	}

	default float get1XOffset(ItemStack stack, Entity entity) {
		return 0.15F;
	}

	default float get1YOffset(ItemStack stack, Entity entity) {
		return 0F;
	}

	default float get1ZOffset(ItemStack stack, Entity entity) {
		return -0.5F;
	}

	default float get1Size(ItemStack stack, Entity entity) {
		return 0.5F;
	}

	default float getSize(ItemStack stack, Entity entity) {
		return 0.3F;
	}

	default float getX(ItemStack stack, Entity entity) {
		return -0.05F;
	}

	default float getY(ItemStack stack, Entity entity) {
		return 0.6F;
	}

	default float getZ(ItemStack stack, Entity entity) {
		return -0.15F;
	}

	default float getZOffset(ItemStack stack, Entity entity) {
		return 0.05F;
	}

	default boolean shouldOrbit(ItemStack stack, Entity entity) {
		return true;
	}

	default boolean shouldRotate(ItemStack stack, Entity entity) {
		return false;
	}

	default PoseStack getUsingPose(ItemStack stack, Player player, PoseStack poseStack, float flip) {
		return poseStack;
	}

	default PoseStack getEffectUsingPose(ItemStack stack, Player player, PoseStack poseStack, float flip) {
		return poseStack;
	}


	default String getOutlineOverlayTexture(ItemStack stack, Entity entity) {
		return null;
	}


	default int getOutlineCompositeColumns(ItemStack stack, Entity entity) {
		return 16;
	}


	default int getOutlineCompositeRows(ItemStack stack, Entity entity) {
		return 9;
	}
}