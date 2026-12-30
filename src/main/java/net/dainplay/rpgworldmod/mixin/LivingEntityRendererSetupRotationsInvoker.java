package net.dainplay.rpgworldmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererSetupRotationsInvoker {

	@Invoker("setupRotations")
	void rpgworldmod$callSetupRotations(
			LivingEntity entity,
			PoseStack poseStack,
			float ageInTicks,
			float rotationYaw,
			float partialTicks
	);
}