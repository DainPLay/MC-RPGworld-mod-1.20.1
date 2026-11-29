package net.dainplay.rpgworldmod.util;

import com.google.gson.JsonElement;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class MultiParentHelper {
	public static final int DEFAULT_MULTI_PARENT_DEPTH = 2;
	public static final Map<ResourceLocation, List<ResourceLocation>> SERVER_PARENTS = new ConcurrentHashMap<>();
	public static final Map<ResourceLocation, Integer> SHOW_DEPTH_IDS = new ConcurrentHashMap<>();
	public static final Map<ResourceLocation, Integer> DISPLAY_ORDER_IDS = new ConcurrentHashMap<>();
	public static final Map<ResourceLocation, Integer> LINE_COLOR_IDS = new ConcurrentHashMap<>();
	public static final Map<Advancement.Builder, List<ResourceLocation>> EXTRA_PARENT_IDS =
			Collections.synchronizedMap(new WeakHashMap<>());
	public static final Map<Advancement.Builder, Integer> SHOW_DEPTH_BUILDERS =
			Collections.synchronizedMap(new WeakHashMap<>());
	public static final Map<Advancement.Builder, Integer> DISPLAY_ORDER_BUILDERS =
			Collections.synchronizedMap(new WeakHashMap<>());
	public static final Map<Advancement.Builder, Integer> LINE_COLOR_BUILDERS =
			Collections.synchronizedMap(new WeakHashMap<>());
	public static final Map<Advancement.Builder, Boolean> RESOLVED =
			Collections.synchronizedMap(new WeakHashMap<>());
	public static final Map<ResourceLocation, List<ResourceLocation>> EXTRA_PARENT_IDS_BY_ID = new ConcurrentHashMap<>();
	public static final Map<ResourceLocation, Integer> SHOW_DEPTH_BY_ID = new ConcurrentHashMap<>();
	public static final Map<ResourceLocation, Integer> DISPLAY_ORDER_BY_ID = new ConcurrentHashMap<>();
	public static final Map<ResourceLocation, Integer> LINE_COLOR_BY_ID = new ConcurrentHashMap<>();
	public static final Map<Advancement, List<Advancement>> PARENTS =
			Collections.synchronizedMap(new IdentityHashMap<>());
	public static final ThreadLocal<java.util.Set<Object>> DRAWN =
			ThreadLocal.withInitial(java.util.HashSet::new);
	public static final ThreadLocal<java.util.Set<Object>> CONN =
			ThreadLocal.withInitial(java.util.HashSet::new);
	public static final Map<Advancement, int[]> CHANNEL_XS = new ConcurrentHashMap<>();
	public static final Map<Advancement, Map<Advancement, Integer>> DETOURS = new ConcurrentHashMap<>();

	private MultiParentHelper() {
	}

	public static List<Advancement> getParents(Advancement adv) {
		List<Advancement> list = PARENTS.get(adv);
		return list != null ? list : Collections.emptyList();
	}

	public static List<ResourceLocation> getExtraParents(Advancement.Builder builder) {
		List<ResourceLocation> list = EXTRA_PARENT_IDS.get(builder);
		return list != null ? list : Collections.emptyList();
	}

	public static void addExtraParent(Advancement.Builder builder, ResourceLocation id) {
		EXTRA_PARENT_IDS.computeIfAbsent(builder, b -> new ArrayList<>()).add(id);
	}

	public static int getShowDepth(Advancement adv) {
		Integer d = SHOW_DEPTH_BY_ID.get(adv.getId());
		return d != null ? d : 0;
	}

	public static int getShowDepth(Advancement.Builder builder) {
		Integer d = SHOW_DEPTH_BUILDERS.get(builder);
		return d != null ? d : 0;
	}

	public static int getEffectiveShowDepth(Advancement adv) {
		Integer d = SHOW_DEPTH_BY_ID.get(adv.getId());
		return d != null && d > 0 ? d : DEFAULT_MULTI_PARENT_DEPTH;
	}

	public static Integer getExplicitDisplayOrder(Advancement adv) {
		return DISPLAY_ORDER_BY_ID.get(adv.getId());
	}

	public static Integer getExplicitDisplayOrder(Advancement.Builder builder) {
		return DISPLAY_ORDER_BUILDERS.get(builder);
	}


	public static Integer getLineColor(Advancement adv) {
		return LINE_COLOR_BY_ID.get(adv.getId());
	}

	public static Integer getLineColor(Advancement.Builder builder) {
		return LINE_COLOR_BUILDERS.get(builder);
	}


	public static Integer parseColor(JsonElement el) {
		if (el == null || el.isJsonNull()) return null;
		try {
			if (el.getAsJsonPrimitive().isNumber()) {
				long v = el.getAsLong();
				int c = (int) v;
				if (v >= 0 && v <= 0xFFFFFFL) c |= 0xFF000000;
				return c;
			}
			if (el.getAsJsonPrimitive().isString()) {
				String s = el.getAsString().trim();
				if (s.startsWith("#")) s = s.substring(1);
				if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
				long v = Long.parseLong(s, 16);
				int c;
				if (s.length() <= 6) c = (int) (v | 0xFF000000L);
				else c = (int) v;
				return c;
			}
		} catch (Exception ignored) {

		}
		return null;
	}

	public static void clearRuntime() {
		RESOLVED.clear();
		PARENTS.clear();
		CHANNEL_XS.clear();
		DETOURS.clear();
	}

	public static void clearAll() {
		SERVER_PARENTS.clear();
		SHOW_DEPTH_IDS.clear();
		DISPLAY_ORDER_IDS.clear();
		LINE_COLOR_IDS.clear();
		EXTRA_PARENT_IDS_BY_ID.clear();
		SHOW_DEPTH_BY_ID.clear();
		DISPLAY_ORDER_BY_ID.clear();
		LINE_COLOR_BY_ID.clear();
		CHANNEL_XS.clear();
		clearRuntime();
	}

	public static List<Advancement> getAllParents(Advancement adv) {
		List<Advancement> result = new ArrayList<>();
		if (adv.getParent() != null) result.add(adv.getParent());
		for (Advancement p : getParents(adv)) {
			if (!result.contains(p)) result.add(p);
		}
		return result;
	}
}