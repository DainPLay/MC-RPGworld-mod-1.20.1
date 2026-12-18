package net.dainplay.rpgworldmod.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;

public final class PebbleRenderHelper {

	private PebbleRenderHelper() {
	}

	public static void renderAnimated(
			PoseStack ps, VertexConsumer vc, int packedLight, int packedOverlay,
			float red, float green, float blue, float alpha,
			ModelPart body, ModelPart[] legs, String[] gemNames,
			boolean merging, boolean spawning, float progress,
			PebbleMergeRenderContext context,
			boolean glowOnly) {


		if (glowOnly) {
			red *= alpha;
			green *= alpha;
			blue *= alpha;
		}

		if (!merging && !spawning) {
			if (glowOnly) {

				ModelPart[] hiddenGems = new ModelPart[gemNames.length];
				for (int i = 0; i < gemNames.length; i++) {
					hiddenGems[i] = body.children.remove(gemNames[i]);
				}

				body.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
				for (ModelPart leg : legs) {
					leg.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
				}

				for (int i = 0; i < gemNames.length; i++) {
					if (hiddenGems[i] != null) body.children.put(gemNames[i], hiddenGems[i]);
				}
			} else {
				body.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
				for (ModelPart leg : legs) {
					leg.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
				}
			}
			return;
		}

		float rawScale = merging ? (1.0F - progress) : progress;
		float scale = Math.max(0.01F, rawScale);
		boolean bodyVisible = rawScale > 0.01F;

		ModelPart[] gems = new ModelPart[gemNames.length];
		for (int i = 0; i < gemNames.length; i++)
			gems[i] = body.children.remove(gemNames[i]);

		if (merging) {

			if (context != null) {
				Vec3 off = context.offsetLocalModel;
				double dcos = Math.cos(context.deltaYawRad);
				double dsin = Math.sin(context.deltaYawRad);

				if (bodyVisible) {
					Vec3 tgt = context.targetPositions.body;
					float tx = (float) (tgt.x * dcos + tgt.z * dsin) + (float) off.x;
					float ty = (float) tgt.y + (float) off.y;
					float tz = (float) (-tgt.x * dsin + tgt.z * dcos) + (float) off.z;

					float ox = body.x, oy = body.y, oz = body.z, os = body.xScale;
					body.x = ox + (tx - ox) * progress;
					body.y = oy + (ty - oy) * progress;
					body.z = oz + (tz - oz) * progress;
					body.xScale = body.yScale = body.zScale = scale;
					body.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
					body.x = ox;
					body.y = oy;
					body.z = oz;
					body.xScale = body.yScale = body.zScale = os;
				}

				if (bodyVisible) {
					for (int i = 0; i < legs.length; i++) {
						int ti = context.slot * legs.length + i;
						if (ti >= context.targetPositions.legs.size())
							ti = i % context.targetPositions.legs.size();
						Vec3 tgt = context.targetPositions.legs.get(ti);

						float tx = (float) (tgt.x * dcos + tgt.z * dsin) + (float) off.x;
						float ty = (float) tgt.y + (float) off.y;
						float tz = (float) (-tgt.x * dsin + tgt.z * dcos) + (float) off.z;

						float ox = legs[i].x, oy = legs[i].y, oz = legs[i].z, os = legs[i].xScale;
						legs[i].x = ox + (tx - ox) * progress;
						legs[i].y = oy + (ty - oy) * progress;
						legs[i].z = oz + (tz - oz) * progress;
						legs[i].xScale = legs[i].yScale = legs[i].zScale = scale;
						legs[i].render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
						legs[i].x = ox;
						legs[i].y = oy;
						legs[i].z = oz;
						legs[i].xScale = legs[i].yScale = legs[i].zScale = os;
					}
				}
			} else if (bodyVisible) {
				float os = body.xScale;
				body.xScale = body.yScale = body.zScale = scale;
				body.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
				body.xScale = body.yScale = body.zScale = os;

				for (ModelPart leg : legs) {
					float ls = leg.xScale;
					leg.xScale = leg.yScale = leg.zScale = scale;
					leg.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
					leg.xScale = leg.yScale = leg.zScale = ls;
				}
			}

		} else {

			if (bodyVisible) {
				float os = body.xScale;
				body.xScale = body.yScale = body.zScale = scale;
				body.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
				body.xScale = body.yScale = body.zScale = os;

				for (ModelPart leg : legs) {
					float ls = leg.xScale;
					leg.xScale = leg.yScale = leg.zScale = scale;
					leg.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
					leg.xScale = leg.yScale = leg.zScale = ls;
				}
			}

			if (!glowOnly) {
				ps.pushPose();
				ps.translate(body.x / 16.0F, body.y / 16.0F, body.z / 16.0F);
				if (body.zRot != 0F) ps.mulPose(Axis.ZP.rotation(body.zRot));
				if (body.yRot != 0F) ps.mulPose(Axis.YP.rotation(body.yRot));
				if (body.xRot != 0F) ps.mulPose(Axis.XP.rotation(body.xRot));

				for (int i = 0; i < gems.length; i++) {
					ModelPart gem = gems[i];
					if (gem == null) continue;

					float ox = gem.x, oy = gem.y, oz = gem.z;
					if (context != null && context.gemStartPositionsLocal != null
							&& i < context.gemStartPositionsLocal.length
							&& context.gemStartPositionsLocal[i] != null) {
						Vec3 start = context.gemStartPositionsLocal[i];
						gem.x = (float) (start.x + (ox - start.x) * progress);
						gem.y = (float) (start.y + (oy - start.y) * progress);
						gem.z = (float) (start.z + (oz - start.z) * progress);
					}

					gem.render(ps, vc, packedLight, packedOverlay, red, green, blue, alpha);
					gem.x = ox;
					gem.y = oy;
					gem.z = oz;
				}
				ps.popPose();
			}
		}

		for (int i = 0; i < gemNames.length; i++) {
			if (gems[i] != null) body.children.put(gemNames[i], gems[i]);
		}
	}
}