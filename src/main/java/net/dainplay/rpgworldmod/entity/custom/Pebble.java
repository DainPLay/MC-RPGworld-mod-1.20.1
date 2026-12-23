package net.dainplay.rpgworldmod.entity.custom;

import net.dainplay.rpgworldmod.RPGworldMod;
import net.dainplay.rpgworldmod.data.ModAdvancements;
import net.dainplay.rpgworldmod.entity.ModEntities;
import net.dainplay.rpgworldmod.particle.ModParticles;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class Pebble extends Monster implements NeutralMob {
	public static final int ANIMATION_DURATION = 20;
	public static final int SPLIT_GLOW_DURATION = 10;

	private static final EntityDataAccessor<Boolean> DATA_DEALT_DAMAGE = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_MODEL = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_SIZE = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_MERGING = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_MERGE_TICKS = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_SPAWNING = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_SPAWN_TICKS = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_MERGE_TARGET_ID = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_MERGE_SLOT = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_SPLIT_GLOW_TICKS = SynchedEntityData.defineId(Pebble.class, EntityDataSerializers.INT);

	private static final String TAG_ANGER_TIME = "AngerTime";
	private static final String TAG_ANGER_END = "AngerEnd";
	private static final int FLEE_DURATION = 200;

	private static final double DAMAGE_NOTIFY_RADIUS = 32.0D;
	private static final double ALERT_RADIUS = 128.0D;
	private static final double SMALL_AFTER_BIG_DEATH_RADIUS = 16.0D;
	private static final double BIG_NEARBY_RADIUS = 16.0D;
	private static final double THREAT_RADIUS = 16.0D;

	private UUID persistentAngerTarget;
	private int remainingPersistentAngerTime;
	private int fleeTicks = 0;
	@Nullable
	private LivingEntity fleeFrom;

	private boolean alertingTargets = false;

	private int splitKnockbackTicks = 0;
	private double splitKnockbackDirX = 0.0;
	private double splitKnockbackDirZ = 0.0;

	public Pebble(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 1;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 1.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.30D)
				.add(Attributes.ATTACK_DAMAGE, 1.0D)
				.add(Attributes.FOLLOW_RANGE, 16.0D);
	}

	private static EntityDimensions dimensionsFor(int size, int model) {
		return switch (size) {
			case 2 -> switch (model) {
				case 0 -> EntityDimensions.fixed(0.625F, 1F);
				case 1 -> EntityDimensions.fixed(0.6875F, 0.625F);
				default -> EntityDimensions.fixed(0.5625F, 0.75F);
			};
			case 3 -> EntityDimensions.fixed(0.8125F, 1.5625F);
			case 4 -> EntityDimensions.fixed(1F, 1.5625F);
			default -> switch (model) {
				case 1 -> EntityDimensions.fixed(0.375F, 0.5625F);
				default -> EntityDimensions.fixed(0.5F, 0.5F);
			};
		};
	}

	private static void notifyFleeNearby(Pebble deadPebble, @Nullable LivingEntity killer) {
		if (deadPebble.getSize() != 1 || deadPebble.level().isClientSide) return;
		AABB area = deadPebble.getBoundingBox().inflate(SMALL_AFTER_BIG_DEATH_RADIUS);
		for (Pebble p : deadPebble.level().getEntitiesOfClass(Pebble.class, area)) {
			if (p == deadPebble || p.getSize() != 1 || p.isRemoved() || p.isInAnimation()) continue;
			p.respondToThreat(killer);
		}
	}


	private static void notifySmallPebblesAfterBigDeath(Pebble deadPebble, @Nullable LivingEntity killer) {
		if (deadPebble.level().isClientSide) return;

		AABB area = deadPebble.getBoundingBox().inflate(SMALL_AFTER_BIG_DEATH_RADIUS);
		for (Pebble p : deadPebble.level().getEntitiesOfClass(Pebble.class, area)) {
			if (p == deadPebble || p.isRemoved() || p.isInAnimation()) continue;
			if (p.getSize() > 2) continue;

			boolean hasBig = p.hasBigPebbleNearby(deadPebble);
			boolean killerNear = killer != null
					&& killer.isAlive()
					&& p.distanceToSqr(killer) <= SMALL_AFTER_BIG_DEATH_RADIUS * SMALL_AFTER_BIG_DEATH_RADIUS;

			if (killerNear && !hasBig) {

				p.stopBeingHostileToPlayerAndFlee();
			} else if (killer != null) {

				p.respondToThreat(killer);
			}

		}
	}

	public static boolean checkPebbleSpawnRules(EntityType<Pebble> type, ServerLevelAccessor level,
												MobSpawnType reason, BlockPos pos, RandomSource random) {
		return (level.dayTime() % 24000) >= 0
				&& (level.dayTime() % 24000) < 12300
				&& !level.getLevelData().isRaining()
				&& !level.getLevelData().isThundering()
				&& level.getBlockState(pos.below()).isSolid();
	}

	@Override
	protected boolean shouldDespawnInPeaceful() {
		return false;
	}

	@Override
	public int getExperienceReward() {
		return switch (getSize()) {
			case 1 -> 1;
			case 2 -> 2;
			case 3 -> 5;
			case 4 -> 10;
			default -> 1;
		};
	}

	public int getSize() {
		return this.entityData.get(DATA_SIZE);
	}

	public void setSize(int size) {
		this.entityData.set(DATA_SIZE, Mth.clamp(size, 1, 4));
		this.applySizeStats();
		this.refreshDimensions();
	}

	private void applySizeStats() {
		float maxHealth, attackDamage, speed;
		switch (getSize()) {
			case 1 -> {
				maxHealth = 1.0F;
				attackDamage = 1.0F;
				speed = 0.30F;
			}
			case 2 -> {
				maxHealth = 5.0F;
				attackDamage = 2.0F;
				speed = 0.25F;
			}
			case 3 -> {
				maxHealth = 12.0F;
				attackDamage = 4.0F;
				speed = 0.25F;
			}
			case 4 -> {
				maxHealth = 24.0F;
				attackDamage = 8.0F;
				speed = 0.28F;
			}
			default -> {
				maxHealth = 1.0F;
				attackDamage = 1.0F;
				speed = 0.30F;
			}
		}
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
		this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(attackDamage);
		this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
		if (this.getHealth() > maxHealth) this.setHealth(maxHealth);
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return dimensionsFor(getSize(), getModel());
	}

	@Override
	public float getEyeHeight(Pose pose) {
		return switch (getSize()) {
			case 2 -> switch (getModel()) {
				case 0 -> 0.6875F;
				case 1 -> 0.4375F;
				default -> 0.5F;
			};
			case 3, 4 -> 0.9375F;
			default -> switch (getModel()) {
				case 2 -> 0.25F;
				default -> 0.3125F;
			};
		};
	}

	@Override
	protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
		return getEyeHeight(pose);
	}

	@Override
	public float maxUpStep() {
		return this.getSize() == 1 ? 0.25F : super.maxUpStep();
	}

	@Override
	protected float getJumpPower() {
		return this.getSize() == 1 ? 0.25F : super.getJumpPower();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(DATA_MODEL, 0);
		this.entityData.define(DATA_SIZE, 1);
		this.entityData.define(DATA_DEALT_DAMAGE, false);
		this.entityData.define(DATA_MERGING, false);
		this.entityData.define(DATA_MERGE_TICKS, 0);
		this.entityData.define(DATA_SPAWNING, false);
		this.entityData.define(DATA_SPAWN_TICKS, 0);
		this.entityData.define(DATA_MERGE_TARGET_ID, -1);
		this.entityData.define(DATA_MERGE_SLOT, 0);
		this.entityData.define(DATA_SPLIT_GLOW_TICKS, 0);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (DATA_SIZE.equals(key) || DATA_MODEL.equals(key)) this.refreshDimensions();
	}

	public int getModel() {
		return this.entityData.get(DATA_MODEL);
	}

	public void setModel(int model) {
		this.entityData.set(DATA_MODEL, Mth.clamp(model, 0, 2));
		this.refreshDimensions();
	}

	public boolean isMerging() {
		return this.entityData.get(DATA_MERGING);
	}

	public boolean isSpawning() {
		return this.entityData.get(DATA_SPAWNING);
	}

	public boolean isSplitGlowing() {
		return this.entityData.get(DATA_SPLIT_GLOW_TICKS) > 0;
	}

	public float getSplitGlowAlpha() {
		return Mth.clamp(this.entityData.get(DATA_SPLIT_GLOW_TICKS) / (float) SPLIT_GLOW_DURATION, 0.0F, 1.0F);
	}

	public void startSplitGlow() {
		this.entityData.set(DATA_SPLIT_GLOW_TICKS, SPLIT_GLOW_DURATION);
	}

	public boolean isInAnimation() {
		return isMerging() || isSpawning();
	}

	public int getMergeTargetId() {
		return this.entityData.get(DATA_MERGE_TARGET_ID);
	}

	public int getMergeSlot() {
		return this.entityData.get(DATA_MERGE_SLOT);
	}

	public float getMergeProgress() {
		if (!isMerging()) return 1.0F;
		return 1.0F - this.entityData.get(DATA_MERGE_TICKS) / (float) ANIMATION_DURATION;
	}

	public float getSpawnProgress() {
		if (!isSpawning()) return 1.0F;
		return 1.0F - this.entityData.get(DATA_SPAWN_TICKS) / (float) ANIMATION_DURATION;
	}

	private void startMerging(int targetId, int slot) {
		this.entityData.set(DATA_MERGE_TARGET_ID, targetId);
		this.entityData.set(DATA_MERGE_SLOT, slot);
		this.entityData.set(DATA_MERGING, true);
		this.entityData.set(DATA_MERGE_TICKS, ANIMATION_DURATION);
		this.setNoAi(true);
		this.setInvulnerable(true);
		this.getNavigation().stop();
		this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
		this.setYBodyRot(this.getYRot());
		this.yBodyRotO = this.yBodyRot;
	}

	private void startSpawning() {
		this.entityData.set(DATA_SPAWNING, true);
		this.entityData.set(DATA_SPAWN_TICKS, ANIMATION_DURATION);
		this.setNoAi(true);
		this.setInvulnerable(true);
		this.setNoGravity(true);
		this.setDeltaMovement(0, 0, 0);
		this.setYBodyRot(this.getYRot());
		this.yBodyRotO = this.yBodyRot;
	}

	@Override
	public boolean isPushable() {
		return !isInAnimation() && super.isPushable();
	}

	@Override
	public void push(double x, double y, double z) {
		if (!isInAnimation()) super.push(x, y, z);
	}

	@Override
	public boolean isPickable() {
		return !isInAnimation() && super.isPickable();
	}

	@Override
	public boolean canBeCollidedWith() {
		return !isInAnimation() && super.canBeCollidedWith();
	}

	private boolean isLookLocked() {
		return this.getSize() == 4;
	}

	@Override
	public void setYHeadRot(float yaw) {
		super.setYHeadRot(this.isLookLocked() ? 0.0F : yaw);
	}

	@Override
	public void setYBodyRot(float yaw) {
		super.setYBodyRot(this.isLookLocked() ? 0.0F : yaw);
	}

	@Override
	public void setXRot(float pitch) {
		super.setXRot(this.isLookLocked() ? 0.0F : pitch);
	}

	private boolean canTargetEntity(@Nullable LivingEntity target) {
		if (target == null || target == this || !target.isAlive() || target.isRemoved()) return false;
		if (target instanceof Player player) {
			if (player.isCreative() || player.isSpectator()) return false;
			return this.level().getDifficulty() != Difficulty.PEACEFUL;
		}
		return true;
	}


	private boolean shouldSmallFlee(@Nullable LivingEntity attacker) {
		if (this.getSize() > 2) return false;

		boolean killerNear = attacker != null
				&& attacker.isAlive()
				&& this.distanceToSqr(attacker) <= THREAT_RADIUS * THREAT_RADIUS;

		if (!killerNear) return false;
		return !this.hasBigPebbleNearby();
	}

	private boolean hasBigPebbleNearby() {
		return hasBigPebbleNearby(null);
	}

	private boolean hasBigPebbleNearby(@Nullable Pebble exclude) {
		AABB area = this.getBoundingBox().inflate(BIG_NEARBY_RADIUS);
		return !this.level().getEntitiesOfClass(Pebble.class, area,
				other -> other != this
						&& other != exclude
						&& other.isAlive()
						&& !other.isInAnimation()
						&& other.getSize() >= 3).isEmpty();
	}

	private void respondToThreat(@Nullable LivingEntity attacker) {
		if (this.canTargetEntity(attacker)) {
			this.setTarget(attacker);
		} else if (this.shouldSmallFlee(attacker)) {
			this.startFleeingFrom(attacker);
		}
	}

	@Override
	public void setTarget(@Nullable LivingEntity target) {
		if (target instanceof Player && this.level().getDifficulty() == Difficulty.PEACEFUL) {
			target = null;
		}


		if (target != null && this.getSize() <= 2 && this.shouldSmallFlee(target)) {
			if (this.getTarget() != null) {
				super.setTarget(null);
			}
			this.startFleeingFrom(target);
			return;
		}

		LivingEntity oldTarget = this.getTarget();
		super.setTarget(target);

		if (target != null) {
			this.fleeTicks = 0;
			this.fleeFrom = null;
		}

		if (!this.level().isClientSide
				&& !this.alertingTargets
				&& !this.isInAnimation()
				&& target != null
				&& oldTarget != target
				&& this.getSize() >= 3
				&& target instanceof Player) {
			this.alertPebblesOfTarget(target, ALERT_RADIUS, true);
		}
	}

	private void alertPebblesOfTarget(LivingEntity target, double radius, boolean allSizes) {
		if (this.level().isClientSide || this.alertingTargets) return;
		if (!this.canTargetEntity(target)) return;

		this.alertingTargets = true;
		try {
			AABB area = this.getBoundingBox().inflate(radius);
			for (Pebble p : this.level().getEntitiesOfClass(Pebble.class, area)) {
				if (p == this || p.isRemoved() || p.isInAnimation()) continue;
				if (!allSizes && p.getSize() > 2) continue;
				if (p.canTargetEntity(target)) p.setTarget(target);
			}
		} finally {
			this.alertingTargets = false;
		}
	}

	private void notifyPebblesOfDamage(@Nullable LivingEntity attacker) {
		if (attacker == null || attacker == this || this.level().isClientSide) return;

		AABB area = this.getBoundingBox().inflate(DAMAGE_NOTIFY_RADIUS);
		for (Pebble p : this.level().getEntitiesOfClass(Pebble.class, area)) {
			if (p == this || p.isRemoved() || p.isInAnimation()) continue;
			if (p.canTargetEntity(attacker)) {


				p.setTarget(attacker);
			} else if (p.getSize() <= 2 && p.shouldSmallFlee(attacker)) {
				p.startFleeingFrom(attacker);
			}
		}
	}

	private void stopBeingHostileToPlayerAndFlee() {
		Player fleePlayer = this.getTarget() instanceof Player p ? p : null;

		if (this.getTarget() instanceof Player) {
			super.setTarget(null);
		}

		this.persistentAngerTarget = null;
		this.remainingPersistentAngerTime = 0;

		if (this.getSize() <= 2) {
			if (fleePlayer != null) this.startFleeingFrom(fleePlayer);
			else this.startFleeing();
		}
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.level().isClientSide
				&& this.level().getDifficulty() == Difficulty.PEACEFUL
				&& this.getTarget() instanceof Player) {
			super.setTarget(null);
			this.persistentAngerTarget = null;
			this.remainingPersistentAngerTime = 0;
		}

		if (this.isInAnimation()) {
			this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
			this.getNavigation().stop();

			if (!this.isLookLocked()) {
				this.yBodyRot = this.getYRot();
				this.yBodyRotO = this.getYRot();
			}
		}

		if (this.isMerging()) {
			int t = this.entityData.get(DATA_MERGE_TICKS) - 1;
			if (!this.level().isClientSide && t <= 0) {
				this.discard();
				return;
			}
			this.entityData.set(DATA_MERGE_TICKS, Math.max(0, t));
		}

		if (this.isSpawning()) {
			int t = this.entityData.get(DATA_SPAWN_TICKS) - 1;
			this.entityData.set(DATA_SPAWN_TICKS, Math.max(0, t));
			if (t <= 0) {
				this.entityData.set(DATA_SPAWNING, false);
				this.setNoAi(false);
				this.setInvulnerable(false);
				this.setNoGravity(false);
			}
		}

		if (!this.level().isClientSide) {
			int glowTicks = this.entityData.get(DATA_SPLIT_GLOW_TICKS);
			if (glowTicks > 0) {
				this.entityData.set(DATA_SPLIT_GLOW_TICKS, glowTicks - 1);
			}
		}

		if (this.isLookLocked()) {
			this.yHeadRot = 0.0F;
			this.yHeadRotO = 0.0F;
			this.yBodyRot = 0.0F;
			this.yBodyRotO = 0.0F;
			this.xRot = 0.0F;
			this.xRotO = 0.0F;
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide && this.splitKnockbackTicks > 0) {
			Vec3 dm = this.getDeltaMovement();
			this.setDeltaMovement(
					dm.x + this.splitKnockbackDirX * 0.04,
					dm.y,
					dm.z + this.splitKnockbackDirZ * 0.04);
			this.splitKnockbackTicks--;
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("PebbleModel", this.getModel());
		tag.putInt("PebbleSize", this.getSize());
		tag.putInt(TAG_ANGER_TIME, this.remainingPersistentAngerTime);
		if (this.persistentAngerTarget != null) tag.putUUID(TAG_ANGER_END, this.persistentAngerTarget);
		tag.putInt("FleeTicks", this.fleeTicks);
		tag.putBoolean("Dealt damage", this.entityData.get(DATA_DEALT_DAMAGE));

		tag.putBoolean("PebbleMerging", this.isMerging());
		tag.putBoolean("PebbleSpawning", this.isSpawning());
		tag.putInt("SplitGlowTicks", this.entityData.get(DATA_SPLIT_GLOW_TICKS));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("PebbleModel")) this.setModel(tag.getInt("PebbleModel"));
		this.setSize(tag.contains("PebbleSize") ? tag.getInt("PebbleSize") : 1);
		this.remainingPersistentAngerTime = tag.getInt(TAG_ANGER_TIME);
		if (tag.hasUUID(TAG_ANGER_END)) this.persistentAngerTarget = tag.getUUID(TAG_ANGER_END);
		this.fleeTicks = tag.getInt("FleeTicks");
		this.entityData.set(DATA_DEALT_DAMAGE, tag.getBoolean("Dealt damage"));

		if (tag.contains("SplitGlowTicks")) {
			this.entityData.set(DATA_SPLIT_GLOW_TICKS, tag.getInt("SplitGlowTicks"));
		}

		if (tag.getBoolean("PebbleMerging")) {
			this.entityData.set(DATA_MERGING, true);
			this.entityData.set(DATA_MERGE_TICKS, 1);
			this.setNoAi(true);
			this.setInvulnerable(true);
			this.getNavigation().stop();
			this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
		} else if (tag.getBoolean("PebbleSpawning")) {
			this.entityData.set(DATA_SPAWNING, true);
			this.entityData.set(DATA_SPAWN_TICKS, 1);
			this.setNoAi(true);
			this.setInvulnerable(true);
			this.setNoGravity(true);
			this.getNavigation().stop();
			this.setDeltaMovement(0, 0, 0);
		}
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
										MobSpawnType reason, @Nullable SpawnGroupData spawnData,
										@Nullable CompoundTag dataTag) {
		SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
		if (dataTag != null && dataTag.contains("PebbleSize")) {
			this.setHealth(this.getMaxHealth());
			return data;
		}
		RandomSource random = level.getRandom();
		this.setModel(random.nextInt(3));
		this.setSize(1);
		this.setHealth(this.getMaxHealth());
		return data;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return this.getSize() == 1 && !isInAnimation() && super.removeWhenFarAway(distanceToClosestPlayer);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new FleeGoal());
		this.goalSelector.addGoal(2, new MergeGoal());
		this.goalSelector.addGoal(3, new AttackGoal());
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				return Pebble.this.getSize() >= 3
						&& Pebble.this.level().getDifficulty() != Difficulty.PEACEFUL
						&& super.canUse();
			}
		});
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
			@Override
			public boolean canUse() {
				return Pebble.this.getSize() == 4
						&& Pebble.this.level().getDifficulty() != Difficulty.PEACEFUL
						&& super.canUse();
			}
		});
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (this.isInvulnerableTo(source)) return false;
		if (this.level().isClientSide) return false;
		if (this.isInAnimation()) return false;

		LivingEntity attacker = source.getEntity() instanceof LivingEntity le && le != this ? le : null;

		if (attacker != null) {
			notifyPebblesOfDamage(attacker);
			respondToThreat(attacker);
		}

		if (this.getSize() == 2) {
			float newHealth = this.getHealth() - amount;
			if (newHealth > 0.0F && newHealth < this.getMaxHealth()) {
				this.splitIntoSize1();
				return true;
			}
		}
		return super.hurt(source, amount);
	}

	private void splitIntoSize1() {
		if (!level().isClientSide) {
			this.playSound(RPGSounds.PEBBLE_SPLIT.get(), 1.0F, 1.0F);
		}

		int[] childModels;
		switch (this.getModel()) {
			case 0 -> childModels = new int[]{0, 1};
			case 1 -> childModels = new int[]{0, 2};
			case 2 -> childModels = new int[]{1, 2};
			default -> childModels = new int[]{0, 1};
		}
		for (int m : childModels) {
			Pebble child = ModEntities.PEBBLE.get().create(this.level());
			if (child == null) continue;
			double ox = (this.random.nextDouble() - 0.5) * 0.6;
			double oz = (this.random.nextDouble() - 0.5) * 0.6;
			child.moveTo(this.getX() + ox, this.getY(), this.getZ() + oz, this.getYRot(), 0);
			child.setSize(1);
			child.setModel(m);
			child.setHealth(child.getMaxHealth());
			child.startFleeing();
			child.startSplitGlow();

			double angle = this.random.nextDouble() * Math.PI * 2.0;
			double dirX = Math.cos(angle);
			double dirZ = Math.sin(angle);
			child.splitKnockbackDirX = dirX;
			child.splitKnockbackDirZ = dirZ;
			child.splitKnockbackTicks = 4;
			child.setDeltaMovement(dirX * 0.15, 0.1, dirZ * 0.15);

			this.level().addFreshEntity(child);
		}
		this.discard();
	}

	public void mergeWith(Pebble other) {
		if (this.level().isClientSide || other.level().isClientSide) return;
		if (this.isRemoved() || other.isRemoved()) return;
		if (this.isInAnimation() || other.isInAnimation()) return;
		if (this.getSize() != other.getSize()) return;
		int size = this.getSize();
		if (size >= 4) return;

		int newSize = size + 1;
		int newModel = getMergedModel(this.getModel(), other.getModel(), newSize);

		double mx = (this.getX() + other.getX()) / 2.0;
		double my = (this.getY() + other.getY()) / 2.0;
		double mz = (this.getZ() + other.getZ()) / 2.0;

		Vec3 safe = findSafeMergePosition(mx, my, mz, newSize, newModel);
		if (safe == null) return;

		LivingEntity mergedTarget = chooseMergedTarget(this.getTarget(), other.getTarget());

		Pebble merged = ModEntities.PEBBLE.get().create(this.level());
		if (merged == null) return;
		merged.moveTo(safe.x, safe.y, safe.z, this.getYRot(), 0);
		merged.setSize(newSize);
		merged.setModel(newModel);
		merged.setHealth(merged.getMaxHealth());
		if (merged.canTargetEntity(mergedTarget)) {
			merged.setTarget(mergedTarget);
		}
		merged.startSpawning();
		this.level().addFreshEntity(merged);

		this.startMerging(merged.getId(), 0);
		other.startMerging(merged.getId(), 1);

		float pitch = 1.0F + (this.getRandom().nextFloat() - 0.5F) * 0.4F;
		this.playSound(RPGSounds.PEBBLE_FUSION.get(), 1.0F, pitch);
	}

	@Nullable
	private LivingEntity chooseMergedTarget(@Nullable LivingEntity first, @Nullable LivingEntity second) {
		if (first == null) return second;
		if (second == null) return first;
		if (first == second) return first;
		return this.getRandom().nextBoolean() ? first : second;
	}

	private int getMergedModel(int model1, int model2, int newSize) {
		if (newSize >= 4) return 0;
		if (newSize == 3) return 0;
		int a = Math.min(model1, model2), b = Math.max(model1, model2);
		RandomSource r = this.getRandom();
		if (a == 0 && b == 0) return r.nextBoolean() ? 0 : 1;
		if (a == 0 && b == 1) return 0;
		if (a == 0 && b == 2) return 1;
		if (a == 1 && b == 1) return r.nextBoolean() ? 0 : 2;
		if (a == 1 && b == 2) return 2;
		if (a == 2 && b == 2) return r.nextBoolean() ? 1 : 2;
		return 0;
	}

	private @Nullable Vec3 findSafeMergePosition(double mx, double my, double mz, int newSize, int newModel) {
		EntityDimensions dims = dimensionsFor(newSize, newModel);
		Level lvl = this.level();

		if (isPositionSafe(lvl, mx, my, mz, dims)) return new Vec3(mx, my, mz);

		BlockPos center = BlockPos.containing(mx, my, mz);
		for (int r = 1; r <= 3; r++) {
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					for (int dy = -1; dy <= 1; dy++) {
						BlockPos pos = center.offset(dx, dy, dz);
						double px = pos.getX() + 0.5, py = pos.getY(), pz = pos.getZ() + 0.5;
						if (isPositionSafe(lvl, px, py, pz, dims)) return new Vec3(px, py, pz);
					}
				}
			}
		}
		return null;
	}

	private boolean isPositionSafe(Level lvl, double x, double y, double z, EntityDimensions dims) {
		double h = dims.width / 2.0;
		AABB box = new AABB(x - h, y, z - h, x + h, y + dims.height, z + h);
		return lvl.noCollision(box);
	}

	public void startFleeing() {
		this.startFleeingFrom(null);
	}

	public void startFleeingFrom(@Nullable LivingEntity attacker) {
		if (this.getSize() > 2 || isInAnimation()) return;
		if (attacker != null && this.getTarget() == attacker) return;
		this.fleeTicks = FLEE_DURATION;
		this.fleeFrom = attacker;
	}

	public int getFleeTicks() {
		return this.fleeTicks;
	}

	@Override
	public int getRemainingPersistentAngerTime() {
		return this.remainingPersistentAngerTime;
	}

	@Override
	public void setRemainingPersistentAngerTime(int time) {
		this.remainingPersistentAngerTime = time;
	}

	@Nullable
	@Override
	public UUID getPersistentAngerTarget() {
		return this.persistentAngerTarget;
	}

	@Override
	public void setPersistentAngerTarget(@Nullable UUID target) {
		this.persistentAngerTarget = target;
	}

	@Override
	public void startPersistentAngerTimer() {
		this.remainingPersistentAngerTime = 400 + this.getRandom().nextInt(400);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return RPGSounds.PEBBLE_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return RPGSounds.PEBBLE_POOF.get();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.EMPTY;
	}

	protected SoundEvent getStepSound() {
		return SoundEvents.STONE_STEP;
	}

	@Override
	protected void playStepSound(BlockPos pPos, BlockState pBlock) {
		this.playSound(this.getStepSound(), 0.15F, 1.0F);
	}

	public boolean hasGoldenKill(ServerPlayer player) {
		PlayerAdvancements adv = player.getAdvancements();
		Advancement silver = player.server.getAdvancements().getAdvancement(RPGworldMod.prefix("kill_all_rie_weald_mobs"));
		if (!adv.getOrStartProgress(silver).isDone()) return true;
		Advancement gold = player.server.getAdvancements().getAdvancement(RPGworldMod.prefix("golden_kill_all_rie_weald_mobs"));
		AdvancementProgress prog = adv.getOrStartProgress(gold);
		if (prog.isDone()) return true;
		for (String c : prog.getCompletedCriteria()) if (c.equals("golden_kill_pebble")) return true;
		return false;
	}

	@Override
	public boolean doHurtTarget(Entity pEntity) {
		if (pEntity instanceof Player && this.level().getDifficulty() == Difficulty.PEACEFUL) return false;

		if (pEntity instanceof ServerPlayer player
				&& this.getAttributeValue(Attributes.ATTACK_DAMAGE) > 0.0D
				&& !player.isDamageSourceBlocked(this.damageSources().thorns(this))
				&& !this.entityData.get(DATA_DEALT_DAMAGE)) {
			this.entityData.set(DATA_DEALT_DAMAGE, true);
			if (!hasGoldenKill(player)) this.playSound(RPGSounds.GOLDEN_TOKEN_FAIL.get(), 2.0F, 1.0F);
		}
		return super.doHurtTarget(pEntity);
	}

	public void die(@NotNull DamageSource damageSource) {
		if (this.isInAnimation()) return;

		LivingEntity killer = damageSource.getEntity() instanceof LivingEntity le && le != this ? le : null;

		if (this.getSize() == 1) notifyFleeNearby(this, killer);
		if (!this.level().isClientSide && this.getSize() >= 3) notifySmallPebblesAfterBigDeath(this, killer);

		if (damageSource.getEntity() instanceof ServerPlayer player && player.getLastDamageSource() == null && !this.entityData.get(DATA_DEALT_DAMAGE))
			ModAdvancements.GOLDEN_KILL_PEBBLE_TRIGGER.trigger(player);

		super.die(damageSource);
		if (!level().isClientSide && !isRemoved()) vanishWithEffects();
	}

	private void vanishWithEffects() {
		if (!level().isClientSide) {
			ServerLevel serverLevel = (ServerLevel) level();
			serverLevel.sendParticles(ModParticles.SUMMON_REVOKE.get(),
					getX(), getY() + getBbHeight() / 2.0, getZ(),
					1, 0, 0, 0, 0);
		}
		discard();
	}

	private class FleeGoal extends Goal {
		private int fleeTime;
		private double targetX, targetY, targetZ;

		FleeGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return !isInAnimation() && Pebble.this.getSize() <= 2 && Pebble.this.fleeTicks > 0;
		}

		@Override
		public void start() {
			this.fleeTime = 100;
			this.pickTarget();
		}

		private void pickTarget() {
			double angle;

			LivingEntity threat = Pebble.this.fleeFrom;
			if (threat != null && threat.isAlive() && !threat.isRemoved()) {
				angle = Math.atan2(Pebble.this.getZ() - threat.getZ(), Pebble.this.getX() - threat.getX());
			} else {
				Player nearest = null;
				double best = Double.MAX_VALUE;
				for (Player p : Pebble.this.level().getEntitiesOfClass(Player.class, Pebble.this.getBoundingBox().inflate(16))) {
					if (p.isCreative() || p.isSpectator()) continue;
					double d = Pebble.this.distanceToSqr(p);
					if (d < best) {
						best = d;
						nearest = p;
					}
				}
				angle = nearest != null
						? Math.atan2(Pebble.this.getZ() - nearest.getZ(), Pebble.this.getX() - nearest.getX())
						: Pebble.this.getRandom().nextDouble() * Math.PI * 2;
			}

			double dist = 10 + Pebble.this.getRandom().nextDouble() * 8;
			this.targetX = Pebble.this.getX() + Math.cos(angle) * dist;
			this.targetZ = Pebble.this.getZ() + Math.sin(angle) * dist;
			this.targetY = Pebble.this.getY();
		}

		@Override
		public void tick() {
			Pebble.this.fleeTicks--;
			this.fleeTime--;
			if (this.fleeTime <= 0) {
				this.pickTarget();
				this.fleeTime = 100;
			}
			Pebble.this.getNavigation().moveTo(targetX, targetY, targetZ, 1.5D);
		}

		@Override
		public boolean canContinueToUse() {
			return !isInAnimation() && Pebble.this.getSize() <= 2 && Pebble.this.fleeTicks > 0;
		}

		@Override
		public void stop() {
			Pebble.this.getNavigation().stop();
			if (Pebble.this.fleeTicks <= 0 || Pebble.this.getSize() > 2) {
				Pebble.this.fleeFrom = null;
			}
		}
	}

	private class MergeGoal extends Goal {
		@Nullable
		private Pebble partner;
		private int cooldown = 0;

		MergeGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (isInAnimation()) return false;
			if (Pebble.this.getSize() >= 4) return false;
			if (Pebble.this.fleeTicks > 0) return false;
			if (cooldown > 0) {
				cooldown--;
				return false;
			}

			int mySize = Pebble.this.getSize();
			AABB area = Pebble.this.getBoundingBox().inflate(16.0);
			List<Pebble> candidates = Pebble.this.level().getEntitiesOfClass(Pebble.class, area,
					p -> p != Pebble.this && p.getSize() == mySize && !p.isRemoved()
							&& p.fleeTicks <= 0 && !p.isInAnimation());

			Pebble closest = null;
			double best = Double.MAX_VALUE;
			for (Pebble p : candidates) {
				double d = Pebble.this.distanceToSqr(p);
				if (d < best) {
					best = d;
					closest = p;
				}
			}
			this.partner = closest;
			return this.partner != null;
		}

		@Override
		public void tick() {
			if (partner == null || partner.isRemoved()) {
				this.stop();
				return;
			}

			double mergeDist = Pebble.this.getBbWidth() * 0.5
					+ partner.getBbWidth() * 0.5
					+ 0.4;

			if (Pebble.this.distanceTo(partner) < mergeDist) {
				Pebble.this.mergeWith(partner);
				return;
			}

			double dx = partner.getX() - Pebble.this.getX();
			double dz = partner.getZ() - Pebble.this.getZ();
			double distSq = dx * dx + dz * dz;
			if (distSq < 1.0E-4) return;
			double dist = Math.sqrt(distSq);

			if (dist > 1.5) {
				Pebble.this.getNavigation().moveTo(partner, 1.0D);
			} else {
				Pebble.this.getNavigation().stop();
				double speed = 0.12;
				Pebble.this.setDeltaMovement(
						(dx / dist) * speed,
						Pebble.this.getDeltaMovement().y,
						(dz / dist) * speed);
				Pebble.this.setYRot((float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
			}
		}

		@Override
		public boolean canContinueToUse() {
			return !isInAnimation() && partner != null && !partner.isRemoved()
					&& !partner.isInAnimation()
					&& Pebble.this.getSize() == partner.getSize()
					&& Pebble.this.fleeTicks <= 0
					&& Pebble.this.getSize() < 4;
		}

		@Override
		public void stop() {
			this.partner = null;
			this.cooldown = 20;
			Pebble.this.getNavigation().stop();
		}
	}

	private class AttackGoal extends MeleeAttackGoal {
		AttackGoal() {
			super(Pebble.this, 1.0D, true);
		}

		@Override
		public boolean canUse() {
			return !isInAnimation()
					&& Pebble.this.level().getDifficulty() != Difficulty.PEACEFUL
					&& Pebble.this.getTarget() != null
					&& super.canUse();
		}

		@Override
		public boolean canContinueToUse() {
			return !isInAnimation()
					&& Pebble.this.level().getDifficulty() != Difficulty.PEACEFUL
					&& Pebble.this.getTarget() != null
					&& super.canContinueToUse();
		}
	}
}