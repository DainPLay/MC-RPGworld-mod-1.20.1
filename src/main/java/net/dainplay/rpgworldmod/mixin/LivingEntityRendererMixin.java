package net.dainplay.rpgworldmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.effect.ParalysisEffect;
import net.dainplay.rpgworldmod.util.BindPoseAccessor;
import net.dainplay.rpgworldmod.util.PetrificationBreakHandler;
import net.dainplay.rpgworldmod.util.SetupRotationsContext;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {

	private static final String RENDER_DESC =
			"render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;" +
					"Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

	@Unique
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void rpgworldmod$callPrepareMobModel(EntityModel model, Entity entity,
														float limbSwing, float limbSwingAmount, float partialTick) {
		model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
	}

	@Unique
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void rpgworldmod$callSetupAnim(EntityModel model, Entity entity,
												  float limbSwing, float limbSwingAmount, float ageInTicks,
												  float netHeadYaw, float headPitch) {
		model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
	}

	@Unique
	private static boolean rpgworldmod$isPetrified(Entity entity) {
		if (!(entity instanceof LivingEntity living)) return false;
		if ((entity instanceof Player player && (player.isCreative() || player.isSpectator()))) return false;
		MobEffectInstance effect = living.getEffect(ModEffects.PETRIFICATION.get());
		return effect != null && effect.getAmplifier() >= 8;
	}

	@Unique
	private static void rpgworldmod$resetModel(EntityModel<?> model) {

		if (model instanceof HierarchicalModel<?> hierarchical) {
			ModelPart root = hierarchical.root();
			if (root != null) {
				((BindPoseAccessor) (Object) root).rpgworldmod$resetToBindPose();
			}
			return;
		}

		if (model instanceof AgeableListModel<?> ageable) {
			AgeableListModelInvoker invoker = (AgeableListModelInvoker) ageable;
			for (ModelPart part : invoker.callHeadParts()) {
				((BindPoseAccessor) (Object) part).rpgworldmod$resetToBindPose();
			}
			for (ModelPart part : invoker.callBodyParts()) {
				((BindPoseAccessor) (Object) part).rpgworldmod$resetToBindPose();
			}
		}
	}

	@Inject(
			method = "getOverlayCoords",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void rpgworldmod$preventHurtOverlay(LivingEntity entity, float whiteOverlayProgress,
													   CallbackInfoReturnable<Integer> cir) {
		if (PetrificationBreakHandler.isPetrified(entity)) {
			cir.setReturnValue(OverlayTexture.NO_OVERLAY);
		}
	}

	@Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "HEAD"), cancellable = true)
	private void renderMirroringCheck(T pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CallbackInfo ci) {
		if (pEntity.hasEffect(ModEffects.MIRRORING.get()) && pEntity.isInvisible() && !pEntity.isSpectator()) {
			LivingEntityRenderer renderer = (LivingEntityRenderer) (Object) this;
			net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Post<T, M>(pEntity, renderer, pPartialTicks, pPoseStack, pBuffer, pPackedLight));
			ci.cancel();
		}
	}

	@Inject(method = "isShaking", at = @At(value = "HEAD"), cancellable = true)
	private void renderParalysisCheck(LivingEntity livingEntity, CallbackInfoReturnable<Boolean> info) {
		MobEffectInstance effect = livingEntity.getEffect(ModEffects.PETRIFICATION.get());
		if (effect != null && effect.getAmplifier() >= 8) {
			info.setReturnValue(false);
			return;
		}
		if (livingEntity.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(ParalysisEffect.MODIFIER_UUID) != null) {
			info.setReturnValue(true);
		}
	}

	@Inject(method = RENDER_DESC, at = @At("HEAD"))
	private void rpgworldmod$resetToBindPoseIfPetrified(LivingEntity entity, float yaw, float partialTicks,
														PoseStack poseStack, MultiBufferSource buffer,
														int packedLight, CallbackInfo ci) {
		if (rpgworldmod$isPetrified(entity)) {
			EntityModel<?> model = ((LivingEntityRenderer<?, ?>) (Object) this).getModel();
			rpgworldmod$resetModel(model);
		}
	}

	@Redirect(
			method = RENDER_DESC,
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/model/EntityModel;prepareMobModel(Lnet/minecraft/world/entity/Entity;FFF)V")
	)
	private void rpgworldmod$skipPrepareMobModel(EntityModel<?> model, Entity entity,
												 float limbSwing, float limbSwingAmount, float partialTick) {
		if (rpgworldmod$isPetrified(entity)) return;
		rpgworldmod$callPrepareMobModel(model, entity, limbSwing, limbSwingAmount, partialTick);
	}

	@Redirect(
			method = RENDER_DESC,
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V")
	)
	private void rpgworldmod$skipSetupAnim(EntityModel<?> model, Entity entity,
										   float limbSwing, float limbSwingAmount, float ageInTicks,
										   float netHeadYaw, float headPitch) {
		if (rpgworldmod$isPetrified(entity)) return;
		rpgworldmod$callSetupAnim(model, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	@Redirect(
			method = RENDER_DESC,
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;" +
							"setupRotations(Lnet/minecraft/world/entity/LivingEntity;" +
							"Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V"
			)
	)
	private void rpgworldmod$wrapSetupRotations(LivingEntityRenderer instance, T entity,
												PoseStack poseStack, float ageInTicks,
												float rotationYaw, float partialTicks) {
		boolean petrified = rpgworldmod$isPetrified(entity);
		if (petrified) {
			SetupRotationsContext.setPetrified(true);
		}
		try {
			((LivingEntityRendererSetupRotationsInvoker) instance)
					.rpgworldmod$callSetupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
		} finally {
			if (petrified) {
				SetupRotationsContext.setPetrified(false);
			}
		}
	}

}
