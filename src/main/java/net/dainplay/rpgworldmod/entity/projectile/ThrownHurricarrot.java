package net.dainplay.rpgworldmod.entity.projectile;

import net.dainplay.rpgworldmod.damage.ModDamageTypes;
import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.entity.ModEntities;
import net.dainplay.rpgworldmod.entity.custom.FriendlyRavager;
import net.dainplay.rpgworldmod.entity.custom.MosquitoSwarm;
import net.dainplay.rpgworldmod.item.ModItems;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ThrownHurricarrot extends AbstractArrow {

	private static final EntityDataAccessor<Byte> ID_BITES =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<Boolean> ID_RETURNING =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> ID_SEMI_RETURNING =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> ID_LATCHED =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<ItemStack> ID_ITEM_STACK =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Boolean> ID_TARGETING_FLIGHT =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> ID_BURYING =
			SynchedEntityData.defineId(ThrownHurricarrot.class, EntityDataSerializers.BOOLEAN);

	private static final byte BASE_BITES = 3;
	private static final int LATCH_TIMEOUT_TICKS = 100;
	private static final int LATCH_MAX_TICKS = 200;
	private static final double OWNER_FAR_DISTANCE_SQ = 64.0 * 64.0;
	private static final double SEARCH_RADIUS_NORMAL = 3.0;
	private static final double SEARCH_RADIUS_REDUCED = 2.0;
	private static final int SEARCH_RADIUS_RAMP_TICKS = 20;
	private static final double LATCH_BREAK_DISTANCE = 16.0;
	private static final int BITE_COOLDOWN_TICKS = 5;

	private static final int STALL_TICKS = 10;
	private static final double LOW_SPEED_SQ = 0.05 * 0.05;
	private static final double STALL_BOOST_SPEED = 0.5;

	private static final double LATCH_OFFSET = 0.35;
	private static final double BITE_DISTANCE_SQ = 1.5 * 1.5;
	private static final double LATCH_SIDE_EPS_SQ = 1.0E-4;
	private static final double LATCH_LOOK_DELTA = 0.001;

	private static final double FLIGHT_STEP = 2.5;
	private static final double BURY_REACH_DISTANCE = 0.4;

	private static final int BURY_ANIMATION_TICKS = 20;

	private static final double BURY_DEPTH = 1.5;

	private static final float LATCHED_SPIN_PER_TICK = 4.0F;
	private static final float SPIN_SPEED_MULTIPLIER = 60.0F;
	private static final float FULL_ROTATION_DEGREES = 360.0F;

	private static final double TARGETING_RAY_LENGTH = 64.0;
	private static final double TARGETING_LATCH_DISTANCE = LATCH_OFFSET + 0.5;
	private static final int FORCED_TARGET_GRACE_TICKS = 5;

	private UUID targetUUID = null;
	private UUID forcedTargetUUID = null;
	private int lifeTicks = 0;
	private int biteCooldown = 0;
	private int latchedTicks = 0;
	private int stallTicks = 0;
	private int forcedTargetNullTicks = 0;
	private boolean bounced = false;
	private boolean hasEverLatched = false;
	private boolean initialTargetingDone = false;

	private float spinAccumulator = 0.0F;


	@Nullable
	private Vec3 buryTarget = null;

	@Nullable
	private Vec3 buryStartPos = null;
	private int buryTicks = 0;

	public ThrownHurricarrot(EntityType<? extends ThrownHurricarrot> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public ThrownHurricarrot(Level level, LivingEntity shooter, ItemStack stack) {
		super(ModEntities.HURRICARROT_PROJECTILE.get(), shooter, level);
		this.setHurricarrotItem(stack.copy());
		this.setBites((byte) this.getMaxBites());
		this.setReturning(false);
		this.setSemiReturning(false);
		this.setLatched(false);
		this.setNoGravity(true);
	}

	public static ThrownHurricarrot createInacarrotTrap(Level level, Vec3 spawnPos,
														@Nullable Entity target, @Nullable Vec3 buryPos) {
		ThrownHurricarrot h = new ThrownHurricarrot(ModEntities.HURRICARROT_PROJECTILE.get(), level);
		h.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
		h.setHurricarrotItem(new ItemStack(ModItems.HURRICARROT.get()));

		boolean peaceful = level.getDifficulty() == Difficulty.PEACEFUL;

		h.setBites((byte) (peaceful ? 0 : 3));
		h.setReturning(false);
		h.setSemiReturning(false);
		h.setLatched(false);
		h.setNoGravity(true);
		h.setNoPhysics(true);
		h.initialTargetingDone = true;
		h.pickup = Pickup.DISALLOWED;
		h.buryTarget = buryPos;

		if (!peaceful && target != null) {
			h.forcedTargetUUID = target.getUUID();
			h.setTargetingFlight(true);
		}

		return h;
	}

	private static boolean aabbIntersectsSegment(AABB box, Vec3 a, Vec3 b, double radiusSq) {
		double r = Math.sqrt(radiusSq);
		AABB expanded = box.inflate(r);
		Vec3 dir = b.subtract(a);
		double tMin = 0.0;
		double tMax = 1.0;

		if (Math.abs(dir.x) < 1.0E-8) {
			if (a.x < expanded.minX || a.x > expanded.maxX) return false;
		} else {
			double inv = 1.0 / dir.x;
			double t1 = (expanded.minX - a.x) * inv;
			double t2 = (expanded.maxX - a.x) * inv;
			if (t1 > t2) {
				double tmp = t1;
				t1 = t2;
				t2 = tmp;
			}
			tMin = Math.max(tMin, t1);
			tMax = Math.min(tMax, t2);
			if (tMin > tMax) return false;
		}

		if (Math.abs(dir.y) < 1.0E-8) {
			if (a.y < expanded.minY || a.y > expanded.maxY) return false;
		} else {
			double inv = 1.0 / dir.y;
			double t1 = (expanded.minY - a.y) * inv;
			double t2 = (expanded.maxY - a.y) * inv;
			if (t1 > t2) {
				double tmp = t1;
				t1 = t2;
				t2 = tmp;
			}
			tMin = Math.max(tMin, t1);
			tMax = Math.min(tMax, t2);
			if (tMin > tMax) return false;
		}

		if (Math.abs(dir.z) < 1.0E-8) {
			return !(a.z < expanded.minZ) && !(a.z > expanded.maxZ);
		} else {
			double inv = 1.0 / dir.z;
			double t1 = (expanded.minZ - a.z) * inv;
			double t2 = (expanded.maxZ - a.z) * inv;
			if (t1 > t2) {
				double tmp = t1;
				t1 = t2;
				t2 = tmp;
			}
			tMin = Math.max(tMin, t1);
			tMax = Math.min(tMax, t2);
			return !(tMin > tMax);
		}
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(ID_BITES, BASE_BITES);
		this.entityData.define(ID_RETURNING, false);
		this.entityData.define(ID_SEMI_RETURNING, false);
		this.entityData.define(ID_LATCHED, false);
		this.entityData.define(ID_ITEM_STACK, new ItemStack(ModItems.HURRICARROT.get()));
		this.entityData.define(ID_TARGETING_FLIGHT, false);
		this.entityData.define(ID_BURYING, false);
	}

	private int getMaxBites() {
		int appetite = EnchantmentHelper.getItemEnchantmentLevel(
				ModEnchantments.APPETITE.get(),
				this.getHurricarrotItem()
		);
		return BASE_BITES + appetite;
	}

	private boolean hasCollectionEnchant() {
		return EnchantmentHelper.getItemEnchantmentLevel(
				ModEnchantments.COLLECTION.get(), this.getHurricarrotItem()) > 0;
	}

	private boolean hasTargetingEnchant() {
		return EnchantmentHelper.getItemEnchantmentLevel(
				ModEnchantments.TARGETING.get(), this.getHurricarrotItem()) > 0;
	}

	public byte getBites() {
		return this.entityData.get(ID_BITES);
	}

	public void setBites(byte value) {
		this.entityData.set(ID_BITES, value);
	}

	public boolean isReturning() {
		return this.entityData.get(ID_RETURNING);
	}

	public void setReturning(boolean value) {
		this.entityData.set(ID_RETURNING, value);
	}

	public boolean isSemiReturning() {
		return this.entityData.get(ID_SEMI_RETURNING);
	}

	public void setSemiReturning(boolean value) {
		this.entityData.set(ID_SEMI_RETURNING, value);
	}

	public boolean isLatched() {
		return this.entityData.get(ID_LATCHED);
	}

	public void setLatched(boolean value) {
		if (!isLatched() && value) {
			LivingEntity ownerEntity = this.getOwner() instanceof LivingEntity l ? l : null;
			if (ownerEntity == null) {
				this.playSound(RPGSounds.INACARROT_HISS.get(), 1F,
						1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.4F);
			} else {
				this.playSound(RPGSounds.HURRICARROT_HISS.get(), 1F,
						1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.4F);
			}
		}
		this.entityData.set(ID_LATCHED, value);
	}

	public ItemStack getHurricarrotItem() {
		return this.entityData.get(ID_ITEM_STACK);
	}

	public void setHurricarrotItem(ItemStack value) {
		this.entityData.set(ID_ITEM_STACK, value);
	}

	public boolean isBounced() {
		return this.bounced;
	}

	public void setBounced(boolean value) {
		this.bounced = value;
	}

	public boolean isTargetingFlight() {
		return this.entityData.get(ID_TARGETING_FLIGHT);
	}

	private void setTargetingFlight(boolean value) {
		this.entityData.set(ID_TARGETING_FLIGHT, value);
	}

	public boolean isBurying() {
		return this.entityData.get(ID_BURYING);
	}

	private void setBurying(boolean value) {
		this.entityData.set(ID_BURYING, value);
	}

	private boolean hasActiveForcedTarget() {
		return this.forcedTargetUUID != null
				&& !this.isReturning()
				&& !this.isSemiReturning()
				&& !this.isLatched();
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		if (this.hasActiveForcedTarget()) {
			Entity forced = this.getForcedTarget();
			if (forced == null) return false;
			return entity == forced;
		}
		return super.canHitEntity(entity);
	}

	@Override
	public void tick() {
		this.lifeTicks++;

		if (this.level().isClientSide) {
			super.tick();
			return;
		}

		this.tickSwooshSound();


		if (this.isBurying()) {
			if (this.tickBuryingAnimation()) {
				if (!this.isRemoved()) super.tick();
			}
			return;
		}


		if (this.buryTarget != null
				&& !this.isLatched()
				&& (this.isReturning() || this.isSemiReturning() || this.getBites() <= 0)) {
			if (this.tickBurying()) {
				if (!this.isRemoved()) super.tick();
				return;
			}
		}

		if (this.processForcedTarget()) {
			if (!this.isRemoved()) super.tick();
			return;
		}

		if (this.isLatched()) {
			this.tickLatched();
			if (!this.isRemoved()) super.tick();
			return;
		}

		if (this.isReturning() || this.isSemiReturning()) {
			if (this.hasCollectionEnchant()) {
				Entity collectible = this.findCollectibleTarget(this.computeSearchRadius());
				if (collectible != null) {
					boolean wasReturning = this.isReturning();
					boolean wasSemi = this.isSemiReturning();
					this.latchTo(collectible);
					this.setReturning(wasReturning);
					this.setSemiReturning(wasSemi);
					if (!this.isRemoved()) super.tick();
					return;
				}
			}
			this.flyToOwner();
			if (!this.isRemoved()) super.tick();
			return;
		}

		if (!this.initialTargetingDone && this.hasTargetingEnchant() && this.getBites() > 0) {
			this.initialTargetingDone = true;
			this.tryTargetingSelection();
			if (this.processForcedTarget()) {
				if (!this.isRemoved()) super.tick();
				return;
			}
		}

		Entity owner = this.getOwner();
		if (owner != null && this.distanceToSqr(owner) > OWNER_FAR_DISTANCE_SQ) {
			this.enterSemiReturning();
			if (this.processForcedTarget()) {
				if (!this.isRemoved()) super.tick();
				return;
			}
		}

		if (!this.hasEverLatched && this.lifeTicks > LATCH_TIMEOUT_TICKS && !this.isSemiReturning()) {
			this.enterSemiReturning();
			if (this.processForcedTarget()) {
				if (!this.isRemoved()) super.tick();
				return;
			}
		}

		if (!this.isLatched() && !this.isReturning()) {
			if (this.getDeltaMovement().lengthSqr() < LOW_SPEED_SQ) {
				if (++this.stallTicks >= STALL_TICKS) {
					this.stallTicks = 0;
					if (!this.isSemiReturning()) {
						this.enterSemiReturning();
						if (this.processForcedTarget()) {
							if (!this.isRemoved()) super.tick();
							return;
						}
					}
					Entity o = this.getOwner();
					if (o != null && o.isAlive()) {
						Vec3 dir = o.getEyePosition().subtract(this.position());
						if (dir.lengthSqr() > 1.0E-6) {
							this.setDeltaMovement(dir.normalize().scale(STALL_BOOST_SPEED));
						}
					}
				}
			} else {
				this.stallTicks = 0;
			}
		} else {
			this.stallTicks = 0;
		}

		double searchRadius = this.computeSearchRadius();
		Entity candidate = this.findTarget(searchRadius);
		if (candidate != null) {
			this.onTargetFound(candidate, owner);
			if (!this.isRemoved()) super.tick();
			return;
		}

		super.tick();
	}


	private boolean tickBurying() {
		Vec3 target = this.buryTarget;
		if (target == null) return false;

		if (this.isLatched()) this.detach();
		this.setNoPhysics(true);
		this.setNoGravity(true);

		Vec3 current = this.position();
		Vec3 delta = target.subtract(current);
		double dist = delta.length();

		if (dist < BURY_REACH_DISTANCE) {
			this.startBurying();
			return true;
		}

		double step = Math.min(FLIGHT_STEP, dist);
		this.setPos(current.x + delta.x / dist * step,
				current.y + delta.y / dist * step,
				current.z + delta.z / dist * step);
		this.setDeltaMovement(delta.normalize().scale(LATCH_LOOK_DELTA));
		return true;
	}

	private void startBurying() {
		this.buryStartPos = this.position();
		this.buryTicks = 0;
		this.setBurying(true);
		this.setDeltaMovement(Vec3.ZERO);
		this.spawnBuryParticles();
		this.playSound(RPGSounds.INACARROT_FLEE.get(), 1.0F, (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.4F);
	}


	private boolean tickBuryingAnimation() {
		this.buryTicks++;
		float progress = Math.min(1f, this.buryTicks / (float) BURY_ANIMATION_TICKS);

		Vec3 base = this.buryStartPos != null ? this.buryStartPos : this.position();
		double descent = BURY_DEPTH * progress;
		this.setPos(base.x, base.y - descent, base.z);
		this.setDeltaMovement(Vec3.ZERO);

		this.spawnBuryParticles();

		if (progress >= 1f) {
			this.discard();
			return false;
		}
		return true;
	}

	private void spawnBuryParticles() {
		if (!(this.level() instanceof ServerLevel server)) return;
		Vec3 base = this.buryStartPos != null ? this.buryStartPos : this.position();
		BlockPos p = BlockPos.containing(base);

		BlockState below = null;
		for (int i = 1; i <= 3; i++) {
			BlockState cand = server.getBlockState(p.below(i));
			if (!cand.isAir() && cand.getRenderShape() != RenderShape.INVISIBLE) {
				below = cand;
				break;
			}
		}
		if (below == null) below = Blocks.DIRT.defaultBlockState();

		BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, below);
		server.sendParticles(
				particle,
				p.getX() + 0.5, p.getY() + 0.15, p.getZ() + 0.5,
				6,
				0.3, 0.05, 0.3,
				0.1
		);
	}

	private boolean processForcedTarget() {
		if (!this.hasActiveForcedTarget()) return false;
		return this.tickForcedTarget();
	}

	private boolean tickForcedTarget() {
		Entity target = this.getForcedTarget();
		if (target == null || !target.isAlive()) {
			if (++this.forcedTargetNullTicks < FORCED_TARGET_GRACE_TICKS) {
				this.setNoPhysics(true);
				this.setNoGravity(true);
				return true;
			}
			this.forcedTargetNullTicks = 0;
			this.clearForcedTarget();
			if (!this.isReturning() && !this.isSemiReturning() && !this.isLatched()) {
				this.setNoPhysics(false);
				this.setNoGravity(true);
			}
			return false;
		}
		this.forcedTargetNullTicks = 0;

		Vec3 targetCenter = target.getBoundingBox().getCenter();
		if (this.position().distanceToSqr(targetCenter) <= TARGETING_LATCH_DISTANCE * TARGETING_LATCH_DISTANCE) {
			this.latchTo(target);
			this.clearForcedTarget();
			return true;
		}

		this.setNoPhysics(true);
		this.setNoGravity(true);
		this.flyToTarget(target);
		return true;
	}

	private void tickSwooshSound() {
		float spinPerTick;
		if (this.isLatched()) {
			spinPerTick = LATCHED_SPIN_PER_TICK;
		} else {
			spinPerTick = (float) this.getDeltaMovement().length() * SPIN_SPEED_MULTIPLIER;
		}
		this.spinAccumulator += spinPerTick;
		while (this.spinAccumulator >= FULL_ROTATION_DEGREES) {
			this.spinAccumulator -= FULL_ROTATION_DEGREES;
			this.playSound(RPGSounds.HURRICARROT_SWOOSH.get(), 1.0F,
					1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F);
		}
	}

	private double computeSearchRadius() {
		if (this.isBounced() || this.isSemiReturning()) return SEARCH_RADIUS_REDUCED;
		double progress = Math.min(1.0, this.lifeTicks / (double) SEARCH_RADIUS_RAMP_TICKS);
		return SEARCH_RADIUS_NORMAL * progress;
	}

	private void tickLatched() {
		Entity target = this.getTarget();
		boolean lostTarget = target == null || !target.isAlive()
				|| this.distanceTo(target) > LATCH_BREAK_DISTANCE;

		if (lostTarget) {
			this.detach();
			this.setNoPhysics(true);
			if (this.isReturning() || this.isSemiReturning()) {
			} else if (this.getBites() > 0) {
				this.enterSemiReturning();
			} else {
				this.enterReturning();
			}
			return;
		}

		if (this.isCollectible(target)) {
			this.flyToTarget(target);
			if (this.distanceToSqr(target) <= BITE_DISTANCE_SQ) {
				boolean wasReturning = this.isReturning();
				boolean wasSemi = this.isSemiReturning();
				boolean collected = this.tryCollect(target);
				if (collected) {
					this.detach();
					this.setNoPhysics(true);
					this.setReturning(wasReturning);
					this.setSemiReturning(wasSemi);
					if (!wasReturning && !wasSemi && this.getBites() <= 0) {
						this.enterReturning();
					}
				}
			}
			return;
		}

		this.latchedTicks++;
		if (this.latchedTicks > LATCH_MAX_TICKS) {
			this.detach();
			this.setNoPhysics(true);
			this.enterReturning();
			return;
		}

		this.flyToTarget(target);

		if (target instanceof LivingEntity living) {
			this.tryBite(living);
		} else {
			this.detach();
			this.setNoPhysics(true);
			this.enterReturning();
			return;
		}

		if (this.getBites() <= 0) {
			this.detach();
			this.setNoPhysics(true);
			this.enterReturning();
		}
	}

	private boolean tryCollect(Entity target) {
		if (!(this.getOwner() instanceof Player player)) return false;
		if (target instanceof ItemEntity itemEntity) {
			ItemStack stack = itemEntity.getItem();
			if (stack.isEmpty()) {
				itemEntity.discard();
				return true;
			}
			ItemStack copy = stack.copy();
			if (!player.getInventory().add(copy)) player.drop(copy, false);
			itemEntity.discard();
			return true;
		}
		if (target instanceof ExperienceOrb orb) {
			player.giveExperiencePoints(repairPlayerItems(player, orb.getValue()));
			orb.discard();
			return true;
		}
		return false;
	}

	private int repairPlayerItems(Player pPlayer, int pRepairAmount) {
		Map.Entry<EquipmentSlot, ItemStack> entry = EnchantmentHelper.getRandomItemWith(Enchantments.MENDING, pPlayer, ItemStack::isDamaged);
		if (entry != null) {
			ItemStack itemstack = entry.getValue();
			int i = Math.min((int) (pRepairAmount * itemstack.getXpRepairRatio()), itemstack.getDamageValue());
			itemstack.setDamageValue(itemstack.getDamageValue() - i);
			int j = pRepairAmount - i / 2;
			return j > 0 ? this.repairPlayerItems(pPlayer, j) : 0;
		} else {
			return pRepairAmount;
		}
	}

	private void onTargetFound(Entity candidate, @Nullable Entity owner) {
		if (owner != null && candidate == owner) {
			this.enterReturning();
		} else {
			this.latchTo(candidate);
		}
	}

	private void enterReturning() {
		this.clearForcedTarget();
		this.targetUUID = null;
		this.latchedTicks = 0;
		this.stallTicks = 0;
		this.setLatched(false);
		this.setSemiReturning(false);
		this.setReturning(true);
		this.setNoPhysics(true);
		this.setNoGravity(true);
	}

	private void enterSemiReturning() {
		this.clearForcedTarget();
		this.targetUUID = null;
		this.latchedTicks = 0;
		this.stallTicks = 0;
		this.setLatched(false);
		this.setReturning(false);
		this.setSemiReturning(true);
		this.setNoPhysics(true);
		this.setNoGravity(true);
		if (this.hasTargetingEnchant() && this.getBites() > 0) {
			this.tryTargetingSelection();
		}
	}

	private void clearForcedTarget() {
		this.forcedTargetUUID = null;
		this.forcedTargetNullTicks = 0;
		this.setTargetingFlight(false);
	}

	@Nullable
	private Entity getForcedTarget() {
		if (this.forcedTargetUUID == null) return null;
		if (this.level() instanceof ServerLevel server) return server.getEntity(this.forcedTargetUUID);
		return null;
	}

	private void tryTargetingSelection() {
		if (this.forcedTargetUUID != null) return;
		if (!this.hasTargetingEnchant() || this.getBites() <= 0) return;
		if (this.isLatched() || this.isReturning()) return;

		Vec3 start = this.position();
		Vec3 dir = this.getDeltaMovement();

		if (this.isSemiReturning()) {
			Entity owner = this.getOwner();
			if (owner != null) {
				Vec3 toOwner = owner.getEyePosition().subtract(start);
				if (toOwner.lengthSqr() > 1.0E-6) dir = toOwner;
			}
		}
		if (dir.lengthSqr() < 1.0E-6) {
			Entity owner = this.getOwner();
			if (owner != null) dir = owner.getEyePosition().subtract(start);
		}
		if (dir.lengthSqr() < 1.0E-6) dir = this.getLookAngle();
		if (dir.lengthSqr() < 1.0E-6) return;

		dir = dir.normalize();
		Vec3 end = start.add(dir.scale(TARGETING_RAY_LENGTH));

		HitResult blockHit = this.level().clip(new ClipContext(
				start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		if (blockHit.getType() != HitResult.Type.MISS) end = blockHit.getLocation();

		double radius = this.computeSearchRadius();
		if (radius <= 2.0) radius = 2.0;

		AABB area = new AABB(
				Math.min(start.x, end.x) - radius - 1.0,
				Math.min(start.y, end.y) - radius - 1.0,
				Math.min(start.z, end.z) - radius - 1.0,
				Math.max(start.x, end.x) + radius + 1.0,
				Math.max(start.y, end.y) + radius + 1.0,
				Math.max(start.z, end.z) + radius + 1.0);

		Entity owner = this.getOwner();
		List<LivingEntity> candidates = this.level().getEntitiesOfClass(
				LivingEntity.class, area, e -> e != owner && this.isValidTarget(e));

		List<LivingEntity> alongRay = new ArrayList<>();
		double radiusSq = radius * radius;
		for (LivingEntity e : candidates) {
			if (aabbIntersectsSegment(e.getBoundingBox(), start, end, radiusSq)) {
				alongRay.add(e);
			}
		}
		if (alongRay.isEmpty()) return;

		LivingEntity best = null;
		float bestHealth = Float.MAX_VALUE;
		double bestDistance = Double.MAX_VALUE;
		for (LivingEntity e : alongRay) {
			float health = e.getHealth();
			double distance = this.distanceToSqr(e);
			if (health < bestHealth - 1.0E-6
					|| (Math.abs(health - bestHealth) <= 1.0E-6 && distance < bestDistance)) {
				best = e;
				bestHealth = health;
				bestDistance = distance;
			}
		}
		if (best == null) return;

		this.forcedTargetUUID = best.getUUID();
		this.forcedTargetNullTicks = 0;
		this.setTargetingFlight(true);
		this.targetUUID = null;
		this.latchedTicks = 0;
		this.stallTicks = 0;
		this.setLatched(false);
		this.setReturning(false);
		this.setSemiReturning(false);
		this.setNoPhysics(true);
		this.setNoGravity(true);
	}

	@Nullable
	private Entity findTarget(double radius) {
		if (radius <= 0.0) return null;
		AABB area = this.getBoundingBox().inflate(radius);
		List<Entity> candidates = this.level().getEntities(this, area, this::isValidTarget);
		if (candidates.isEmpty()) return null;

		Entity owner = this.getOwner();
		Entity closestNonOwner = null;
		double closestNonOwnerDist = Double.MAX_VALUE;
		Entity closestOwner = null;
		double closestOwnerDist = Double.MAX_VALUE;

		for (Entity e : candidates) {
			double d = this.distanceToSqr(e);
			if (e == owner) {
				if (d < closestOwnerDist) {
					closestOwnerDist = d;
					closestOwner = e;
				}
			} else {
				if (d < closestNonOwnerDist) {
					closestNonOwnerDist = d;
					closestNonOwner = e;
				}
			}
		}
		return closestNonOwner != null ? closestNonOwner : closestOwner;
	}

	@Nullable
	private Entity findCollectibleTarget(double radius) {
		if (radius <= 0.0) return null;
		AABB area = this.getBoundingBox().inflate(radius);
		List<Entity> candidates = this.level().getEntities(this, area, this::isValidCollectible);
		if (candidates.isEmpty()) return null;
		Entity closest = null;
		double closestDist = Double.MAX_VALUE;
		for (Entity e : candidates) {
			double d = this.distanceToSqr(e);
			if (d < closestDist) {
				closestDist = d;
				closest = e;
			}
		}
		return closest;
	}

	private boolean isCollectible(Entity entity) {
		return entity instanceof ItemEntity || entity instanceof ExperienceOrb;
	}

	private boolean isValidCollectible(Entity entity) {
		if (!this.hasCollectionEnchant()) return false;
		if (!(this.getOwner() instanceof Player)) return false;
		if (entity == this || entity.isRemoved() || !entity.isAlive()) return false;
		return this.isCollectible(entity);
	}

	private boolean isValidTarget(Entity entity) {
		if (entity == null || entity == this) return false;
		if (!entity.isAlive() || entity.isSpectator()) return false;
		Entity ownerEntity = this.getOwner();
		if (entity == ownerEntity) return this.isBounced();
		if (this.isCollectible(entity)) return this.isValidCollectible(entity);
		if (!(entity instanceof LivingEntity living)) return false;
		return this.isValidLivingTarget(living);
	}

	private boolean isValidLivingTarget(LivingEntity entity) {
		if (!entity.isAlive() || entity.isSpectator()) return false;
		Entity ownerEntity = this.getOwner();
		if (entity == ownerEntity) return this.isBounced();
		if (entity instanceof MosquitoSwarm) return false;
		if (entity instanceof FriendlyRavager ravager) {
			return ownerEntity instanceof LivingEntity owner && ravager.getTarget() == owner;
		}
		if (ownerEntity instanceof LivingEntity owner) {
			if (owner.isAlliedTo(entity)) return false;
			if (entity instanceof TamableAnimal tame && tame.getOwner() == owner) return false;
		}
		if (entity instanceof Enemy && !(entity instanceof NeutralMob)) return true;
		if (ownerEntity instanceof LivingEntity owner) {
			if (entity instanceof NeutralMob neutral && neutral.getTarget() == owner) return true;
			if (entity instanceof Player player) {
				if (owner.getLastHurtMob() == player) return true;
				return owner.getLastHurtByMob() == player;
			}
		}
		return false;
	}

	private void latchTo(Entity target) {
		this.clearForcedTarget();
		this.targetUUID = target.getUUID();
		this.hasEverLatched = true;
		this.latchedTicks = 0;
		this.stallTicks = 0;
		this.setLatched(true);
		this.setReturning(false);
		this.setSemiReturning(false);
		this.setNoPhysics(true);
		this.setNoGravity(true);

		Vec3 targetCenter = target.getBoundingBox().getCenter();
		Vec3 side = this.position().subtract(targetCenter);
		if (side.lengthSqr() < LATCH_SIDE_EPS_SQ) side = this.getDeltaMovement();
		if (side.lengthSqr() < LATCH_SIDE_EPS_SQ) side = new Vec3(0, 0, 1);
		Vec3 dir = side.normalize();

		Vec3 desiredPos = targetCenter.add(dir.scale(LATCH_OFFSET));
		Vec3 toDesired = desiredPos.subtract(this.position());
		double dist = toDesired.length();
		if (dist > 1.0E-4) {
			double step = Math.min(FLIGHT_STEP, dist);
			this.setDeltaMovement(toDesired.scale(step / dist));
		} else {
			this.setDeltaMovement(Vec3.ZERO);
		}
	}

	private void detach() {
		this.targetUUID = null;
		this.latchedTicks = 0;
		this.setLatched(false);
	}

	@Nullable
	private Entity getTarget() {
		if (this.targetUUID == null) return null;
		if (this.level() instanceof ServerLevel server) return server.getEntity(this.targetUUID);
		return null;
	}

	private void flyToTarget(Entity target) {
		Vec3 targetCenter = target.getBoundingBox().getCenter();
		Vec3 currentPos = this.position();

		Vec3 offset = currentPos.subtract(targetCenter);
		Vec3 dir;
		if (offset.lengthSqr() > LATCH_SIDE_EPS_SQ) {
			dir = offset.normalize();
		} else {
			Vec3 mv = this.getDeltaMovement();
			dir = mv.lengthSqr() > LATCH_SIDE_EPS_SQ ? mv.normalize() : new Vec3(0, 0, 1);
		}

		Vec3 desiredPos = targetCenter.add(dir.scale(LATCH_OFFSET));
		Vec3 toDesired = desiredPos.subtract(currentPos);
		double distToDesired = toDesired.length();

		Vec3 newPos;
		if (distToDesired > 1.0E-4) {
			double step = Math.min(FLIGHT_STEP, distToDesired);
			newPos = currentPos.add(toDesired.scale(step / distToDesired));
		} else {
			newPos = desiredPos;
		}
		this.setPos(newPos.x, newPos.y, newPos.z);

		Vec3 toCenter = targetCenter.subtract(newPos);
		if (toCenter.lengthSqr() > 1.0E-6) {
			this.setDeltaMovement(toCenter.normalize().scale(LATCH_LOOK_DELTA));
		} else {
			this.setDeltaMovement(Vec3.ZERO);
		}
	}

	private void flyToOwner() {
		Entity owner = this.getOwner();
		if (owner == null || !owner.isAlive()) {
			this.dropPickupItemIfAllowed();
			this.discard();
			return;
		}
		if (this.distanceTo(owner) < 1.5D && !this.isLatched()) {
			if (this.pickup == AbstractArrow.Pickup.ALLOWED && owner instanceof Player player) {
				if (!player.getInventory().add(this.getPickupItem())) {
					player.drop(this.getPickupItem(), false);
				}
			}
			this.discard();
			return;
		}
		this.setNoPhysics(true);
		this.setNoGravity(true);
		Vec3 vec = owner.getEyePosition().subtract(this.position());
		double speed = 0.05D * 3.0D;
		this.setDeltaMovement(this.getDeltaMovement().scale(0.95D).add(vec.normalize().scale(speed)));
	}

	private void dropPickupItemIfAllowed() {
		if (this.pickup != AbstractArrow.Pickup.ALLOWED) return;
		this.spawnAtLocation(this.getPickupItem());
	}

	private void tryBite(LivingEntity target) {
		if (this.biteCooldown > 0) {
			this.biteCooldown--;
			return;
		}
		if (this.getBites() <= 0) return;
		if (this.distanceToSqr(target) > BITE_DISTANCE_SQ) return;

		LivingEntity ownerEntity = this.getOwner() instanceof LivingEntity l ? l : null;
		if (ownerEntity == null) {
			target.hurt(ModDamageTypes.getDamageSource(this.level(), ModDamageTypes.INACARROT_BITE), 1.5f);
		} else {
			DamageSource source = ModDamageTypes.getIndirectEntityDamageSource(
					this.level(), ModDamageTypes.BITE, this, ownerEntity);
			target.hurt(source, 1.5F);
		}
		this.setBites((byte) (this.getBites() - 1));
		this.biteCooldown = BITE_COOLDOWN_TICKS;
		this.playSound(SoundEvents.GENERIC_EAT, 1.0F,
				1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.4F);
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		if (this.level().isClientSide) return;
		if (this.isBurying()) return;
		if (this.isReturning() || this.isSemiReturning() || this.isLatched()) return;
		if (this.hasActiveForcedTarget()) return;

		BlockState blockstate = this.level().getBlockState(result.getBlockPos());
		blockstate.onProjectileHit(this.level(), blockstate, result, this);

		Vec3 motion = this.getDeltaMovement();
		Vec3 vec3 = result.getLocation().subtract(this.getX(), this.getY(), this.getZ());
		Vec3 correction = vec3.lengthSqr() > 1.0E-6 ? vec3.normalize().scale(0.05F) : Vec3.ZERO;
		this.setPosRaw(this.getX() - correction.x, this.getY() - correction.y, this.getZ() - correction.z);

		SoundEvent blockHitSound = blockstate.getSoundType().getHitSound();
		if (blockHitSound != null) {
			this.playSound(blockHitSound, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
		}

		this.shakeTime = 7;
		this.setCritArrow(false);
		this.setPierceLevel((byte) 0);
		this.setShotFromCrossbow(false);
		this.resetPiercedEntities();
		this.inGround = false;

		this.setBounced(true);
		this.setBites((byte) (this.getBites() - 1));
		this.setDeltaMovement(motion.scale(-0.8D));

		if (this.getBites() <= 0) {
			this.enterReturning();
		} else if (this.hasTargetingEnchant()) {
			this.tryTargetingSelection();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		if (this.level().isClientSide) return;
		if (this.isBurying()) return;
		if (this.isReturning() || this.isLatched()) return;

		Entity entity = result.getEntity();

		if (this.hasActiveForcedTarget()) {
			Entity forced = this.getForcedTarget();
			if (forced == null || entity != forced) return;
		}

		if (this.isValidTarget(entity)) {
			Entity owner = this.getOwner();
			if (owner != null && entity == owner) {
				this.enterReturning();
			} else {
				this.latchTo(entity);
			}
		} else if (this.forcedTargetUUID != null && entity.getUUID().equals(this.forcedTargetUUID)) {
			this.latchTo(entity);
			this.clearForcedTarget();
		}
	}

	@Override
	public void playerTouch(Player pPlayer) {
		if (this.isLatched() || this.isBurying()) return;
		if (this.hasActiveForcedTarget()) return;
		if (this.buryTarget != null) return;
		super.playerTouch(pPlayer);
	}

	@Override
	protected boolean tryPickup(Player pPlayer) {
		if (this.isLatched() || this.isBurying()) return false;
		if (this.hasActiveForcedTarget()) return false;
		if (this.buryTarget != null) return false;

		if (!this.ownedBy(pPlayer)) return false;

		return super.tryPickup(pPlayer)
				|| (this.isNoPhysics() && pPlayer.getInventory().add(this.getPickupItem()));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("HurricarrotItem", 10)) {
			this.setHurricarrotItem(ItemStack.of(compound.getCompound("HurricarrotItem")));
		}
		this.setBites(compound.getByte("Bites"));
		this.setBites((byte) Math.min(this.getBites(), this.getMaxBites()));
		this.setReturning(compound.getBoolean("Returning"));
		this.setSemiReturning(compound.getBoolean("SemiReturning"));
		this.setLatched(compound.getBoolean("Latched"));
		this.setBurying(compound.getBoolean("Burying"));
		this.bounced = compound.getBoolean("Bounced");
		this.hasEverLatched = compound.getBoolean("HasEverLatched");
		if (compound.hasUUID("Target")) this.targetUUID = compound.getUUID("Target");
		if (compound.hasUUID("ForcedTarget")) this.forcedTargetUUID = compound.getUUID("ForcedTarget");
		this.setTargetingFlight(this.forcedTargetUUID != null);
		this.lifeTicks = compound.getInt("LifeTicks");
		this.latchedTicks = compound.getInt("LatchedTicks");
		this.spinAccumulator = compound.getFloat("SpinAccumulator");
		this.buryTicks = compound.getInt("BuryTicks");

		if (compound.contains("BuryTarget")) {
			CompoundTag bt = compound.getCompound("BuryTarget");
			this.buryTarget = new Vec3(bt.getDouble("X"), bt.getDouble("Y"), bt.getDouble("Z"));
		}
		if (compound.contains("BuryStartPos")) {
			CompoundTag bt = compound.getCompound("BuryStartPos");
			this.buryStartPos = new Vec3(bt.getDouble("X"), bt.getDouble("Y"), bt.getDouble("Z"));
		}
		this.initialTargetingDone = this.lifeTicks > 0;
		this.setNoGravity(true);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.put("HurricarrotItem", this.getHurricarrotItem().save(new CompoundTag()));
		compound.putByte("Bites", this.getBites());
		compound.putBoolean("Returning", this.isReturning());
		compound.putBoolean("SemiReturning", this.isSemiReturning());
		compound.putBoolean("Latched", this.isLatched());
		compound.putBoolean("Burying", this.isBurying());
		compound.putBoolean("Bounced", this.bounced);
		compound.putBoolean("HasEverLatched", this.hasEverLatched);
		if (this.targetUUID != null) compound.putUUID("Target", this.targetUUID);
		if (this.forcedTargetUUID != null) compound.putUUID("ForcedTarget", this.forcedTargetUUID);
		compound.putInt("LifeTicks", this.lifeTicks);
		compound.putInt("LatchedTicks", this.latchedTicks);
		compound.putFloat("SpinAccumulator", this.spinAccumulator);
		compound.putInt("BuryTicks", this.buryTicks);
		if (this.buryTarget != null) {
			CompoundTag bt = new CompoundTag();
			bt.putDouble("X", this.buryTarget.x);
			bt.putDouble("Y", this.buryTarget.y);
			bt.putDouble("Z", this.buryTarget.z);
			compound.put("BuryTarget", bt);
		}
		if (this.buryStartPos != null) {
			CompoundTag bt = new CompoundTag();
			bt.putDouble("X", this.buryStartPos.x);
			bt.putDouble("Y", this.buryStartPos.y);
			bt.putDouble("Z", this.buryStartPos.z);
			compound.put("BuryStartPos", bt);
		}
	}

	@Override
	public ItemStack getPickupItem() {
		return this.getHurricarrotItem().copy();
	}

	@Override
	protected float getWaterInertia() {
		return 0.4F;
	}
}