package net.dainplay.rpgworldmod.util;

public final class BiomeWeatherContext {

	private static final ThreadLocal<Mode> MODE = new ThreadLocal<>();

	private BiomeWeatherContext() {
	}

	public static void push(Mode mode) {
		MODE.set(mode);
	}

	public static void pop() {
		MODE.remove();
	}

	public static Mode current() {
		return MODE.get();
	}

	public static boolean isForcedRain() {
		return current() == Mode.RAIN;
	}

	public static boolean isForcedSnow() {
		return current() == Mode.SNOW;
	}

	public static boolean isForcedClearHot() {
		return current() == Mode.CLEAR_HOT;
	}

	public enum Mode {RAIN, SNOW, CLEAR_HOT}
}