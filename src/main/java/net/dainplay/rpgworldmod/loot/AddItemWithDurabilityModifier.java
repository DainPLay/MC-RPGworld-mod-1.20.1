package net.dainplay.rpgworldmod.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.dainplay.rpgworldmod.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class AddItemWithDurabilityModifier extends LootModifier {

	public static final Codec<AddItemWithDurabilityModifier> CODEC = RecordCodecBuilder.create(inst ->
			codecStart(inst).apply(inst, AddItemWithDurabilityModifier::new));

	protected AddItemWithDurabilityModifier(LootItemCondition[] conditionsIn) {
		super(conditionsIn);
	}

	@Override
	public Codec<? extends IGlobalLootModifier> codec() {
		return CODEC;
	}

	@NotNull
	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
		generatedLoot.clear();

		ItemStack stack = new ItemStack(ModItems.RED_SPOT.get());
		int maxDamage = stack.getMaxDamage();
		int minDurability = (int) (maxDamage * 0.25);
		int durability = minDurability
				+ context.getRandom().nextInt(maxDamage - minDurability + 1);
		stack.setDamageValue(maxDamage - durability);

		generatedLoot.add(stack);
		return generatedLoot;
	}
}