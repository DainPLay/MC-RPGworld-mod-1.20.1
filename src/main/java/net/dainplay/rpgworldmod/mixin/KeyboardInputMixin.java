package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.network.ClientIllusionForceData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
	@Shadow
	private final Options options;

	protected KeyboardInputMixin(Options options) {
		this.options = options;
	}

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void onTickPetrification(boolean pIsSneaking, float pSneakingSpeedMultiplier, CallbackInfo ci) {
		Player player = Minecraft.getInstance().player;
		if (player == null) return;
		if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) return;

		MobEffectInstance effect = player.getEffect(ModEffects.PETRIFICATION.get());
		if (effect == null || effect.getAmplifier() + 1 < 9) return;

		this.up = false;
		this.down = false;
		this.left = false;
		this.right = false;
		this.forwardImpulse = 0.0F;
		this.leftImpulse = 0.0F;
		this.jumping = false;
		this.shiftKeyDown = false;
		ci.cancel();
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void onTick(boolean pIsSneaking, float pSneakingSpeedMultiplier, CallbackInfo ci) {
		Player player = Minecraft.getInstance().player;
		if (player != null) {
			if (ClientIllusionForceData.getIllusionForce() > 0) {
				if (ClientIllusionForceData.isEnt()) {
					this.forwardImpulse = 1.0F;
					if (pIsSneaking) {
						this.forwardImpulse *= pSneakingSpeedMultiplier;
					}
				} else {
					this.forwardImpulse = options.keyUp.isDown() ? 1.0F : 0.0F;
					if (pIsSneaking) {
						this.forwardImpulse *= pSneakingSpeedMultiplier;
					}
				}
			}
		}
	}
}