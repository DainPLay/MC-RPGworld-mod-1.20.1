package net.dainplay.rpgworldmod.block.entity.custom;

import net.dainplay.rpgworldmod.block.custom.WeatherClockBlock;
import net.dainplay.rpgworldmod.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WeatherClockBlockEntity extends BlockEntity {

	public static final int ANIMATION_DURATION_TICKS = 10;

	private int lastSeenWeather;
	private boolean lastSeenBroken;


	private long lastWeatherChangeTick = -1L;


	private float prevAngle;
	private float targetAngle;
	private float animationProgress = 1f;
	private float prevAnimationProgress = 1f;


	private float brokenPrevRotation;
	private float brokenRotation;
	private float brokenRota;
	private long brokenLastTick = -1L;

	public WeatherClockBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.WEATHER_CLOCK_BLOCK_ENTITY.get(), pos, state);
		this.lastSeenWeather = state.getValue(WeatherClockBlock.WEATHER);
		this.lastSeenBroken = state.getValue(WeatherClockBlock.BROKEN);
		this.prevAngle = angleFor(lastSeenWeather);
		this.targetAngle = this.prevAngle;
		this.brokenRotation = Mth.positiveModulo(this.prevAngle / 360f, 1f);
		this.brokenPrevRotation = this.brokenRotation;
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, WeatherClockBlockEntity be) {
		be.prevAnimationProgress = be.animationProgress;

		boolean broken = state.getValue(WeatherClockBlock.BROKEN);
		if (broken != be.lastSeenBroken) {
			be.lastSeenBroken = broken;
			if (broken) {
				float displayed = be.getInterpolatedAngle(1f);
				be.brokenRotation = Mth.positiveModulo(displayed / 360f, 1f);
				be.brokenPrevRotation = be.brokenRotation;
				be.brokenRota = 0f;
				be.brokenLastTick = -1L;
			}
		}

		if (broken) {
			be.tickBrokenWobble(level);
			return;
		}

		int curWeather = state.getValue(WeatherClockBlock.WEATHER);
		if (curWeather != be.lastSeenWeather) {
			float displayed = Mth.lerp(be.animationProgress, be.prevAngle, be.targetAngle);
			be.prevAngle = displayed;
			be.targetAngle = normalizeTarget(displayed, angleFor(curWeather));
			be.prevAnimationProgress = 0f;
			be.animationProgress = 0f;
			be.lastSeenWeather = curWeather;
		} else if (be.animationProgress < 1f) {
			be.animationProgress = Math.min(1f,
					be.animationProgress + 1f / ANIMATION_DURATION_TICKS);
		}
	}

	private static float angleFor(int weather) {
		return switch (weather) {
			case 1 -> 45f;
			case 2 -> 315f;
			case 3 -> 225f;
			case 4 -> 135f;
			default -> 0f;
		};
	}

	private static float normalizeTarget(float from, float to) {
		float diff = to - from;
		while (diff > 180f) diff -= 360f;
		while (diff < -180f) diff += 360f;
		return from + diff;
	}

	public long getLastWeatherChangeTick() {
		return this.lastWeatherChangeTick;
	}

	public void setLastWeatherChangeTick(long tick) {
		this.lastWeatherChangeTick = tick;
	}

	private void tickBrokenWobble(Level level) {
		this.brokenPrevRotation = this.brokenRotation;

		long now = level.getGameTime();
		if (now == this.brokenLastTick) return;
		this.brokenLastTick = now;

		double target = level.random.nextDouble();
		double d0 = target - this.brokenRotation;
		d0 = Mth.positiveModulo(d0 + 0.5D, 1.0D) - 0.5D;

		this.brokenRota += (float) (d0 * 0.1D);
		this.brokenRota *= 0.9f;
		this.brokenRotation = (float) Mth.positiveModulo(this.brokenRotation + this.brokenRota, 1.0D);
	}

	public float getInterpolatedAngle(float partialTick) {
		BlockState state = this.getBlockState();
		if (state.getValue(WeatherClockBlock.BROKEN)) {
			float diff = this.brokenRotation - this.brokenPrevRotation;
			diff = Mth.positiveModulo(diff + 0.5f, 1.0f) - 0.5f;
			float lerped = this.brokenPrevRotation + diff * partialTick;
			return Mth.positiveModulo(lerped, 1.0f) * 360f;
		}

		float progress = Mth.lerp(partialTick, this.prevAnimationProgress, this.animationProgress);
		progress = Mth.clamp(progress, 0f, 1f);
		float eased = progress * progress * (3f - 2f * progress);
		return Mth.lerp(eased, this.prevAngle, this.targetAngle);
	}
}