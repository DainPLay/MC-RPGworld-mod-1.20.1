package net.dainplay.rpgworldmod.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.dainplay.rpgworldmod.entity.projectile.ThrownHurricarrot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ThrownHurricarrotRenderer extends EntityRenderer<ThrownHurricarrot> {

    private final ItemRenderer itemRenderer;

    public ThrownHurricarrotRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ThrownHurricarrot entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        boolean targeting = entity.isTargetingFlight();

        float yaw;
        float pitch;
        if (targeting) {
            
            
            
            
            Vec3 delta = entity.getDeltaMovement();
            if (delta.lengthSqr() > 1.0E-6) {
                yaw = (float) (Mth.atan2(delta.x, delta.z) * (180.0 / Math.PI));
                double horiz = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
                pitch = (float) (Mth.atan2(delta.y, horiz) * (180.0 / Math.PI));
            } else {
                yaw = entity.getYRot();
                pitch = entity.getXRot();
            }
        } else {
            
            yaw = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
            pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pitch + 90.0F));

        float spin;
        if (entity.isLatched()) {
            spin = (entity.tickCount + partialTicks) * 4.0F;
        } else {
            float speed;
            if (targeting) {
                
                
                
                speed = 2.5F;
            } else {
                speed = (float) entity.getDeltaMovement().length();
            }
            spin = (entity.tickCount + partialTicks) * speed * 40.0F;
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(-spin));

        poseStack.scale(0.65F, 0.65F, 0.65F);

        ItemStack stack = entity.getPickupItem();
        this.itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownHurricarrot entity) {
        return null;
    }
}