package net.dainplay.rpgworldmod.entity.client;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.entity.ModEntities;
import net.dainplay.rpgworldmod.entity.client.model.BhleeModel;
import net.dainplay.rpgworldmod.entity.client.model.BibbitArmorModel;
import net.dainplay.rpgworldmod.entity.client.model.BibbitModel;
import net.dainplay.rpgworldmod.entity.client.model.BramblefoxModel;
import net.dainplay.rpgworldmod.entity.client.model.Burr_purrModel;
import net.dainplay.rpgworldmod.entity.client.model.DrillSpearModel;
import net.dainplay.rpgworldmod.entity.client.model.DrillhogModel;
import net.dainplay.rpgworldmod.entity.client.model.EntRootsModel;
import net.dainplay.rpgworldmod.entity.client.model.FireflanternModel;
import net.dainplay.rpgworldmod.entity.client.model.GasbassModel;
import net.dainplay.rpgworldmod.entity.client.model.LivingWoodArmorModel;
import net.dainplay.rpgworldmod.entity.client.model.MintobatModel;
import net.dainplay.rpgworldmod.entity.client.model.MossfrontModel;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_1_1;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_1_2;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_1_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_2_1;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_2_2;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_2_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_3;
import net.dainplay.rpgworldmod.entity.client.model.PebbleModel_4;
import net.dainplay.rpgworldmod.entity.client.model.PlatinumfishModel;
import net.dainplay.rpgworldmod.entity.client.model.PrismarineShardModel;
import net.dainplay.rpgworldmod.entity.client.model.RazorleafModel;
import net.dainplay.rpgworldmod.entity.client.model.SheentroutModel;
import net.dainplay.rpgworldmod.entity.client.model.SkirtModel;
import net.dainplay.rpgworldmod.entity.client.model.TireSwingModel;
import net.dainplay.rpgworldmod.entity.client.render.BhleeRenderer;
import net.dainplay.rpgworldmod.entity.client.render.BibbitRenderer;
import net.dainplay.rpgworldmod.entity.client.render.BoundEntityRenderer;
import net.dainplay.rpgworldmod.entity.client.render.BramblefoxRenderer;
import net.dainplay.rpgworldmod.entity.client.render.BurrSpikeRenderer;
import net.dainplay.rpgworldmod.entity.client.render.Burr_purrRenderer;
import net.dainplay.rpgworldmod.entity.client.render.ConjuredDolphinRenderer;
import net.dainplay.rpgworldmod.entity.client.render.DrillhogRenderer;
import net.dainplay.rpgworldmod.entity.client.render.EnderEyeViewRenderer;
import net.dainplay.rpgworldmod.entity.client.render.EntRieFruitProjectileRenderer;
import net.dainplay.rpgworldmod.entity.client.render.EntRootsRenderer;
import net.dainplay.rpgworldmod.entity.client.render.FairapierSeedRenderer;
import net.dainplay.rpgworldmod.entity.client.render.FireflanternRenderer;
import net.dainplay.rpgworldmod.entity.client.render.FriendlyRavagerRenderer;
import net.dainplay.rpgworldmod.entity.client.render.GasbassRenderer;
import net.dainplay.rpgworldmod.entity.client.render.MintobatRenderer;
import net.dainplay.rpgworldmod.entity.client.render.ModBoatRenderer;
import net.dainplay.rpgworldmod.entity.client.render.MosquitoSwarmRenderer;
import net.dainplay.rpgworldmod.entity.client.render.MossfrontRenderer;
import net.dainplay.rpgworldmod.entity.client.render.PebbleRenderer;
import net.dainplay.rpgworldmod.entity.client.render.PlatinumfishRenderer;
import net.dainplay.rpgworldmod.entity.client.render.PrismarineShardRenderer;
import net.dainplay.rpgworldmod.entity.client.render.ProjectruffleArrowRenderer;
import net.dainplay.rpgworldmod.entity.client.render.RazorleafRenderer;
import net.dainplay.rpgworldmod.entity.client.render.SheentroutRenderer;
import net.dainplay.rpgworldmod.entity.client.render.SummonedStalactiteRenderer;
import net.dainplay.rpgworldmod.entity.client.render.ThrownDrillSpearRenderer;
import net.dainplay.rpgworldmod.entity.client.render.ThrownHurricarrotRenderer;
import net.dainplay.rpgworldmod.entity.client.render.TireSwingRenderer;
import net.dainplay.rpgworldmod.entity.custom.ModBoat;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = RPGworldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class EntityRendererHandler {
	@SubscribeEvent
	public static void doSetup(FMLClientSetupEvent event) {
		EntityRenderers.register(ModEntities.PROJECTRUFFLE_ARROW.get(), ProjectruffleArrowRenderer::new);
		EntityRenderers.register(ModEntities.FAIRAPIER_SEED_PROJECTILE.get(), FairapierSeedRenderer::new);
		EntityRenderers.register(ModEntities.BURR_SPIKE_PROJECTILE.get(), BurrSpikeRenderer::new);
		EntityRenderers.register(ModEntities.PRISMARINE_SHARD_PROJECTILE.get(), PrismarineShardRenderer::new);
		EntityRenderers.register(ModEntities.DRILL_SPEAR_PROJECTILE.get(), ThrownDrillSpearRenderer::new);
		EntityRenderers.register(ModEntities.HURRICARROT_PROJECTILE.get(), ThrownHurricarrotRenderer::new);
		EntityRenderers.register(ModEntities.ENT_ROOTS.get(), EntRootsRenderer::new);
		EntityRenderers.register(ModEntities.ENT_RIE_FRUIT_PROJECTILE.get(), EntRieFruitProjectileRenderer::new);
		EntityRenderers.register(ModEntities.ENDER_EYE_VIEW.get(), EnderEyeViewRenderer::new);
		MinecraftForge.EVENT_BUS.register(BoundEntityRenderer.class);
	}

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(BibbitModel.LAYER_LOCATION, BibbitModel::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_1_1.LAYER_LOCATION, PebbleModel_1_1::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_1_2.LAYER_LOCATION, PebbleModel_1_2::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_1_3.LAYER_LOCATION, PebbleModel_1_3::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_2_1.LAYER_LOCATION, PebbleModel_2_1::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_2_2.LAYER_LOCATION, PebbleModel_2_2::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_2_3.LAYER_LOCATION, PebbleModel_2_3::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_3.LAYER_LOCATION, PebbleModel_3::createBodyLayer);
		event.registerLayerDefinition(PebbleModel_4.LAYER_LOCATION, PebbleModel_4::createBodyLayer);
		event.registerLayerDefinition(BibbitArmorModel.LAYER_LOCATION, BibbitArmorModel::createBodyLayer);
		event.registerLayerDefinition(BramblefoxModel.LAYER_LOCATION, BramblefoxModel::createBodyLayer);
		event.registerLayerDefinition(MintobatModel.LAYER_LOCATION, MintobatModel::createBodyLayer);
		event.registerLayerDefinition(FireflanternModel.LAYER_LOCATION, FireflanternModel::createBodyLayer);
		event.registerLayerDefinition(Burr_purrModel.LAYER_LOCATION, Burr_purrModel::createBodyLayer);
		event.registerLayerDefinition(DrillhogModel.LAYER_LOCATION, DrillhogModel::createBodyLayer);
		event.registerLayerDefinition(RazorleafModel.LAYER_LOCATION, RazorleafModel::createBodyLayer);
		event.registerLayerDefinition(PlatinumfishModel.LAYER_LOCATION, PlatinumfishModel::createBodyLayer);
		event.registerLayerDefinition(MossfrontModel.LAYER_LOCATION, MossfrontModel::createBodyLayer);
		event.registerLayerDefinition(SheentroutModel.LAYER_LOCATION, SheentroutModel::createBodyLayer);
		event.registerLayerDefinition(BhleeModel.LAYER_LOCATION, BhleeModel::createBodyLayer);
		event.registerLayerDefinition(GasbassModel.LAYER_LOCATION, GasbassModel::createBodyLayer);
		event.registerLayerDefinition(DrillSpearModel.LAYER_LOCATION, DrillSpearModel::createBodyLayer);
		event.registerLayerDefinition(PrismarineShardModel.LAYER_LOCATION, PrismarineShardModel::createBodyLayer);
		event.registerLayerDefinition(SkirtModel.LAYER_LOCATION, SkirtModel::createBodyLayer);
		event.registerLayerDefinition(LivingWoodArmorModel.LAYER_LOCATION, LivingWoodArmorModel::createBodyLayer);
		event.registerLayerDefinition(EntRootsModel.LAYER_LOCATION, EntRootsModel::createBodyLayer);
		event.registerLayerDefinition(TireSwingModel.LAYER_LOCATION, TireSwingModel::createBodyLayer);

		for (ModBoat.Type boatType : ModBoat.Type.values()) {
			event.registerLayerDefinition(ModBoatRenderer.createBoatModelName(boatType), BoatModel::createBodyModel);
			event.registerLayerDefinition(ModBoatRenderer.createChestBoatModelName(boatType), ChestBoatModel::createBodyModel);
		}
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntities.MODBOAT.get(), m -> new ModBoatRenderer(m, false));
		event.registerEntityRenderer(ModEntities.MODCHESTBOAT.get(), m -> new ModBoatRenderer(m, true));
		event.registerEntityRenderer(ModEntities.BIBBIT.get(), BibbitRenderer::new);
		event.registerEntityRenderer(ModEntities.PEBBLE.get(), PebbleRenderer::new);
		event.registerEntityRenderer(ModEntities.PLATINUMFISH.get(), PlatinumfishRenderer::new);
		event.registerEntityRenderer(ModEntities.MOSSFRONT.get(), MossfrontRenderer::new);
		event.registerEntityRenderer(ModEntities.SHEENTROUT.get(), SheentroutRenderer::new);
		event.registerEntityRenderer(ModEntities.BHLEE.get(), BhleeRenderer::new);
		event.registerEntityRenderer(ModEntities.GASBASS.get(), GasbassRenderer::new);
		event.registerEntityRenderer(ModEntities.BRAMBLEFOX.get(), BramblefoxRenderer::new);
		event.registerEntityRenderer(ModEntities.MINTOBAT.get(), MintobatRenderer::new);
		event.registerEntityRenderer(ModEntities.FIREFLANTERN.get(), FireflanternRenderer::new);
		event.registerEntityRenderer(ModEntities.BURR_PURR.get(), Burr_purrRenderer::new);
		event.registerEntityRenderer(ModEntities.DRILLHOG.get(), DrillhogRenderer::new);
		event.registerEntityRenderer(ModEntities.CONJURED_DOLPHIN.get(), ConjuredDolphinRenderer::new);
		event.registerEntityRenderer(ModEntities.FRIENDLY_VEX.get(), VexRenderer::new);
		event.registerEntityRenderer(ModEntities.FRIENDLY_RAVAGER.get(), FriendlyRavagerRenderer::new);
		event.registerEntityRenderer(ModEntities.MOSQUITO_SWARM.get(), MosquitoSwarmRenderer::new);
		event.registerEntityRenderer(ModEntities.RAZORLEAF.get(), RazorleafRenderer::new);
		event.registerEntityRenderer(ModEntities.TIRE_SWING.get(), TireSwingRenderer::new);
		event.registerEntityRenderer(ModEntities.MODBOAT.get(), (p_174094_) -> new ModBoatRenderer(p_174094_, false));
		event.registerEntityRenderer(ModEntities.MODCHESTBOAT.get(), (p_174092_) -> new ModBoatRenderer(p_174092_, true));
		event.registerEntityRenderer(ModEntities.SUMMONED_STALACTITE.get(), SummonedStalactiteRenderer::new);
	}
}