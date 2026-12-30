package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	LivingEntity entity = (LivingEntity) (Object) this;


	@Inject(method = "tickHeadTurn", at = @At("HEAD"), cancellable = true)
	private void tickHeadTurnParalysisCheck(float p_21260_, float p_21261_, CallbackInfoReturnable<Float> cir) {
		if (!(entity instanceof AbstractSkeleton) && !(entity instanceof SkeletonHorse)
				&& entity.hasEffect(ModEffects.PARALYSIS.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity) && entity.getEffect(ModEffects.PARALYSIS.get()).getAmplifier() >= 1)
			cir.setReturnValue(p_21261_);
		if (entity instanceof LivingEntity && !(entity instanceof Player) && entity.hasEffect(ModEffects.MOB_BECKON.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity))
			cir.setReturnValue(p_21261_);
	}

	@Inject(method = "aiStep", at = @At("HEAD"))
	private void forceTravelForPetrified(CallbackInfo ci) {

		if (entity.level().isClientSide) return;

		if (!(entity instanceof Mob mob) || !mob.isNoAi()) return;

		MobEffectInstance effect = entity.getEffect(ModEffects.PETRIFICATION.get());
		if (effect == null || effect.getAmplifier() < 8) return;

		double gravity = entity.getAttribute(ForgeMod.ENTITY_GRAVITY.get()).getValue();
		Vec3 vel = entity.getDeltaMovement();

		double newY = (vel.y - gravity) * 0.98D;
		double newX = vel.x * 0.91D;
		double newZ = vel.z * 0.91D;

		entity.setDeltaMovement(newX, newY, newZ);

		entity.move(MoverType.SELF, entity.getDeltaMovement());

		entity.travel(Vec3.ZERO);
	}

	@Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
	private void onSwingPetrified(InteractionHand pHand, boolean pUpdateSelf, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!(self instanceof Player player)) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) return;

		MobEffectInstance effect = player.getEffect(ModEffects.PETRIFICATION.get());
		if (effect != null && effect.getAmplifier() + 1 >= 9) {
			ci.cancel();
		}
	}
}
