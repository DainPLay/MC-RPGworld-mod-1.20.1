package net.dainplay.rpgworldmod.util;

import net.dainplay.rpgworldmod.damage.ModDamageTypes;
import net.dainplay.rpgworldmod.effect.ModEffects;
import net.dainplay.rpgworldmod.network.EntityDestroyProgressSyncPacket;
import net.dainplay.rpgworldmod.network.ModMessages;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = "rpgworldmod", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PetrificationBreakHandler {

	public static final BlockState STONE_STATE = Blocks.STONE.defaultBlockState();
	private static final SoundType STONE_SOUND = STONE_STATE.getSoundType();

	private static final double SYNC_RADIUS = 32.0D;


	private static final double BREAK_CELL_SIZE = 0.25D;

	private static final int MAX_GRID_PARTICLES = 100;

	private static final double PARTICLE_SPEED = 0.15D;
	private static final double CELL_SIZE_STEP = 1.1D;
	private static final int MAX_CELL_SIZE_ITERATIONS = 50;

	private static final Map<UUID, Map<UUID, Float>> MINING_PROGRESS = new ConcurrentHashMap<>();
	private static final Map<UUID, Integer> SOUND_TICK_COUNTER = new ConcurrentHashMap<>();


	@SubscribeEvent
	public static void onAttackEntity(AttackEntityEvent event) {
		Player player = event.getEntity();
		if (player.level().isClientSide) return;
		if (!(event.getTarget() instanceof LivingEntity target)) return;
		if (!isPetrified(target)) return;

		if (target.isSpectator()) return;
		if (target instanceof Player targetPlayer && targetPlayer.getAbilities().instabuild) return;

		event.setCanceled(true);


		if (player.getAbilities().instabuild) {
			if (player.level() instanceof ServerLevel serverLevel) {
				spawnScaledBreakEffects(serverLevel, target, STONE_STATE);
				target.invulnerableTime = 0;
				DamageSource baseSource = ModDamageTypes.getEntityDamageSource(player.level(), ModDamageTypes.PETRIFICATION_BREAK, player);
				DamageSource deathSource = new ArmorPiercingDamageSource(baseSource);
				target.hurt(deathSource, Float.MAX_VALUE);
				if (target.isAlive() && !(target instanceof Player lplayer && lplayer.getAbilities().instabuild)) {
					target.kill();
				}
			}
			return;
		}

		MINING_PROGRESS
				.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>())
				.putIfAbsent(target.getUUID(), 0.0F);
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;

		Player player = event.player;
		if (player.level().isClientSide) return;
		if (!(player.level() instanceof ServerLevel serverLevel)) return;

		boolean attackHeld = AttackKeyStateHandler.isAttackKeyPressed(player.getUUID());
		Entity lookedAt = attackHeld ? getEntityPlayerIsLookingAt(player) : null;

		if (lookedAt instanceof LivingEntity livingTarget && isPetrified(livingTarget)) {
			boolean invulnerable = livingTarget.isSpectator()
					|| (livingTarget instanceof Player tp && tp.getAbilities().instabuild);
			if (!invulnerable && livingTarget.isAlive()) {
				if (player.getAbilities().instabuild) {
					player.swing(InteractionHand.MAIN_HAND, true);
					spawnScaledBreakEffects(serverLevel, livingTarget, STONE_STATE);
					livingTarget.invulnerableTime = 0;
					DamageSource baseSource = ModDamageTypes.getEntityDamageSource(player.level(), ModDamageTypes.PETRIFICATION_BREAK, player);
					DamageSource deathSource = new ArmorPiercingDamageSource(baseSource);
					livingTarget.hurt(deathSource, Float.MAX_VALUE);
					if (livingTarget.isAlive() && !(livingTarget instanceof Player lplayer && lplayer.getAbilities().instabuild)) {
						livingTarget.kill();
					}
				} else {
					MINING_PROGRESS
							.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>())
							.putIfAbsent(livingTarget.getUUID(), 0.0F);
				}
			}
		}

		Map<UUID, Float> targets = MINING_PROGRESS.get(player.getUUID());
		if (targets == null || targets.isEmpty()) {
			SOUND_TICK_COUNTER.remove(player.getUUID());
			return;
		}

		List<UUID> toRemove = new ArrayList<>();

		for (Iterator<Map.Entry<UUID, Float>> it = targets.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Float> entry = it.next();
			UUID targetId = entry.getKey();

			LivingEntity target = findLivingEntity(serverLevel, targetId);
			if (target == null || !target.isAlive() || !isPetrified(target)) {
				toRemove.add(targetId);
				if (target != null) {
					sendProgress(serverLevel, target, 0.0F);
				}
				continue;
			}

			boolean miningThisTarget = attackHeld && lookedAt == target;

			if (!miningThisTarget) {
				if (entry.getValue() > 0.0F) {
					entry.setValue(0.0F);
					sendProgress(serverLevel, target, 0.0F);
				}
				continue;
			}

			player.swing(InteractionHand.MAIN_HAND, true);

			int counter = SOUND_TICK_COUNTER.getOrDefault(player.getUUID(), 0);
			if (counter % 4 == 0) {
				serverLevel.playSound(
						null,
						target.getX(), target.getY(), target.getZ(),
						STONE_SOUND.getHitSound(),
						SoundSource.BLOCKS,
						(STONE_SOUND.getVolume() + 1.0F) / 8.0F,
						STONE_SOUND.getPitch() * 0.5F
				);
			}
			SOUND_TICK_COUNTER.put(player.getUUID(), counter + 1);


			float progressPerTick = STONE_STATE.getDestroyProgress(player, player.level(), target.blockPosition());
			float progress = entry.getValue() + progressPerTick;

			if (progress >= 1.0F) {
				spawnScaledBreakEffects(serverLevel, target, STONE_STATE);


				player.getMainHandItem().mineBlock(
						player.level(),
						STONE_STATE,
						target.blockPosition(),
						player
				);

				DamageSource baseSource = ModDamageTypes.getEntityDamageSource(player.level(), ModDamageTypes.PETRIFICATION_BREAK, player);
				DamageSource deathSource = new ArmorPiercingDamageSource(baseSource);
				target.hurt(deathSource, Float.MAX_VALUE);

				entry.setValue(0.0F);
				sendProgress(serverLevel, target, 0.0F);
			} else {
				entry.setValue(progress);
				sendProgress(serverLevel, target, progress);
			}
		}

		for (UUID id : toRemove) {
			targets.remove(id);
		}

		if (targets.isEmpty()) {
			MINING_PROGRESS.remove(player.getUUID());
			SOUND_TICK_COUNTER.remove(player.getUUID());
		}
	}

	@SubscribeEvent
	public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		UUID id = event.getEntity().getUUID();
		MINING_PROGRESS.remove(id);
		SOUND_TICK_COUNTER.remove(id);
		AttackKeyStateHandler.clear(id);
	}

	@SubscribeEvent
	public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		AttackKeyStateHandler.setAttackKeyPressed(event.getEntity().getUUID(), false);
	}


	public static boolean isPetrified(LivingEntity entity) {
		MobEffectInstance effect = entity.getEffect(ModEffects.PETRIFICATION.get());
		return effect != null && effect.getAmplifier() >= 8;
	}

	public static Entity getEntityPlayerIsLookingAt(Player player) {
		double reach = Math.max(player.getEntityReach(), player.getBlockReach());
		Vec3 start = player.getEyePosition(1.0F);
		Vec3 look = player.getViewVector(1.0F);
		Vec3 end = start.add(look.x * reach, look.y * reach, look.z * reach);

		AABB searchBox = new AABB(start, end).inflate(1.0D);

		Predicate<Entity> predicate = entity -> !entity.isSpectator() && entity.isPickable();

		EntityHitResult result = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
				player, start, end, searchBox, predicate, reach * reach
		);

		return result != null ? result.getEntity() : null;
	}

	private static LivingEntity findLivingEntity(ServerLevel serverLevel, UUID uuid) {
		Entity entity = serverLevel.getEntity(uuid);
		return entity instanceof LivingEntity living ? living : null;
	}

	private static void sendProgress(ServerLevel serverLevel, LivingEntity target, float progress) {
		ModMessages.sendToNearbyPlayers(
				new EntityDestroyProgressSyncPacket(target.getId(), progress),
				serverLevel,
				target.blockPosition(),
				SYNC_RADIUS
		);
	}

	public static void spawnScaledBreakEffects(ServerLevel level, LivingEntity target, BlockState state) {
		AABB box = target.getBoundingBox();
		double w = box.getXsize();
		double h = box.getYsize();
		double d = box.getZsize();
		double volume = w * h * d;


		SoundType sound = state.getSoundType();
		level.playSound(
				null,
				target.getX(), box.minY + h * 0.5D, target.getZ(),
				sound.getBreakSound(),
				SoundSource.BLOCKS,
				(sound.getVolume() + 1.0F) / 2.0F,
				sound.getPitch() * 0.8F
		);


		double cellSize = Math.max(BREAK_CELL_SIZE, Math.cbrt(volume / MAX_GRID_PARTICLES));

		int nx = Math.max(2, Mth.ceil(w / cellSize));
		int ny = Math.max(2, Mth.ceil(h / cellSize));
		int nz = Math.max(2, Mth.ceil(d / cellSize));
		int total = nx * ny * nz;

		int iter = 0;
		while (total > MAX_GRID_PARTICLES && iter++ < MAX_CELL_SIZE_ITERATIONS) {
			cellSize *= CELL_SIZE_STEP;
			nx = Math.max(2, Mth.ceil(w / cellSize));
			ny = Math.max(2, Mth.ceil(h / cellSize));
			nz = Math.max(2, Mth.ceil(d / cellSize));
			total = nx * ny * nz;
		}

		BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, state);

		for (int ix = 0; ix < nx; ix++) {
			for (int iy = 0; iy < ny; iy++) {
				for (int iz = 0; iz < nz; iz++) {
					double fx = (ix + 0.5D) / nx;
					double fy = (iy + 0.5D) / ny;
					double fz = (iz + 0.5D) / nz;

					double px = box.minX + fx * w;
					double py = box.minY + fy * h;
					double pz = box.minZ + fz * d;


					level.sendParticles(option, px, py, pz, 1, 0.0D, 0.0D, 0.0D, PARTICLE_SPEED);
				}
			}
		}
	}


	public static void destroyByPiston(LivingEntity entity) {
		if (entity.level().isClientSide()) return;
		if (!(entity.level() instanceof ServerLevel serverLevel)) return;


		spawnScaledBreakEffects(serverLevel, entity, STONE_STATE);

		entity.invulnerableTime = 0;
		DamageSource baseSource = ModDamageTypes.getDamageSource(entity.level(), ModDamageTypes.SELF_PETRIFICATION_BREAK);
		DamageSource deathSource = new ArmorPiercingDamageSource(baseSource);
		entity.hurt(deathSource, Float.MAX_VALUE);
		if (entity.isAlive() && !(entity instanceof Player player && player.getAbilities().instabuild)) {
			entity.kill();
		}
	}
}