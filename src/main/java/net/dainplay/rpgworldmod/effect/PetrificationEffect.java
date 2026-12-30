package net.dainplay.rpgworldmod.effect;


import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class PetrificationEffect extends MobEffect {

	public PetrificationEffect(MobEffectCategory mobEffectCategory, int color) {
		super(mobEffectCategory, color);
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		if (entity instanceof Mob mob) {
			mob.setNoAi(amplifier >= 8);
			mob.setSilent(amplifier >= 8);
			if (amplifier >= 8) {
				entity.walkAnimation.setSpeed(0.0F);
			}

		}
		super.applyEffectTick(entity, amplifier);
	}

	public boolean isDurationEffectTick(int i, int j) {
		return true;
	}
}