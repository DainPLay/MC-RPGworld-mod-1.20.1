package net.dainplay.rpgworldmod.entity.client.model;

import net.minecraft.world.phys.Vec3;

public class PebbleMergeRenderContext {

	public Vec3 offsetLocalModel;
	public float deltaYawRad;
	public PebblePartPositions targetPositions;
	public int slot;


	public Vec3[] gemStartPositionsLocal;

	public boolean isSpawning() {
		return gemStartPositionsLocal != null;
	}
}