package net.dainplay.rpgworldmod.sounds;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.RegistryObject;

import static net.dainplay.rpgworldmod.sounds.RPGSounds.ARBOR_FUEL_EMULSION;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ARMOR_EQUIP_FIREPROOF_SKIRT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ARMOR_EQUIP_LIVING_WOOD;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BHLEE_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BHLEE_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BHLEE_FLOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BHLEE_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BIBBIT_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BIBBIT_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_ALTERATE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_CONJURE_BIG;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_CONJURE_END;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_CONJURE_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_CONJURE_SMALL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_CONJURE_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_DESTRUCTION_END;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_DESTRUCTION_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_DESTRUCTION_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_EXTRACT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_FAIL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_INSERT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BOTTOMLESS_STONE_STALACTITE_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_AGGRO;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_EAT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_SCREECH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_SLEEP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_SNIFF;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BRAMBLEFOX_SPIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_PURR_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_PURR_DASH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_PURR_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_PURR_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_PURR_SPIN;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_SPIKE_HIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.BURR_SPIKE_MISS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.COILCARROT_DIG;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.COILCARROT_INSERT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.COILCARROT_PULL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILLHOG_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILLHOG_ATTACK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILLHOG_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILLHOG_DRILL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILLHOG_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILL_SPEAR_HIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILL_SPEAR_HIT_GROUND;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILL_SPEAR_RETURN;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.DRILL_SPEAR_THROW;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.EMBER_GEM_EXTINGUISH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.EMBER_GEM_IGNITE_BLOCK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.EMBER_GEM_IGNITE_ENTITY;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.EMBER_GEM_SNAP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_ATTACK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_ATTRACT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_CLOSE_HOLLOW;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_OPEN_HOLLOW;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_ROOTS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_SHAKE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_SLEEP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ENT_WAKE_UP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FAIRAPIER_SEED_HIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FAIRAPIER_SEED_MISS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FAIRAPIER_SEED_THROW;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FAIRAPIER_WILTS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIREFLANTERN_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIREFLANTERN_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIREFLANTERN_FALL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIREFLANTERN_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIREFLANTERN_IMPACT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIRE_CATCHER_HUNGRY;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FIRE_CATCHER_NOT_HUNGRY;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FRIENDLY_RAVAGER_DASH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FRIENDLY_RAVAGER_DASH_READY;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FRIENDLY_RAVAGER_EQUIP_SADDLE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.FRIENDLY_RAVAGER_UNEQUIP_SADDLE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.GASBASS_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.GASBASS_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.GASBASS_FLOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.GASBASS_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.GOLDEN_TOKEN_FAIL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.GUITAR_AX_PLAY;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.HURRICARROT_HISS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.HURRICARROT_SWOOSH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.HURRICARROT_THROW;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.INACARROT_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.INACARROT_FLEE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.INACARROT_HISS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.INHALE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.LIVING_WOOD_BOW_BREAK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.LIVING_WOOD_BOW_PULL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.LIVING_WOOD_BOW_TIE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MINTOBAT_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MINTOBAT_ATTACK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MINTOBAT_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MINTOBAT_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSQUITO_SWARM_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSQUITO_SWARM_ATTACK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSQUITO_SWARM_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSSFRONT_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSSFRONT_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSSFRONT_FLOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSSFRONT_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MOSSIOSIS_CONVERTED;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MUSIC_BIOME_RIE_WEALD;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MUSIC_BIOME_RIE_WEALD_FOG;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MUSIC_DISC_HOWLING;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MUSIC_DISC_RAIN_A_SIDE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MUSIC_DISC_RAIN_B_SIDE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.MUSIC_DISC_TIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PARALISED;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PEBBLE_FUSION;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PEBBLE_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PEBBLE_POOF;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PEBBLE_SPLIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PLATINUMFISH_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PLATINUMFISH_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PLATINUMFISH_FLOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PLATINUMFISH_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PRISMARINE_SHARD_HIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.PRISMARINE_SHARD_MISS;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_ATTACK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_BITE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_EAT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_EXTINGUISH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_FIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_SPIN;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RAZORLEAF_SPIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.RIE_FRUIT_SPLAT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SHEENTROUT_AMBIENT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SHEENTROUT_DEATH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SHEENTROUT_FLOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SHEENTROUT_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SITTING_BIBBIT_HURT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ALTERATION_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ALTERATION_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ALTERATION_PILLAGER;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ALTERATION_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ALTERATION_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_CONJURATION_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_CONJURATION_PILLAGER;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_CONJURATION_PILLAGER_PREPARE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_CONJURATION_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_CONJURATION_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_EMBER_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_EMBER_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_EMBER_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_ENDER_EYE_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_ENDER_EYE_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_ENDER_EYE_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_HEART_OF_THE_SEA_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_HEART_OF_THE_SEA_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_HEART_OF_THE_SEA_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_HEART_OF_THE_SEA_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_NETHER_STAR_CHARGE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_NETHER_STAR_HIT_BLOCK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_NETHER_STAR_HIT_ENTITY;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_NETHER_STAR_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_NETHER_STAR_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_NETHER_STAR_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_DESTRUCTION_PILLAGER;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_PILLAGER;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_PILLAGER_MOVE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_PILLAGER_PREPARE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_ILLUSION_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_NECROMANCY_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_NECROMANCY_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_NECROMANCY_NETHER_STAR_PRIMED;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_NECROMANCY_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_NECROMANCY_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_RESTORATION_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_RESTORATION_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_RESTORATION_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.SPELL_RESTORATION_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_BOTTOMLESS_STONE_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_BOTTOMLESS_STONE_FIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_BOTTOMLESS_STONE_ITEM;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_BOTTOMLESS_STONE_SCULK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_EMBER_GEM_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_EMBER_GEM_FIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_ENDER_EYE_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_ENDER_EYE_FIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_HEART_OF_THE_SEA_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_HEART_OF_THE_SEA_FIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_HEART_OF_THE_SEA_ITEM;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_HEART_OF_THE_SEA_SCULK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_LOOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_NETHER_STAR_CAST;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_NETHER_STAR_FIRE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_NETHER_STAR_ITEM;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_NETHER_STAR_SCULK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_START;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STAFF_STOP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STONE_SKIN_BREAK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.STONE_SKIN_DMG;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_BOUNCE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_BREAK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_FALL;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_HIT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_PLACE;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_STEP;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_SWING_CRACK;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TIRE_SWING_SWOOSH;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TREE_HOLLOW_GET;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TREE_HOLLOW_PUT;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.TRIANGLE_DING;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.WEATHER_CLOCK_DING;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.WEATHER_CLOCK_SWITCH_1;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.WEATHER_CLOCK_SWITCH_2;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.WEATHER_CLOCK_SWITCH_3;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.WEATHER_CLOCK_SWITCH_4;
import static net.dainplay.rpgworldmod.sounds.RPGSounds.ZAP;

public class ModSounds {
	public static void setup() {
		registerSounds();
	}

	public static void registerSounds() {
		MUSIC_BIOME_RIE_WEALD = registerSound("music.overworld.rie_weald");
		MUSIC_BIOME_RIE_WEALD_FOG = registerSound("music.overworld.rie_weald_fog");
		ZAP = registerSound("rpgworldmod.zap");
		PARALISED = registerSound("rpgworldmod.paralised");

		DRILL = registerSound("rpgworldmod.drill");

		DRILLHOG_ATTACK = registerSound("rpgworldmod.drillhog.attack");
		DRILLHOG_DRILL = registerSound("rpgworldmod.drillhog.drill");
		DRILLHOG_HURT = registerSound("rpgworldmod.drillhog.hit");
		DRILLHOG_DEATH = registerSound("rpgworldmod.drillhog.death");
		DRILLHOG_AMBIENT = registerSound("rpgworldmod.drillhog.ambient");

		BURR_PURR_SPIN = registerSound("rpgworldmod.burr_purr.spin");
		BURR_PURR_DASH = registerSound("rpgworldmod.burr_purr.dash");
		BURR_PURR_HURT = registerSound("rpgworldmod.burr_purr.hit");
		BURR_PURR_DEATH = registerSound("rpgworldmod.burr_purr.death");
		BURR_PURR_AMBIENT = registerSound("rpgworldmod.burr_purr.ambient");

		MINTOBAT_ATTACK = registerSound("rpgworldmod.mintobat.attack");
		MINTOBAT_HURT = registerSound("rpgworldmod.mintobat.hit");
		MINTOBAT_DEATH = registerSound("rpgworldmod.mintobat.death");
		MINTOBAT_AMBIENT = registerSound("rpgworldmod.mintobat.ambient");

		RAZORLEAF_HURT = registerSound("rpgworldmod.razorleaf.hurt");
		RAZORLEAF_DEATH = registerSound("rpgworldmod.razorleaf.death");
		RAZORLEAF_ATTACK = registerSound("rpgworldmod.razorleaf.attack");
		RAZORLEAF_FIRE = registerSound("rpgworldmod.razorleaf.fire");
		RAZORLEAF_EXTINGUISH = registerSound("rpgworldmod.razorleaf.extinguish");
		RAZORLEAF_SPIN = registerSound("rpgworldmod.razorleaf.spin");
		RAZORLEAF_BITE = registerSound("rpgworldmod.razorleaf.bite");
		RAZORLEAF_EAT = registerSound("rpgworldmod.razorleaf.eat");
		RAZORLEAF_SPIT = registerSound("rpgworldmod.razorleaf.spit");

		MOSQUITO_SWARM_ATTACK = registerSound("rpgworldmod.mosquito_swarm.attack");
		MOSQUITO_SWARM_DEATH = registerSound("rpgworldmod.mosquito_swarm.death");
		MOSQUITO_SWARM_AMBIENT = registerSound("rpgworldmod.mosquito_swarm.ambient");

		FIREFLANTERN_FALL = registerSound("rpgworldmod.fireflantern.fall");
		FIREFLANTERN_DEATH = registerSound("rpgworldmod.fireflantern.death");
		FIREFLANTERN_IMPACT = registerSound("rpgworldmod.fireflantern.impact");
		FIREFLANTERN_AMBIENT = registerSound("rpgworldmod.fireflantern.ambient");
		FIREFLANTERN_HURT = registerSound("rpgworldmod.fireflantern.hit");

		TRIANGLE_DING = registerSound("rpgworldmod.triangle_ding");
		GUITAR_AX_PLAY = registerSound("rpgworldmod.guitar_ax_play");

		BIBBIT_HURT = registerSound("rpgworldmod.bibbit.hit");
		SITTING_BIBBIT_HURT = registerSound("rpgworldmod.sitting_bibbit.hit");
		BIBBIT_DEATH = registerSound("rpgworldmod.bibbit.death");

		BRAMBLEFOX_HURT = registerSound("rpgworldmod.bramblefox.hit");
		BRAMBLEFOX_DEATH = registerSound("rpgworldmod.bramblefox.death");
		BRAMBLEFOX_AMBIENT = registerSound("rpgworldmod.bramblefox.ambient");
		BRAMBLEFOX_EAT = registerSound("rpgworldmod.bramblefox.eat");
		BRAMBLEFOX_SPIT = registerSound("rpgworldmod.bramblefox.spit");
		BRAMBLEFOX_SCREECH = registerSound("rpgworldmod.bramblefox.screech");
		BRAMBLEFOX_SLEEP = registerSound("rpgworldmod.bramblefox.sleep");
		BRAMBLEFOX_SNIFF = registerSound("rpgworldmod.bramblefox.sniff");
		BRAMBLEFOX_AGGRO = registerSound("rpgworldmod.bramblefox.aggro");

		TREE_HOLLOW_PUT = registerSound("rpgworldmod.hollow_put");
		TREE_HOLLOW_GET = registerSound("rpgworldmod.hollow_get");

		BURR_SPIKE_HIT = registerSound("rpgworldmod.burr_spike_hit");
		BURR_SPIKE_MISS = registerSound("rpgworldmod.burr_spike_miss");
		PRISMARINE_SHARD_HIT = registerSound("rpgworldmod.prismarine_shard_hit");
		PRISMARINE_SHARD_MISS = registerSound("rpgworldmod.prismarine_shard_miss");
		FAIRAPIER_SEED_THROW = registerSound("rpgworldmod.fairapier_seed_throw");
		FAIRAPIER_SEED_HIT = registerSound("rpgworldmod.fairapier_seed_hit");
		FAIRAPIER_SEED_MISS = registerSound("rpgworldmod.fairapier_seed_miss");
		FAIRAPIER_WILTS = registerSound("rpgworldmod.fairapier_wilts");

		MOSSIOSIS_CONVERTED = registerSound("rpgworldmod.mossiosis_converted");

		MUSIC_DISC_HOWLING = registerSound("rpgworldmod.music_disc_howling");
		MUSIC_DISC_TIRE = registerSound("rpgworldmod.music_disc_tire");
		MUSIC_DISC_RAIN_A_SIDE = registerSound("rpgworldmod.music_disc_rain_a_side");
		MUSIC_DISC_RAIN_B_SIDE = registerSound("rpgworldmod.music_disc_rain_b_side");

		PLATINUMFISH_AMBIENT = registerSound("rpgworldmod.platinumfish.ambient");
		PLATINUMFISH_DEATH = registerSound("rpgworldmod.platinumfish.death");
		PLATINUMFISH_HURT = registerSound("rpgworldmod.platinumfish.hurt");
		PLATINUMFISH_FLOP = registerSound("rpgworldmod.platinumfish.flop");
		MOSSFRONT_AMBIENT = registerSound("rpgworldmod.mossfront.ambient");
		MOSSFRONT_DEATH = registerSound("rpgworldmod.mossfront.death");
		MOSSFRONT_HURT = registerSound("rpgworldmod.mossfront.hurt");
		MOSSFRONT_FLOP = registerSound("rpgworldmod.mossfront.flop");
		BHLEE_AMBIENT = registerSound("rpgworldmod.bhlee.ambient");
		BHLEE_DEATH = registerSound("rpgworldmod.bhlee.death");
		BHLEE_HURT = registerSound("rpgworldmod.bhlee.hurt");
		BHLEE_FLOP = registerSound("rpgworldmod.bhlee.flop");
		SHEENTROUT_AMBIENT = registerSound("rpgworldmod.sheentrout.ambient");
		SHEENTROUT_DEATH = registerSound("rpgworldmod.sheentrout.death");
		SHEENTROUT_HURT = registerSound("rpgworldmod.sheentrout.hurt");
		SHEENTROUT_FLOP = registerSound("rpgworldmod.sheentrout.flop");
		GASBASS_AMBIENT = registerSound("rpgworldmod.gasbass.ambient");
		GASBASS_DEATH = registerSound("rpgworldmod.gasbass.death");
		GASBASS_HURT = registerSound("rpgworldmod.gasbass.hurt");
		GASBASS_FLOP = registerSound("rpgworldmod.gasbass.flop");

		ARBOR_FUEL_EMULSION = registerSound("rpgworldmod.arbor_fuel_emulsion");

		DRILL_SPEAR_HIT = registerSound("rpgworldmod.drill_spear_hit");
		DRILL_SPEAR_HIT_GROUND = registerSound("rpgworldmod.drill_spear_hit_ground");
		DRILL_SPEAR_THROW = registerSound("rpgworldmod.drill_spear_throw");
		DRILL_SPEAR_RETURN = registerSound("rpgworldmod.drill_spear_return");

		HURRICARROT_THROW = registerSound("rpgworldmod.hurricarrot_throw");
		HURRICARROT_SWOOSH = registerSound("rpgworldmod.hurricarrot_swoosh");
		HURRICARROT_HISS = registerSound("rpgworldmod.hurricarrot_hiss");

		INACARROT_HISS = registerSound("rpgworldmod.inacarrot_hiss");
		INACARROT_DEATH = registerSound("rpgworldmod.inacarrot_death");
		INACARROT_FLEE = registerSound("rpgworldmod.inacarrot_flee");

		GOLDEN_TOKEN_FAIL = registerSound("rpgworldmod.golden_token_fail");

		ARMOR_EQUIP_LIVING_WOOD = registerSound("rpgworldmod.armor_equip_living_wood");
		ARMOR_EQUIP_FIREPROOF_SKIRT = registerSound("rpgworldmod.armor_equip_fireproof_skirt");

		EMBER_GEM_SNAP = registerSound("rpgworldmod.ember_gem_snap");
		EMBER_GEM_IGNITE_BLOCK = registerSound("rpgworldmod.ember_gem_ignite_block");
		EMBER_GEM_IGNITE_ENTITY = registerSound("rpgworldmod.ember_gem_ignite_entity");
		EMBER_GEM_EXTINGUISH = registerSound("rpgworldmod.ember_gem_extinguish");

		INHALE = registerSound("rpgworldmod.inhale");

		FIRE_CATCHER_HUNGRY = registerSound("rpgworldmod.fire_catcher_hungry");
		FIRE_CATCHER_NOT_HUNGRY = registerSound("rpgworldmod.fire_catcher_not_hungry");

		RIE_FRUIT_SPLAT = registerSound("rpgworldmod.rie_fruit_splat");
		ENT_ROOTS = registerSound("rpgworldmod.ent_roots");

		ENT_WAKE_UP = registerSound("rpgworldmod.ent.wake_up");
		ENT_SLEEP = registerSound("rpgworldmod.ent.sleep");
		ENT_DEATH = registerSound("rpgworldmod.ent.death");
		ENT_ATTACK = registerSound("rpgworldmod.ent.attack");
		ENT_ATTRACT = registerSound("rpgworldmod.ent.attract");
		ENT_SHAKE = registerSound("rpgworldmod.ent.shake");
		ENT_OPEN_HOLLOW = registerSound("rpgworldmod.ent.open_hollow");
		ENT_CLOSE_HOLLOW = registerSound("rpgworldmod.ent.close_hollow");

		TIRE_BREAK = registerSound("rpgworldmod.block.tire.break");
		TIRE_STEP = registerSound("rpgworldmod.block.tire.step");
		TIRE_PLACE = registerSound("rpgworldmod.block.tire.place");
		TIRE_HIT = registerSound("rpgworldmod.block.tire.hit");
		TIRE_FALL = registerSound("rpgworldmod.block.tire.fall");
		TIRE_BOUNCE = registerSound("rpgworldmod.block.tire.bounce");

		TIRE_SWING_SWOOSH = registerSound("rpgworldmod.tire_swing.swoosh");
		TIRE_SWING_CRACK = registerSound("rpgworldmod.tire_swing.crack");

		LIVING_WOOD_BOW_TIE = registerSound("rpgworldmod.item.living_wood_bow.tie");
		LIVING_WOOD_BOW_PULL = registerSound("rpgworldmod.item.living_wood_bow.pull");
		LIVING_WOOD_BOW_BREAK = registerSound("rpgworldmod.item.living_wood_bow.break");

		COILCARROT_DIG = registerSound("rpgworldmod.block.coilcarrot_dig");
		COILCARROT_PULL = registerSound("rpgworldmod.block.coilcarrot_pull");
		COILCARROT_INSERT = registerSound("rpgworldmod.block.coilcarrot_insert");

		SPELL_DESTRUCTION_EMBER_START = registerSound("rpgworldmod.spell.destruction_ember_start");
		SPELL_DESTRUCTION_EMBER_LOOP = registerSound("rpgworldmod.spell.destruction_ember_loop");
		SPELL_DESTRUCTION_EMBER_STOP = registerSound("rpgworldmod.spell.destruction_ember_stop");
		SPELL_RESTORATION_START = registerSound("rpgworldmod.spell.restoration_start");
		SPELL_RESTORATION_LOOP = registerSound("rpgworldmod.spell.restoration_loop");
		SPELL_RESTORATION_STOP = registerSound("rpgworldmod.spell.restoration_stop");
		SPELL_RESTORATION_CAST = registerSound("rpgworldmod.spell.restoration_cast");
		SPELL_CONJURATION_START = registerSound("rpgworldmod.spell.conjuration_start");
		SPELL_CONJURATION_LOOP = registerSound("rpgworldmod.spell.conjuration_loop");
		SPELL_CONJURATION_STOP = registerSound("rpgworldmod.spell.conjuration_stop");
		SPELL_ALTERATION_START = registerSound("rpgworldmod.spell.alteration_start");
		SPELL_ALTERATION_LOOP = registerSound("rpgworldmod.spell.alteration_loop");
		SPELL_ALTERATION_STOP = registerSound("rpgworldmod.spell.alteration_stop");
		SPELL_ALTERATION_CAST = registerSound("rpgworldmod.spell.alteration_cast");
		SPELL_ILLUSION_START = registerSound("rpgworldmod.spell.illusion_start");
		SPELL_ILLUSION_LOOP = registerSound("rpgworldmod.spell.illusion_loop");
		SPELL_ILLUSION_STOP = registerSound("rpgworldmod.spell.illusion_stop");
		SPELL_ILLUSION_CAST = registerSound("rpgworldmod.spell.illusion_cast");
		SPELL_NECROMANCY_START = registerSound("rpgworldmod.spell.necromancy_start");
		SPELL_NECROMANCY_LOOP = registerSound("rpgworldmod.spell.necromancy_loop");
		SPELL_NECROMANCY_STOP = registerSound("rpgworldmod.spell.necromancy_stop");
		SPELL_NECROMANCY_CAST = registerSound("rpgworldmod.spell.necromancy_cast");
		STAFF_START = registerSound("rpgworldmod.staff.start");
		STAFF_LOOP = registerSound("rpgworldmod.staff.loop");
		STAFF_STOP = registerSound("rpgworldmod.staff.stop");
		STAFF_EMBER_GEM_CAST = registerSound("rpgworldmod.staff_ember_gem.cast");
		STAFF_ENDER_EYE_CAST = registerSound("rpgworldmod.staff_ender_eye.cast");
		STAFF_HEART_OF_THE_SEA_CAST = registerSound("rpgworldmod.staff_heart_of_the_sea.cast");
		STAFF_NETHER_STAR_CAST = registerSound("rpgworldmod.staff_nether_star.cast");
		STAFF_BOTTOMLESS_STONE_CAST = registerSound("rpgworldmod.staff_bottomless_stone.cast");
		STAFF_EMBER_GEM_FIRE = registerSound("rpgworldmod.staff_ember_gem.fire");
		STAFF_ENDER_EYE_FIRE = registerSound("rpgworldmod.staff_ender_eye.fire");
		STAFF_HEART_OF_THE_SEA_FIRE = registerSound("rpgworldmod.staff_heart_of_the_sea.fire");
		STAFF_NETHER_STAR_FIRE = registerSound("rpgworldmod.staff_nether_star.fire");
		STAFF_BOTTOMLESS_STONE_FIRE = registerSound("rpgworldmod.staff_bottomless_stone.fire");
		SPELL_DESTRUCTION_HEART_OF_THE_SEA_START = registerSound("rpgworldmod.spell.destruction_heart_of_the_sea_start");
		SPELL_DESTRUCTION_HEART_OF_THE_SEA_LOOP = registerSound("rpgworldmod.spell.destruction_heart_of_the_sea_loop");
		SPELL_DESTRUCTION_HEART_OF_THE_SEA_STOP = registerSound("rpgworldmod.spell.destruction_heart_of_the_sea_stop");
		SPELL_DESTRUCTION_HEART_OF_THE_SEA_CAST = registerSound("rpgworldmod.spell.destruction_heart_of_the_sea_cast");
		STAFF_HEART_OF_THE_SEA_ITEM = registerSound("rpgworldmod.staff_heart_of_the_sea.item");
		STAFF_BOTTOMLESS_STONE_ITEM = registerSound("rpgworldmod.staff_bottomless_stone.item");
		STAFF_NETHER_STAR_ITEM = registerSound("rpgworldmod.staff_nether_star.item");
		SPELL_DESTRUCTION_ENDER_EYE_START = registerSound("rpgworldmod.spell.destruction_ender_eye_start");
		SPELL_DESTRUCTION_ENDER_EYE_LOOP = registerSound("rpgworldmod.spell.destruction_ender_eye_loop");
		SPELL_DESTRUCTION_ENDER_EYE_STOP = registerSound("rpgworldmod.spell.destruction_ender_eye_stop");
		SPELL_DESTRUCTION_NETHER_STAR_CHARGE = registerSound("rpgworldmod.spell.destruction_nether_star_charge");
		SPELL_DESTRUCTION_NETHER_STAR_START = registerSound("rpgworldmod.spell.destruction_nether_star_start");
		SPELL_DESTRUCTION_NETHER_STAR_LOOP = registerSound("rpgworldmod.spell.destruction_nether_star_loop");
		SPELL_DESTRUCTION_NETHER_STAR_STOP = registerSound("rpgworldmod.spell.destruction_nether_star_stop");
		SPELL_DESTRUCTION_NETHER_STAR_HIT_ENTITY = registerSound("rpgworldmod.spell.destruction_nether_star_hit_entity");
		SPELL_DESTRUCTION_NETHER_STAR_HIT_BLOCK = registerSound("rpgworldmod.spell.destruction_nether_star_hit_block");
		SPELL_NECROMANCY_NETHER_STAR_PRIMED = registerSound("rpgworldmod.spell.necromancy_nether_star_primed");
		STAFF_HEART_OF_THE_SEA_SCULK = registerSound("rpgworldmod.staff_heart_of_the_sea.sculk");
		STAFF_NETHER_STAR_SCULK = registerSound("rpgworldmod.staff_nether_star.sculk");
		STAFF_BOTTOMLESS_STONE_SCULK = registerSound("rpgworldmod.staff_bottomless_stone.sculk");
		FRIENDLY_RAVAGER_EQUIP_SADDLE = registerSound("rpgworldmod.friendly_ravager.equip_saddle");
		FRIENDLY_RAVAGER_UNEQUIP_SADDLE = registerSound("rpgworldmod.friendly_ravager.unequip_saddle");
		FRIENDLY_RAVAGER_DASH = registerSound("rpgworldmod.friendly_ravager.dash");
		FRIENDLY_RAVAGER_DASH_READY = registerSound("rpgworldmod.friendly_ravager.dash_ready");
		SPELL_DESTRUCTION_PILLAGER = registerSound("rpgworldmod.spell.destruction_pillager");
		SPELL_CONJURATION_PILLAGER_PREPARE = registerSound("rpgworldmod.spell.conjuration_pillager_prepare");
		SPELL_CONJURATION_PILLAGER = registerSound("rpgworldmod.spell.conjuration_pillager");
		SPELL_ALTERATION_PILLAGER = registerSound("rpgworldmod.spell.alteration_pillager");
		SPELL_ILLUSION_PILLAGER_PREPARE = registerSound("rpgworldmod.spell.illusion_pillager_prepare");
		SPELL_ILLUSION_PILLAGER = registerSound("rpgworldmod.spell.illusion_pillager");
		SPELL_ILLUSION_PILLAGER_MOVE = registerSound("rpgworldmod.spell.illusion_pillager_move");

		WEATHER_CLOCK_DING = registerSound("rpgworldmod.block.weather_clock.ding");
		WEATHER_CLOCK_SWITCH_1 = registerSound("rpgworldmod.block.weather_clock.switch_1");
		WEATHER_CLOCK_SWITCH_2 = registerSound("rpgworldmod.block.weather_clock.switch_2");
		WEATHER_CLOCK_SWITCH_3 = registerSound("rpgworldmod.block.weather_clock.switch_3");
		WEATHER_CLOCK_SWITCH_4 = registerSound("rpgworldmod.block.weather_clock.switch_4");

		PEBBLE_FUSION = registerSound("rpgworldmod.pebble.fusion");
		PEBBLE_POOF = registerSound("rpgworldmod.pebble.poof");
		PEBBLE_HURT = registerSound("rpgworldmod.pebble.hurt");
		PEBBLE_SPLIT = registerSound("rpgworldmod.pebble.split");

		BOTTOMLESS_STONE_INSERT = registerSound("rpgworldmod.bottomless_stone.insert");
		BOTTOMLESS_STONE_EXTRACT = registerSound("rpgworldmod.bottomless_stone.extract");

		BOTTOMLESS_STONE_CONJURE_SMALL = registerSound("rpgworldmod.bottomless_stone.conjure_small");
		BOTTOMLESS_STONE_CONJURE_BIG = registerSound("rpgworldmod.bottomless_stone.conjure_big");
		BOTTOMLESS_STONE_CONJURE_START = registerSound("rpgworldmod.bottomless_stone.conjure_start");
		BOTTOMLESS_STONE_CONJURE_END = registerSound("rpgworldmod.bottomless_stone.conjure_end");
		BOTTOMLESS_STONE_CONJURE_LOOP = registerSound("rpgworldmod.bottomless_stone.conjure_loop");
		BOTTOMLESS_STONE_ALTERATE = registerSound("rpgworldmod.bottomless_stone.alterate");
		BOTTOMLESS_STONE_FAIL = registerSound("rpgworldmod.bottomless_stone.fail");
		BOTTOMLESS_STONE_DESTRUCTION_START = registerSound("rpgworldmod.bottomless_stone.destruction_start");
		BOTTOMLESS_STONE_DESTRUCTION_END = registerSound("rpgworldmod.bottomless_stone.destruction_end");
		BOTTOMLESS_STONE_DESTRUCTION_LOOP = registerSound("rpgworldmod.bottomless_stone.destruction_loop");
		BOTTOMLESS_STONE_STALACTITE_LOOP = registerSound("rpgworldmod.bottomless_stone.stalactite_loop");

		STONE_SKIN_DMG = registerSound("rpgworldmod.stone_skin.damage");
		STONE_SKIN_BREAK = registerSound("rpgworldmod.stone_skin.break");
	}

	private static RegistryObject<SoundEvent> registerSound(String name) {
		ResourceLocation location = new ResourceLocation(RPGworldMod.MOD_ID, name);
		SoundEvent event = SoundEvent.createVariableRangeEvent(location);
		return RPGworldMod.SOUND_EVENT_REGISTER.register(name, () -> event);
	}
}