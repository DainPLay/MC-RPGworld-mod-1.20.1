package net.dainplay.rpgworldmod.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public interface PebbleFusionGlowable {
	void renderFusionGlow(PoseStack ps, VertexConsumer vc, int light, int overlay, float alpha);
}