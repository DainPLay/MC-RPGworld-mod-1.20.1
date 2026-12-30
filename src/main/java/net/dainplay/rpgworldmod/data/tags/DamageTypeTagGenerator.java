package net.dainplay.rpgworldmod.data.tags;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.damage.ModDamageTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class DamageTypeTagGenerator extends TagsProvider<DamageType> {
	public static final TagKey<DamageType> IS_SOUND = create("is_sound");

	public DamageTypeTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> future, ExistingFileHelper helper) {
		super(output, Registries.DAMAGE_TYPE, future, RPGworldMod.MOD_ID, helper);
	}

	private static TagKey<DamageType> create(String name) {
		return TagKey.create(Registries.DAMAGE_TYPE, RPGworldMod.prefix(name));
	}

	protected void addTags(HolderLookup.Provider provider) {
		this.tag(DamageTypeTags.BYPASSES_ARMOR).add(ModDamageTypes.MOSSIOSIS, ModDamageTypes.PETRIFICATION_BREAK, ModDamageTypes.SELF_PETRIFICATION_BREAK, ModDamageTypes.NECROSIS, ModDamageTypes.SCREAM, ModDamageTypes.DING, ModDamageTypes.NOTE_DING, ModDamageTypes.MOSQUITOS, ModDamageTypes.CORRUPTED_BEACON);
		this.tag(DamageTypeTags.BYPASSES_ENCHANTMENTS).add(ModDamageTypes.MOSSIOSIS, ModDamageTypes.PETRIFICATION_BREAK, ModDamageTypes.SELF_PETRIFICATION_BREAK, ModDamageTypes.NECROSIS, ModDamageTypes.MOSQUITOS);
		this.tag(DamageTypeTags.BYPASSES_COOLDOWN).add(ModDamageTypes.MOSSIOSIS, ModDamageTypes.PETRIFICATION_BREAK, ModDamageTypes.SELF_PETRIFICATION_BREAK, ModDamageTypes.NECROSIS, ModDamageTypes.SWALLOW, ModDamageTypes.ENT_SNAP, ModDamageTypes.STAB, ModDamageTypes.BITE, ModDamageTypes.INACARROT_BITE);
		this.tag(DamageTypeTags.IS_FIRE).add(ModDamageTypes.SWALLOW);
		this.tag(DamageTypeTags.BYPASSES_INVULNERABILITY).add(ModDamageTypes.SWALLOW, ModDamageTypes.NECROSIS);
		this.tag(DamageTypeTags.BYPASSES_EFFECTS).add(ModDamageTypes.MOSSIOSIS, ModDamageTypes.PETRIFICATION_BREAK, ModDamageTypes.SELF_PETRIFICATION_BREAK, ModDamageTypes.NECROSIS);
		this.tag(DamageTypeTags.BYPASSES_RESISTANCE).add(ModDamageTypes.MOSSIOSIS, ModDamageTypes.PETRIFICATION_BREAK, ModDamageTypes.SELF_PETRIFICATION_BREAK, ModDamageTypes.NECROSIS);
		this.tag(DamageTypeTags.BYPASSES_SHIELD).add(ModDamageTypes.MOSSIOSIS, ModDamageTypes.PETRIFICATION_BREAK, ModDamageTypes.SELF_PETRIFICATION_BREAK, ModDamageTypes.NECROSIS, ModDamageTypes.SCREAM, ModDamageTypes.DING, ModDamageTypes.NOTE_DING, ModDamageTypes.MOSQUITOS, ModDamageTypes.SWALLOW, ModDamageTypes.ENT_ROOTS, ModDamageTypes.SUMMONED_STALACTITE);
		this.tag(DamageTypeTags.DAMAGES_HELMET).add(ModDamageTypes.SCREAM, ModDamageTypes.DING, ModDamageTypes.NOTE_DING, ModDamageTypes.SUMMONED_STALACTITE);
		this.tag(DamageTypeTags.IS_PROJECTILE).add(ModDamageTypes.FAIRAPIER_SEED, ModDamageTypes.BURR_SPIKE, ModDamageTypes.PRISMARINE_SHARD, ModDamageTypes.ENT_RIE_FRUIT, ModDamageTypes.ENT_ROOTS);
		this.tag(DamageTypeTags.AVOIDS_GUARDIAN_THORNS).add(ModDamageTypes.SCREAM, ModDamageTypes.DING, ModDamageTypes.NOTE_DING, ModDamageTypes.MOSQUITOS, ModDamageTypes.FAIRAPIER_SEED, ModDamageTypes.BURR_SPIKE, ModDamageTypes.PRISMARINE_SHARD, ModDamageTypes.ENT_RIE_FRUIT, ModDamageTypes.CORRUPTED_BEACON);
		this.tag(DamageTypeTags.WITCH_RESISTANT_TO).add(ModDamageTypes.CORRUPTED_BEACON);
		this.tag(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH).add(ModDamageTypes.CORRUPTED_BEACON);
		this.tag(IS_SOUND).add(ModDamageTypes.SCREAM, ModDamageTypes.DING, ModDamageTypes.NOTE_DING, DamageTypes.SONIC_BOOM);
	}
}
