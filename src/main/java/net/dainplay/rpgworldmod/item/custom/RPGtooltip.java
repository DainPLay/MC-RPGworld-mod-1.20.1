package net.dainplay.rpgworldmod.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface RPGtooltip {
	default MutableComponent getDisplayName(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".desc");
	}

	default MutableComponent getDisplayFeatures(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".features",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getDisplayControls(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".controls",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getEffectDuration1(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".effect_duration1",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getEffectDuration2(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".effect_duration2",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getEffectDuration3(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".effect_duration3",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getWeather(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".weather",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getWeather1(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".weather_1",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getWeather2(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".weather_2",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getWeather3(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".weather_3",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	default MutableComponent getWeather4(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".weather_4",
				getFirstPredicate(item),
				getSecondPredicate(item));
	}

	// ============ Guides (для предметов с многострочной инструкцией) ============

	default boolean hasGuides(ItemStack item) {
		return false;
	}

	default MutableComponent getGuideHeader1(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".insert_guide");
	}

	default MutableComponent getGuideLine1(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".insert_guide_1",
				getFirstPredicate(item));
	}

	default MutableComponent getGuideLine2(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".insert_guide_2",
				getFirstPredicate(item));
	}

	default MutableComponent getGuideHeader2(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".remove_guide");
	}

	default MutableComponent getGuideLine3(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".remove_guide_1",
				getFirstPredicate(item));
	}

	default MutableComponent getGuideLine4(ItemStack item) {
		return Component.translatable(((Item) this).getDescriptionId(item) + ".remove_guide_2",
				getFirstPredicate(item));
	}

	// ============ Leading lines (строки, рисуемые самыми первыми) ============

	default List<Component> getLeadingLines(ItemStack item) {
		return List.of();
	}

	// ============ Остальные члены интерфейса ============

	default String getFirstPredicate(ItemStack item) {
		return "";
	}

	default String getSecondPredicate(ItemStack item) {
		return "";
	}

	default boolean hasControls(ItemStack item) {
		return false;
	}

	default boolean hasFeatures(ItemStack item) {
		return true;
	}

	default boolean hasComment(ItemStack item) {
		return true;
	}

	default boolean hasTarget(ItemStack item) {
		return false;
	}

	default int textLength(ItemStack item) {
		return 25;
	}

	default boolean hasSelectedColor(ItemStack item) {
		return false;
	}
}