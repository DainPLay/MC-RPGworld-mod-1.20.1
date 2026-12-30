package net.dainplay.rpgworldmod.entity.client.render;

import com.google.common.collect.ImmutableList;
import net.dainplay.rpgworldmod.RPGworldMod;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = RPGworldMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientLayerRegistry {
	@SubscribeEvent
	public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
		List<EntityType<? extends LivingEntity>> entityTypes = ImmutableList.copyOf(
				ForgeRegistries.ENTITY_TYPES.getValues().stream()
						.filter(DefaultAttributes::hasSupplier)
						.map(entityType -> (EntityType<? extends LivingEntity>) entityType)
						.collect(Collectors.toList()));
		entityTypes.forEach((entityType -> {
			addLayerIfApplicable(entityType, event);
		}));
		for (String skinType : event.getSkins()) {
			event.getSkin(skinType).addLayer(new LayerPetrification(event.getSkin(skinType)));
			event.getSkin(skinType).addLayer(new LayerStoneSkin(event.getSkin(skinType)));
			event.getSkin(skinType).addLayer(new LayerCracks(event.getSkin(skinType)));
			event.getSkin(skinType).addLayer(new LayerMoss(event.getSkin(skinType)));
			event.getSkin(skinType).addLayer(new LayerPillagerSpell(event.getSkin(skinType)));
		}
	}

	private static void addLayerIfApplicable(EntityType<? extends LivingEntity> entityType, EntityRenderersEvent.AddLayers event) {
		LivingEntityRenderer renderer = null;
		if (entityType != EntityType.ENDER_DRAGON) {
			try {
				renderer = event.getRenderer(entityType);
			} catch (Exception e) {
				RPGworldMod.LOGGER.warn("Could not apply petrification layer to " + entityType + ", has custom renderer that is not LivingEntityRenderer.");
			}
			if (renderer != null) {
				renderer.addLayer(new LayerPetrification(renderer));
			}
		}

		if (entityType != EntityType.ENDER_DRAGON) {
			try {
				renderer = event.getRenderer(entityType);
			} catch (Exception e) {
				RPGworldMod.LOGGER.warn("Could not apply cracks layer to " + entityType + ", has custom renderer that is not LivingEntityRenderer.");
			}
			if (renderer != null) {
				renderer.addLayer(new LayerCracks(renderer));
			}
		}

		if (entityType != EntityType.ENDER_DRAGON) {
			try {
				renderer = event.getRenderer(entityType);
			} catch (Exception e) {
				RPGworldMod.LOGGER.warn("Could not apply stone skin layer to " + entityType + ", has custom renderer that is not LivingEntityRenderer.");
			}
			if (renderer != null) {
				renderer.addLayer(new LayerStoneSkin(renderer));
			}
		}
		if (entityType != EntityType.ENDER_DRAGON) {
			try {
				renderer = event.getRenderer(entityType);
			} catch (Exception e) {
				RPGworldMod.LOGGER.warn("Could not apply moss layer to " + entityType + ", has custom renderer that is not LivingEntityRenderer.");
			}
			if (renderer != null) {
				renderer.addLayer(new LayerMoss(renderer));
			}
		}
		if (entityType == EntityType.PLAYER) {
			try {
				renderer = event.getRenderer(entityType);
			} catch (Exception e) {
				RPGworldMod.LOGGER.warn("Could not apply pillager spell layer to " + entityType + ", has custom renderer that is not LivingEntityRenderer.");
			}
			if (renderer != null) {
				renderer.addLayer(new LayerPillagerSpell(renderer));
			}
		}
	}
}
