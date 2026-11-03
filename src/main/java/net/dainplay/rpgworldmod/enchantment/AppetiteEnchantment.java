package net.dainplay.rpgworldmod.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.DiggingEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class AppetiteEnchantment extends Enchantment {
	public AppetiteEnchantment(Rarity pRarity, EnchantmentCategory pCategory, EquipmentSlot... pApplicableSlots) {
		super(pRarity, pCategory, pApplicableSlots);
	}

	public int getMinCost(int pEnchantmentLevel) {
		return 1 + (pEnchantmentLevel - 1) * 8;
	}

	public int getMaxCost(int pEnchantmentLevel) {
		return this.getMinCost(pEnchantmentLevel) + 20;
	}

	@Override
	public int getMaxLevel() {
		return 5;
	}

	public boolean checkCompatibility(Enchantment pEnch) {
		return pEnch instanceof CollectionEnchantment ? false : super.checkCompatibility(pEnch);
	}
}