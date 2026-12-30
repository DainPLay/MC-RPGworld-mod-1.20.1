package net.dainplay.rpgworldmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.dainplay.rpgworldmod.util.SetupRotationsContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PoseStack.class)
public abstract class PoseStackMixin {

	@Inject(method = "translate(FFF)V", at = @At("HEAD"), cancellable = true)
	private void rpgworldmod$skipTranslateDuringSetupRotations(float x, float y, float z, CallbackInfo ci) {
		if (SetupRotationsContext.isPetrified()) {
			ci.cancel();
		}
	}
}