package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.util.PetrificationBreakHandler;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	Entity entity = (Entity) (Object) this;

	@Unique
	private static boolean rpgworldmod$isPetrified(Entity entity) {
		if (!(entity instanceof LivingEntity living)) return false;
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
		MobEffectInstance effect = living.getEffect(ModEffects.PETRIFICATION.get());
		return effect != null && effect.getAmplifier() >= 8;
	}

	@Inject(method = "setYRot", at = @At(value = "HEAD"), cancellable = true)
	private void setYRotParalysisCheck(CallbackInfo ci) {
		if (!(entity instanceof AbstractSkeleton) && !(entity instanceof SkeletonHorse) && entity instanceof LivingEntity
				&& ((LivingEntity) entity).hasEffect(ModEffects.PARALYSIS.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity) && ((LivingEntity) entity).getEffect(ModEffects.PARALYSIS.get()).getAmplifier() >= 1)
			ci.cancel();
		if (entity instanceof LivingEntity && !(entity instanceof Player) && ((LivingEntity) entity).hasEffect(ModEffects.MOB_BECKON.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity))
			ci.cancel();
	}

	@Inject(method = "canBeCollidedWith", at = @At("HEAD"), cancellable = true)
	private void rpgworldmod$petrifiedCollidable(CallbackInfoReturnable<Boolean> cir) {
		if (((Entity) (Object) this) instanceof LivingEntity living
				&& PetrificationBreakHandler.isPetrified(living)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
	private void rpgworldmod$petrifiedNotPushable(CallbackInfoReturnable<Boolean> cir) {
		if (((Entity) (Object) this) instanceof LivingEntity living
				&& PetrificationBreakHandler.isPetrified(living)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "setXRot", at = @At(value = "HEAD"), cancellable = true)
	private void setXRotParalysisCheck(CallbackInfo ci) {
		if (!(entity instanceof AbstractSkeleton) && !(entity instanceof SkeletonHorse) && entity instanceof LivingEntity
				&& ((LivingEntity) entity).hasEffect(ModEffects.PARALYSIS.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity) && ((LivingEntity) entity).getEffect(ModEffects.PARALYSIS.get()).getAmplifier() >= 1)
			ci.cancel();
		if (entity instanceof LivingEntity && !(entity instanceof Player) && ((LivingEntity) entity).hasEffect(ModEffects.MOB_BECKON.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity))
			ci.cancel();
	}

	@Inject(method = "isOnFire", at = @At(value = "HEAD"), cancellable = true)
	private void isOnFireIllusion(CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof LivingEntity livingEntity && livingEntity.hasEffect(ModEffects.BURN_ILLUSION.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)
		) {
			cir.setReturnValue(true);
			cir.cancel();
		}
		if (entity instanceof LivingEntity livingEntity && livingEntity.hasEffect(ModEffects.PETRIFICATION.get())) {
			MobEffectInstance effect = livingEntity.getEffect(ModEffects.PETRIFICATION.get());
			if (effect != null && effect.getAmplifier() >= 8) cir.setReturnValue(false);
			cir.cancel();
		}
	}

	@Inject(method = "playEntityOnFireExtinguishedSound", at = @At(value = "HEAD"), cancellable = true)
	private void dontPlayEntityOnFireExtinguishedSound(CallbackInfo ci) {
		if (entity.getRemainingFireTicks() <= 0 && entity instanceof LivingEntity livingEntity && livingEntity.hasEffect(ModEffects.BURN_ILLUSION.get()) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)) {
			ci.cancel();
		}
	}

	@Inject(method = "getLightLevelDependentMagicValue", at = @At("HEAD"), cancellable = true)
	private void rpgworldmod$preventPetrifiedGlow(CallbackInfoReturnable<Float> cir) {
		Entity self = (Entity) (Object) this;
		if (rpgworldmod$isPetrified(self)) {
			cir.setReturnValue(0.0F);
		}
	}
}
