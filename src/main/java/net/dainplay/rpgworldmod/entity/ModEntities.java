package net.dainplay.rpgworldmod.entity;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.entity.custom.Bhlee;
import net.dainplay.rpgworldmod.entity.custom.Bibbit;
import net.dainplay.rpgworldmod.entity.custom.Bramblefox;
import net.dainplay.rpgworldmod.entity.custom.Burr_purr;
import net.dainplay.rpgworldmod.entity.custom.ConjuredDolphin;
import net.dainplay.rpgworldmod.entity.custom.Drillhog;
import net.dainplay.rpgworldmod.entity.custom.EnderEyeViewEntity;
import net.dainplay.rpgworldmod.entity.custom.Fireflantern;
import net.dainplay.rpgworldmod.entity.custom.FriendlyRavager;
import net.dainplay.rpgworldmod.entity.custom.FriendlyVex;
import net.dainplay.rpgworldmod.entity.custom.Gasbass;
import net.dainplay.rpgworldmod.entity.custom.Mintobat;
import net.dainplay.rpgworldmod.entity.custom.ModBoat;
import net.dainplay.rpgworldmod.entity.custom.ModChestBoat;
import net.dainplay.rpgworldmod.entity.custom.MosquitoSwarm;
import net.dainplay.rpgworldmod.entity.custom.Mossfront;
import net.dainplay.rpgworldmod.entity.custom.Pebble;
import net.dainplay.rpgworldmod.entity.custom.Platinumfish;
import net.dainplay.rpgworldmod.entity.custom.Razorleaf;
import net.dainplay.rpgworldmod.entity.custom.Sheentrout;
import net.dainplay.rpgworldmod.entity.custom.TireSwingEntity;
import net.dainplay.rpgworldmod.entity.projectile.BurrSpikeEntity;
import net.dainplay.rpgworldmod.entity.projectile.EntRieFruitProjectile;
import net.dainplay.rpgworldmod.entity.projectile.EntRootsEntity;
import net.dainplay.rpgworldmod.entity.projectile.FairapierSeedEntity;
import net.dainplay.rpgworldmod.entity.projectile.PrismarineShardEntity;
import net.dainplay.rpgworldmod.entity.projectile.ProjectruffleArrowEntity;
import net.dainplay.rpgworldmod.entity.projectile.SummonedStalactiteEntity;
import net.dainplay.rpgworldmod.entity.projectile.ThrownDrillSpear;
import net.dainplay.rpgworldmod.entity.projectile.ThrownHurricarrot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = RPGworldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {
	public static final MobCategory RIE_MONSTER = MobCategory.create("rie_monster", "rpgworldmod:rie_monster", 12, false, false, 128);
	public static final MobCategory PEBBLES = MobCategory.create("pebbles", "rpgworldmod:pebbles", 12, false, false, 128);
	public static DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RPGworldMod.MOD_ID);
	public static final RegistryObject<EntityType<ProjectruffleArrowEntity>> PROJECTRUFFLE_ARROW = ENTITY_TYPES.register("projectruffle_arrow",
			() -> EntityType.Builder.of((EntityType.EntityFactory<ProjectruffleArrowEntity>) ProjectruffleArrowEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F).build("projectruffle_arrow"));
	public static final RegistryObject<EntityType<FairapierSeedEntity>> FAIRAPIER_SEED_PROJECTILE = ENTITY_TYPES.register("fairapier_seed_projectile",
			() -> EntityType.Builder.of((EntityType.EntityFactory<FairapierSeedEntity>) FairapierSeedEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F).build("fairapier_seed_projectile"));
	public static final RegistryObject<EntityType<BurrSpikeEntity>> BURR_SPIKE_PROJECTILE = ENTITY_TYPES.register("burr_spike_projectile",
			() -> EntityType.Builder.of((EntityType.EntityFactory<BurrSpikeEntity>) BurrSpikeEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F).build("burr_spike_projectile"));
	public static final RegistryObject<EntityType<PrismarineShardEntity>> PRISMARINE_SHARD_PROJECTILE = ENTITY_TYPES.register("prismarine_shard_projectile",
			() -> EntityType.Builder.of((EntityType.EntityFactory<PrismarineShardEntity>) PrismarineShardEntity::new, MobCategory.MISC)
					.sized(0.4F, 0.4F).build("prismarine_shard_projectile"));
	public static final RegistryObject<EntityType<ThrownDrillSpear>> DRILL_SPEAR_PROJECTILE = ENTITY_TYPES.register("drill_spear_projectile",
			() -> EntityType.Builder.of((EntityType.EntityFactory<ThrownDrillSpear>) ThrownDrillSpear::new, MobCategory.MISC)
					.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("drill_spear_projectile"));
	public static final RegistryObject<EntityType<ThrownHurricarrot>> HURRICARROT_PROJECTILE =
			ENTITY_TYPES.register("hurricarrot_projectile", () ->
					EntityType.Builder.<ThrownHurricarrot>of(ThrownHurricarrot::new, MobCategory.MISC)
							.sized(0.5F, 0.5F)
							.clientTrackingRange(4)
							.updateInterval(1)
							.build("hurricarrot_projectile")
			);
	public static final RegistryObject<EntityType<SummonedStalactiteEntity>> SUMMONED_STALACTITE =
			ENTITY_TYPES.register("summoned_stalactite",
					() -> EntityType.Builder.<SummonedStalactiteEntity>of(
									SummonedStalactiteEntity::new, MobCategory.MISC)
							.sized(0.98F, 0.98F)
							.clientTrackingRange(10)
							.updateInterval(20)
							.build("summoned_stalactite"));

	public static final RegistryObject<EntityType<EnderEyeViewEntity>> ENDER_EYE_VIEW = ENTITY_TYPES.register("ender_eye_view",
			() -> EntityType.Builder.<EnderEyeViewEntity>of(EnderEyeViewEntity::new, MobCategory.MISC)
					.sized(0.5f, 0.5f)
					.clientTrackingRange(64)
					.updateInterval(1)
					.build("ender_eye_view"));

	public static final RegistryObject<EntityType<EntRieFruitProjectile>> ENT_RIE_FRUIT_PROJECTILE =
			ENTITY_TYPES.register("ent_rie_fruit_projectile", () ->
					EntityType.Builder.<EntRieFruitProjectile>of(EntRieFruitProjectile::new, MobCategory.MISC)
							.sized(0.75f, 0.75f)
							.clientTrackingRange(4)
							.updateInterval(10)
							.build("ent_rie_fruit_projectile"));

	public static final RegistryObject<EntityType<EntRootsEntity>> ENT_ROOTS =
			ENTITY_TYPES.register("ent_roots", () ->
					EntityType.Builder.<EntRootsEntity>of(EntRootsEntity::new, MobCategory.MISC)
							.sized(0.5f, 0.5f)
							.clientTrackingRange(6)
							.updateInterval(2)
							.build("ent_roots"));

	public static final RegistryObject<EntityType<ModBoat>> MODBOAT = ENTITY_TYPES.register("modboat",
			() -> EntityType.Builder.of((EntityType.EntityFactory<ModBoat>) ModBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("modboat"));
	public static final RegistryObject<EntityType<ModChestBoat>> MODCHESTBOAT = ENTITY_TYPES.register("modchestboat",
			() -> EntityType.Builder.of((EntityType.EntityFactory<ModChestBoat>) ModChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("modboat"));

	public static final RegistryObject<EntityType<TireSwingEntity>> TIRE_SWING = ENTITY_TYPES.register("tire_swing",
			() -> EntityType.Builder.of(TireSwingEntity::new, MobCategory.MISC).sized(0.875F, 0.875F).clientTrackingRange(16).build("tire_swing"));

	public static final RegistryObject<EntityType<Bramblefox>> BRAMBLEFOX = ENTITY_TYPES.register("bramblefox",
			() -> EntityType.Builder.of(Bramblefox::new, MobCategory.CREATURE).sized(0.6F, 0.7F).clientTrackingRange(8).build("bramblefox"));
	public static final RegistryObject<EntityType<Mintobat>> MINTOBAT = ENTITY_TYPES.register("mintobat",
			() -> EntityType.Builder.of(Mintobat::new, RIE_MONSTER).sized(0.9F, 0.9F).clientTrackingRange(8).build("mintobat"));
	public static final RegistryObject<EntityType<Fireflantern>> FIREFLANTERN = ENTITY_TYPES.register("fireflantern",
			() -> EntityType.Builder.of(Fireflantern::new, RIE_MONSTER).sized(0.9F, 0.9F).clientTrackingRange(8).build("fireflantern"));
	public static final RegistryObject<EntityType<Burr_purr>> BURR_PURR = ENTITY_TYPES.register("burr_purr",
			() -> EntityType.Builder.of(Burr_purr::new, RIE_MONSTER).sized(0.6F, 0.6F).clientTrackingRange(8).build("burr_purr"));
	public static final RegistryObject<EntityType<Drillhog>> DRILLHOG = ENTITY_TYPES.register("drillhog",
			() -> EntityType.Builder.of(Drillhog::new, RIE_MONSTER).sized(0.9F, 0.9F).clientTrackingRange(8).build("drillhog"));
	public static final RegistryObject<EntityType<ConjuredDolphin>> CONJURED_DOLPHIN = ENTITY_TYPES.register("conjured_dolphin",
			() -> EntityType.Builder.of(ConjuredDolphin::new, MobCategory.WATER_CREATURE).sized(0.9F, 0.6F).build("conjured_dolphin"));
	public static final RegistryObject<EntityType<FriendlyVex>> FRIENDLY_VEX = ENTITY_TYPES.register("friendly_vex",
			() -> EntityType.Builder.of(FriendlyVex::new, MobCategory.MONSTER).fireImmune().sized(0.4F, 0.8F).clientTrackingRange(8).build("friendly_vex"));
	public static final RegistryObject<EntityType<FriendlyRavager>> FRIENDLY_RAVAGER = ENTITY_TYPES.register("friendly_ravager",
			() -> EntityType.Builder.of(FriendlyRavager::new, MobCategory.MONSTER).sized(1.95F, 2.2F).clientTrackingRange(10).build("friendly_ravager"));
	public static final RegistryObject<EntityType<MosquitoSwarm>> MOSQUITO_SWARM = ENTITY_TYPES.register("mosquito_swarm",
			() -> EntityType.Builder.of(MosquitoSwarm::new, RIE_MONSTER).sized(0.95F, 0.95F).clientTrackingRange(8).build("mosquito_swarm"));
	public static final RegistryObject<EntityType<Razorleaf>> RAZORLEAF = ENTITY_TYPES.register("razorleaf",
			() -> EntityType.Builder.of(Razorleaf::new, RIE_MONSTER).sized(1.8F, 2F).clientTrackingRange(8).build("razorleaf"));
	public static final RegistryObject<EntityType<Bibbit>> BIBBIT = ENTITY_TYPES.register("bibbit",
			() -> EntityType.Builder.of(Bibbit::new, MobCategory.CREATURE).sized(0.6F, 0.9F).clientTrackingRange(8).build("bibbit"));
	public static final RegistryObject<EntityType<Pebble>> PEBBLE = ENTITY_TYPES.register("pebble",
			() -> EntityType.Builder.of(Pebble::new, PEBBLES)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(8)
					.build("pebble"));
	public static final RegistryObject<EntityType<Platinumfish>> PLATINUMFISH = ENTITY_TYPES.register("platinumfish",
			() -> EntityType.Builder.of(Platinumfish::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).clientTrackingRange(4).build("platinumfish"));
	public static final RegistryObject<EntityType<Mossfront>> MOSSFRONT = ENTITY_TYPES.register("mossfront",
			() -> EntityType.Builder.of(Mossfront::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).clientTrackingRange(4).build("mossfront"));
	public static final RegistryObject<EntityType<Bhlee>> BHLEE = ENTITY_TYPES.register("bhlee",
			() -> EntityType.Builder.of(Bhlee::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).clientTrackingRange(4).build("bhlee"));
	public static final RegistryObject<EntityType<Sheentrout>> SHEENTROUT = ENTITY_TYPES.register("sheentrout",
			() -> EntityType.Builder.of(Sheentrout::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).clientTrackingRange(4).build("sheentrout"));
	public static final RegistryObject<EntityType<Gasbass>> GASBASS = ENTITY_TYPES.register("gasbass",
			() -> EntityType.Builder.of(Gasbass::new, MobCategory.WATER_AMBIENT).sized(0.5F, 0.3F).clientTrackingRange(4).build("gasbass"));

	private static <T extends Entity> Supplier<EntityType<T>> create(String key, EntityType.Builder<T> builder) {
		return ENTITY_TYPES.register(key, () -> builder.build(key));
	}

	@SubscribeEvent
	public static void registerEntities(SpawnPlacementRegisterEvent event) {
		event.register(BIBBIT.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Bibbit::checkBibbitSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(PEBBLE.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Pebble::checkPebbleSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(BRAMBLEFOX.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Bramblefox::checkBramblefoxSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(MINTOBAT.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mintobat::checkMintobatSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(FIREFLANTERN.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Fireflantern::checkFireflanternSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(BURR_PURR.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Burr_purr::checkBurr_purrSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(DRILLHOG.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Drillhog::checkDrillhogSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(RAZORLEAF.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Razorleaf::checkRazorleafSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(MOSQUITO_SWARM.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MosquitoSwarm::checkMosquitoSwarmSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(PLATINUMFISH.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(MOSSFRONT.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(BHLEE.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(SHEENTROUT.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(GASBASS.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Gasbass::checkGasbassSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(CONJURED_DOLPHIN.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(FRIENDLY_VEX.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
		event.register(FRIENDLY_RAVAGER.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
	}

}
