package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.util.BindPoseAccessor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LayerDefinition.class)
public abstract class LayerDefinitionMixin {

	@Inject(method = "bakeRoot", at = @At("RETURN"))
	private void rpgworldmod$captureBindPose(CallbackInfoReturnable<ModelPart> cir) {
		ModelPart root = cir.getReturnValue();
		if (root != null) {
			((BindPoseAccessor) (Object) root).rpgworldmod$captureBindPose();
		}
	}
}