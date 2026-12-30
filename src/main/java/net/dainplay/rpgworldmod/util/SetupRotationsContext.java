package net.dainplay.rpgworldmod.util;

public final class SetupRotationsContext {
	private static final ThreadLocal<Boolean> PETRIFIED = ThreadLocal.withInitial(() -> false);

	public static boolean isPetrified() {
		return PETRIFIED.get();
	}

	public static void setPetrified(boolean value) {
		PETRIFIED.set(value);
	}
}