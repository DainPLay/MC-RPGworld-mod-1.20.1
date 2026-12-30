package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.util.PetrificationBreakHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PistonMovingBlockEntity.class)
public abstract class PistonMovingBlockEntityMixin {


	@Redirect(
			method = "moveEntityByPiston",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/Entity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"
			)
	)
	private static void rpgworldmod$redirectPistonMove(Entity entity, MoverType moverType, Vec3 movement) {
		if (entity instanceof LivingEntity living
				&& living.isAlive()
				&& PetrificationBreakHandler.isPetrified(living)) {

			PetrificationBreakHandler.destroyByPiston(living);
			return;
		}

		entity.move(moverType, movement);
	}
}