package net.dainplay.rpgworldmod.entity.client.model;

import java.util.HashMap;
import java.util.Map;

public class PebbleMergeContexts {
	private static final Map<Integer, PebbleMergeRenderContext> CONTEXTS = new HashMap<>();

	public static void put(int entityId, PebbleMergeRenderContext ctx) {
		CONTEXTS.put(entityId, ctx);
	}

	public static PebbleMergeRenderContext get(int entityId) {
		return CONTEXTS.get(entityId);
	}

	public static void remove(int entityId) {
		CONTEXTS.remove(entityId);
	}
}