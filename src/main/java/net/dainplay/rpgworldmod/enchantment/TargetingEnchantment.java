package net.dainplay.rpgworldmod.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.MendingEnchantment;

public class TargetingEnchantment extends Enchantment {
	public TargetingEnchantment(Rarity pRarity, EnchantmentCategory pCategory, EquipmentSlot... pApplicableSlots) {
		super(pRarity, pCategory, pApplicableSlots);
	}

	public int getMinCost(int pEnchantmentLevel) {
		return 12;
	}

	public int getMaxCost(int pEnchantmentLevel) {
		return 25;
	}

}