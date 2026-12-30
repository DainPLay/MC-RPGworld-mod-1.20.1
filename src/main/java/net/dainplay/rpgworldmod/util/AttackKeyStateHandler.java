package net.dainplay.rpgworldmod.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AttackKeyStateHandler {
	private static final Map<UUID, Boolean> ATTACK_KEY_STATE = new ConcurrentHashMap<>();

	public static void setAttackKeyPressed(UUID playerId, boolean pressed) {
		ATTACK_KEY_STATE.put(playerId, pressed);
	}

	public static boolean isAttackKeyPressed(UUID playerId) {
		return ATTACK_KEY_STATE.getOrDefault(playerId, false);
	}

	public static void clear(UUID playerId) {
		ATTACK_KEY_STATE.remove(playerId);
	}
}