package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.entity.custom.Pebble;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {

    @Inject(method = "getMobJumpHeight", at = @At("HEAD"), cancellable = true)
    private void onGetMobJumpHeight(CallbackInfoReturnable<Double> cir) {
        Mob mob = ((NodeEvaluatorAccessor) this).getMob();
        if (mob instanceof Pebble pebble && pebble.getSize() == 1) {
            cir.setReturnValue((double) mob.maxUpStep());
        }
    }
}