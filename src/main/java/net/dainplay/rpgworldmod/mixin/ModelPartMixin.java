package net.dainplay.rpgworldmod.mixin;

import net.dainplay.rpgworldmod.util.BindPoseAccessor;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin implements BindPoseAccessor {

	@Unique
	private float[] rpgworldmod$bindPose;

	@Override
	public void rpgworldmod$captureBindPose() {
		ModelPart self = (ModelPart) (Object) this;
		this.rpgworldmod$bindPose = new float[]{
				self.x, self.y, self.z,
				self.xRot, self.yRot, self.zRot,
				self.visible ? 1f : 0f
		};
		for (ModelPart child : self.children.values()) {
			((BindPoseAccessor) (Object) child).rpgworldmod$captureBindPose();
		}
	}

	@Override
	public void rpgworldmod$resetToBindPose() {
		if (this.rpgworldmod$bindPose == null) return;
		ModelPart self = (ModelPart) (Object) this;
		self.x = this.rpgworldmod$bindPose[0];
		self.y = this.rpgworldmod$bindPose[1];
		self.z = this.rpgworldmod$bindPose[2];
		self.xRot = this.rpgworldmod$bindPose[3];
		self.yRot = this.rpgworldmod$bindPose[4];
		self.zRot = this.rpgworldmod$bindPose[5];
		self.visible = this.rpgworldmod$bindPose[6] > 0.5f;
		for (ModelPart child : self.children.values()) {
			((BindPoseAccessor) (Object) child).rpgworldmod$resetToBindPose();
		}
	}
}