package net.dainplay.rpgworldmod.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.entity.custom.Pebble;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;

public class PebbleGemOutlineLayer_2_2 extends SittingEyesLayer<Pebble, EntityModel<Pebble>> {
	private static final RenderType PEBBLE_OUTLINE = RenderType.eyes(
			new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_gem_outline_2_2.png"));

	public PebbleGemOutlineLayer_2_2(RenderLayerParent<Pebble, EntityModel<Pebble>> parent) {
		super(parent);
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pebble entity,
					   float limbSwing, float limbSwingAmount, float partialTicks,
					   float ageInTicks, float netHeadYaw, float headPitch) {
		if (entity.getSize() != 2 || entity.getModel() != 1 || entity.isInvisible()) {
			return;
		}
		super.render(poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount,
				partialTicks, ageInTicks, netHeadYaw, headPitch);
	}

	@Override
	public RenderType renderType() {
		return PEBBLE_OUTLINE;
	}
}