package net.dainplay.rpgworldmod.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.entity.client.model.PebbleFusionLayer;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_1_1;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_1_2;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_1_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_2_1;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_2_2;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_2_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleGemOutlineLayer_4;
import net.dainplay.rpgworldmod.entity.client.model.PebbleMergeContexts;
import net.dainplay.rpgworldmod.entity.client.model.PebbleMergeRenderContext;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_1_1;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_1_2;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_1_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_2_1;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_2_2;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_2_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_4;
import net.dainplay.rpgworldmod.entity.client.model.PebblePartPositionable;
import net.dainplay.rpgworldmod.entity.client.model.PebblePartPositions;
import net.dainplay.rpgworldmod.entity.custom.Pebble;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class PebbleRenderer extends MobRenderer<Pebble, EntityModel<Pebble>> {

	private final PebbleModel_1_1 model1_1;
	private final PebbleModel_1_2 model1_2;
	private final PebbleModel_1_3 model1_3;
	private final PebbleModel_2_1 model2_1;
	private final PebbleModel_2_2 model2_2;
	private final PebbleModel_2_3 model2_3;
	private final PebbleModel_3 model3;
	private final PebbleModel_4 model4;

	public PebbleRenderer(EntityRendererProvider.Context context) {
		super(context, new PebbleModel_1_1(context.bakeLayer(PebbleModel_1_1.LAYER_LOCATION)), 0.15F);
		this.model1_1 = new PebbleModel_1_1(context.bakeLayer(PebbleModel_1_1.LAYER_LOCATION));
		this.model1_2 = new PebbleModel_1_2(context.bakeLayer(PebbleModel_1_2.LAYER_LOCATION));
		this.model1_3 = new PebbleModel_1_3(context.bakeLayer(PebbleModel_1_3.LAYER_LOCATION));
		this.model2_1 = new PebbleModel_2_1(context.bakeLayer(PebbleModel_2_1.LAYER_LOCATION));
		this.model2_2 = new PebbleModel_2_2(context.bakeLayer(PebbleModel_2_2.LAYER_LOCATION));
		this.model2_3 = new PebbleModel_2_3(context.bakeLayer(PebbleModel_2_3.LAYER_LOCATION));
		this.model3 = new PebbleModel_3(context.bakeLayer(PebbleModel_3.LAYER_LOCATION));
		this.model4 = new PebbleModel_4(context.bakeLayer(PebbleModel_4.LAYER_LOCATION));

		this.addLayer(new PebbleGemOutlineLayer_1_1(this));
		this.addLayer(new PebbleGemOutlineLayer_1_2(this));
		this.addLayer(new PebbleGemOutlineLayer_1_3(this));
		this.addLayer(new PebbleGemOutlineLayer_2_1(this));
		this.addLayer(new PebbleGemOutlineLayer_2_2(this));
		this.addLayer(new PebbleGemOutlineLayer_2_3(this));
		this.addLayer(new PebbleGemOutlineLayer_3(this));
		this.addLayer(new PebbleGemOutlineLayer_4(this));

		this.addLayer(new PebbleFusionLayer(this));
	}

	private static float renderYaw(Pebble p, float partialTicks) {
		return Mth.rotLerp(partialTicks, p.yBodyRotO, p.yBodyRot);
	}

	private EntityModel<Pebble> getModelFor(int size, int model) {
		return switch (size) {
			case 4 -> model4;
			case 3 -> model3;
			case 2 -> switch (model) {
				case 1 -> model2_2;
				case 2 -> model2_3;
				default -> model2_1;
			};
			default -> switch (model) {
				case 1 -> model1_2;
				case 2 -> model1_3;
				default -> model1_1;
			};
		};
	}

	@Override
	public ResourceLocation getTextureLocation(Pebble entity) {
		int size = entity.getSize(), model = entity.getModel();
		if (size >= 4) return new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_4.png");
		if (size == 3) return new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_3.png");
		if (size == 2) return switch (model) {
			case 0 -> new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_2_1.png");
			case 1 -> new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_2_2.png");
			default -> new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_2_3.png");
		};
		return switch (model) {
			case 0 -> new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_1_1.png");
			case 1 -> new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_1_2.png");
			default -> new ResourceLocation(RPGworldMod.MOD_ID, "textures/entity/pebble/pebble_1_3.png");
		};
	}

	@Override
	public void render(Pebble entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		int size = entity.getSize(), model = entity.getModel();
		this.model = getModelFor(size, model);

		this.shadowRadius = switch (size) {
			case 2 -> 0.3F;
			case 3 -> 0.5F;
			case 4 -> 0.65F;
			default -> 0.15F;
		};

		PebbleMergeRenderContext ctx = null;
		if (entity.isMerging()) ctx = buildMergeContext(entity, partialTicks);
		else if (entity.isSpawning()) ctx = buildSpawnContext(entity, partialTicks);

		if (ctx != null) PebbleMergeContexts.put(entity.getId(), ctx);
		else PebbleMergeContexts.remove(entity.getId());

		super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
	}

	private PebbleMergeRenderContext buildMergeContext(Pebble entity, float partialTicks) {
		int tid = entity.getMergeTargetId();
		if (tid == -1) return null;
		if (!(entity.level().getEntity(tid) instanceof Pebble target)) return null;

		EntityModel<Pebble> targetModel = getModelFor(target.getSize(), target.getModel());
		if (!(targetModel instanceof PebblePartPositionable pos)) return null;

		double dx = target.getX() - entity.getX();
		double dy = target.getY() - entity.getY();
		double dz = target.getZ() - entity.getZ();

		float yawOld = renderYaw(entity, partialTicks);
		float yawTarget = renderYaw(target, partialTicks);

		double rad = Math.toRadians(yawOld);
		double cosO = Math.cos(rad), sinO = Math.sin(rad);

		PebbleMergeRenderContext ctx = new PebbleMergeRenderContext();
		ctx.offsetLocalModel = new Vec3(
				(dx * cosO + dz * sinO) * 16.0,
				-dy * 16.0,
				(dx * sinO - dz * cosO) * 16.0);
		ctx.deltaYawRad = (float) Math.toRadians(yawTarget - yawOld);
		ctx.targetPositions = pos.getDefaultPartPositions();
		ctx.slot = entity.getMergeSlot();
		return ctx;
	}


	private PebbleMergeRenderContext buildSpawnContext(Pebble entity, float partialTicks) {
		List<Pebble> olds = entity.level().getEntitiesOfClass(Pebble.class,
				entity.getBoundingBox().inflate(8.0),
				p -> p.isMerging() && p.getMergeTargetId() == entity.getId());
		if (olds.isEmpty()) return null;
		olds.sort(Comparator.comparingInt(Pebble::getMergeSlot));

		EntityModel<Pebble> newModel = getModelFor(entity.getSize(), entity.getModel());
		if (!(newModel instanceof PebblePartPositionable newPos)) return null;
		PebblePartPositions newPartPos = newPos.getDefaultPartPositions();
		int newGemCount = newPartPos.gems.size();

		Vec3[] starts = new Vec3[newGemCount];

		float yawNew = renderYaw(entity, partialTicks);
		double radN = Math.toRadians(yawNew);
		double cosN = Math.cos(radN), sinN = Math.sin(radN);

		for (Pebble old : olds) {
			EntityModel<Pebble> oldModel = getModelFor(old.getSize(), old.getModel());
			if (!(oldModel instanceof PebblePartPositionable oldPos)) continue;
			PebblePartPositions oldPartPos = oldPos.getDefaultPartPositions();

			int slot = old.getMergeSlot();
			int baseIdx = slot * oldPartPos.gems.size();

			float yawOld = renderYaw(old, partialTicks);
			double radO = Math.toRadians(yawOld);
			double cosO = Math.cos(radO), sinO = Math.sin(radO);

			for (int i = 0; i < oldPartPos.gems.size() && baseIdx + i < newGemCount; i++) {

				Vec3 gemAbsModel = oldPartPos.gems.get(i);


				double wx = old.getX() + (gemAbsModel.x * cosO + gemAbsModel.z * sinO) / 16.0;
				double wy = old.getY() + 1.501 - gemAbsModel.y / 16.0;
				double wz = old.getZ() + (gemAbsModel.x * sinO - gemAbsModel.z * cosO) / 16.0;


				double dx = wx - entity.getX();
				double dy = wy - entity.getY();
				double dz = wz - entity.getZ();
				double lx = (dx * 16.0) * cosN + (dz * 16.0) * sinN;
				double ly = 16.0 * (1.501 - dy);
				double lz = (dx * 16.0) * sinN - (dz * 16.0) * cosN;

				starts[baseIdx + i] = new Vec3(
						lx - newPartPos.body.x,
						ly - newPartPos.body.y,
						lz - newPartPos.body.z);
			}
		}

		PebbleMergeRenderContext ctx = new PebbleMergeRenderContext();
		ctx.gemStartPositionsLocal = starts;
		return ctx;
	}
}