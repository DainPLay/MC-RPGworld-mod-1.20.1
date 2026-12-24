package net.dainplay.rpgworldmod.entity.projectile;

import net.dainplay.rpgworldmod.damage.ModDamageTypes;
import net.dainplay.rpgworldmod.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public class SummonedStalactiteEntity extends FallingBlockEntity {

	private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
			SynchedEntityData.defineId(SummonedStalactiteEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final EntityDataAccessor<Long> DATA_GLOW_START =
			SynchedEntityData.defineId(SummonedStalactiteEntity.class, EntityDataSerializers.LONG);

	private static final BlockState DEFAULT_STATE = Blocks.POINTED_DRIPSTONE.defaultBlockState()
			.setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN)
			.setValue(PointedDripstoneBlock.THICKNESS, DripstoneThickness.TIP)
			.setValue(PointedDripstoneBlock.WATERLOGGED, Boolean.FALSE);

	public SummonedStalactiteEntity(EntityType<? extends FallingBlockEntity> type, Level level) {
		super(type, level);
	}

	public SummonedStalactiteEntity(Level level, double x, double y, double z, @Nullable Player owner) {
		super(ModEntities.SUMMONED_STALACTITE.get(), level);

		this.blockState = DEFAULT_STATE;
		this.blocksBuilding = true;
		this.setPos(x, y, z);
		this.setDeltaMovement(Vec3.ZERO);
		this.xo = x;
		this.yo = y;
		this.zo = z;
		this.setStartPos(this.blockPosition());

		if (owner != null) {
			this.setOwner(owner);
		}
		if (!level.isClientSide) {
			this.entityData.set(DATA_GLOW_START, level.getGameTime());
		}
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(DATA_OWNER, Optional.empty());
		this.entityData.define(DATA_GLOW_START, 0L);
	}

	@Nullable
	public Player getOwner() {
		Optional<UUID> opt = this.entityData.get(DATA_OWNER);
		if (opt.isPresent() && this.level() != null) {
			return this.level().getPlayerByUUID(opt.get());
		}
		return null;
	}

	public void setOwner(@Nullable Player owner) {
		this.entityData.set(DATA_OWNER, owner == null ? Optional.empty() : Optional.of(owner.getUUID()));
	}

	@Nullable
	public UUID getOwnerUUID() {
		return this.entityData.get(DATA_OWNER).orElse(null);
	}


	public long getGlowStart() {
		return this.entityData.get(DATA_GLOW_START);
	}

	private DamageSource buildDamageSource() {
		return ModDamageTypes.getEntityDamageSource(this.level(), ModDamageTypes.SUMMONED_STALACTITE, this.getOwner());
	}


	@Override
	public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
		if (!this.hurtEntities) {
			return false;
		}
		int i = Mth.ceil(pFallDistance - 1.0F);
		if (i < 0) {
			return false;
		}
		Predicate<Entity> predicate = EntitySelector.NO_CREATIVE_OR_SPECTATOR
				.and(EntitySelector.LIVING_ENTITY_STILL_ALIVE);
		DamageSource damageSource = this.buildDamageSource();
		float f = (float) Math.min(Mth.floor((float) i * this.fallDamagePerDistance), this.fallDamageMax);
		if (f > 0.0F) {
			this.level().getEntities(this, this.getBoundingBox(), predicate)
					.forEach(e -> e.hurt(damageSource, f));
		}
		return false;
	}


	@Override
	public void callOnBrokenAfterFall(Block pBlock, BlockPos pPos) {
		super.callOnBrokenAfterFall(pBlock, pPos);
		if (!this.level().isClientSide) {
			spawnBreakParticles(pPos);
		}
	}

	private void spawnBreakParticles(BlockPos pos) {
		if (!(this.level() instanceof ServerLevel serverLevel)) return;

		BlockState state = this.getBlockState();
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 0.5;
		double z = pos.getZ() + 0.5;

		serverLevel.sendParticles(
				new BlockParticleOption(ParticleTypes.BLOCK, state),
				x, y, z,
				24,
				0.35, 0.35, 0.35,
				0.1
		);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		UUID owner = this.getOwnerUUID();
		if (owner != null) {
			tag.putUUID("Owner", owner);
		}
		tag.putLong("GlowStart", this.getGlowStart());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.hasUUID("Owner")) {
			this.entityData.set(DATA_OWNER, Optional.of(tag.getUUID("Owner")));
		}
		if (tag.contains("GlowStart")) {
			this.entityData.set(DATA_GLOW_START, tag.getLong("GlowStart"));
		}
	}
}