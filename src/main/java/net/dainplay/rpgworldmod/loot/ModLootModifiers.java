package net.dainplay.rpgworldmod.loot;

import com.mojang.serialization.Codec;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModLootModifiers {
	public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, RPGworldMod.MOD_ID);

	public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_ITEM =
			LOOT_MODIFIER_SERIALIZERS.register("add_item", AddItemModifier.CODEC);
	public static final RegistryObject<Codec<? extends IGlobalLootModifier>> REPLACE_ITEM =
			LOOT_MODIFIER_SERIALIZERS.register("replace_item", ReplaceItemModifier.CODEC);
	public static final RegistryObject<Codec<? extends IGlobalLootModifier>> REPLACE_ITEM_CHANCE =
			LOOT_MODIFIER_SERIALIZERS.register("replace_item_chance", ReplaceItemChanceModifier.CODEC);
	public static final RegistryObject<Codec<SmeltingModifier>> TOOL_SMELTING =
			LOOT_MODIFIER_SERIALIZERS.register("tool_smelting", () -> SmeltingModifier.CODEC);
	public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_ENCHANTED_SCROLL =
			LOOT_MODIFIER_SERIALIZERS.register("add_enchanted_scroll", AddEnchantedScrollModifier.CODEC);
	public static final RegistryObject<Codec<NetherStarScrollPickaxeModifier>> NETHER_STAR_PICKAXE =
			LOOT_MODIFIER_SERIALIZERS.register("nether_star_pickaxe", () -> NetherStarScrollPickaxeModifier.CODEC);
	public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_DAGGER =
			LOOT_MODIFIER_SERIALIZERS.register("add_dagger", AddDaggerModifier.CODEC);
	public static final RegistryObject<Codec<AddItemWithDurabilityModifier>> ADD_ITEM_WITH_DURABILITY =
			LOOT_MODIFIER_SERIALIZERS.register("add_item_with_durability",
					() -> AddItemWithDurabilityModifier.CODEC);


	public static void register(IEventBus eventBus) {
		LOOT_MODIFIER_SERIALIZERS.register(eventBus);
	}
}
