package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

	@Unique
	private static boolean rpgworldmod$isPetrified(Entity entity) {
		if (!(entity instanceof LivingEntity living)) return false;
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
		MobEffectInstance effect = living.getEffect(ModEffects.PETRIFICATION.get());
		return effect != null && effect.getAmplifier() >= 8;
	}

	@Inject(method = "getPackedLightCoords", at = @At("HEAD"), cancellable = true)
	private <E extends Entity> void rpgworldmod$preventPetrifiedSelfGlow(
			E entity, float partialTicks, CallbackInfoReturnable<Integer> cir) {
		if (rpgworldmod$isPetrified(entity)) {
			BlockPos pos = BlockPos.containing(entity.getLightProbePosition(partialTicks));

			cir.setReturnValue(LevelRenderer.getLightColor(entity.level(), pos));
		}
	}
}