package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {


	@Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
	private void onReleaseUsingPetrified(Level pLevel, LivingEntity pLivingEntity, int pTimeLeft, CallbackInfo ci) {
		if (!(pLivingEntity instanceof Player player)) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) return;

		MobEffectInstance effect = player.getEffect(ModEffects.PETRIFICATION.get());
		if (effect != null && effect.getAmplifier() + 1 >= 9) {
			ci.cancel();
		}
	}
}