package com.telepathicgrunt.the_bumblezone.client.rendering.stickygrabby;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.entities.nonliving.StickyGrabbyEntity;
import com.telepathicgrunt.the_bumblezone.items.datacomponents.StickyGrabbyData;
import com.telepathicgrunt.the_bumblezone.mixin.client.EntityRendererAccessor;
import com.telepathicgrunt.the_bumblezone.modinit.BzDataComponents;
import me.shedaniel.math.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.Optional;

public class StickyGrabbyRenderer extends EntityRenderer<StickyGrabbyEntity, StickyGrabbyRenderState> {
    public static final Identifier STICKY_GRABBY_LOCATION = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/entity/sticky_grabby.png");
    private static final RenderType STICKY_GRABBY_RENDER_TYPE = RenderTypes.entityCutoutCull(STICKY_GRABBY_LOCATION);

    public StickyGrabbyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public boolean shouldRender(StickyGrabbyEntity entity, Frustum culler, double camX, double camY, double camZ) {
        return super.shouldRender(entity, culler, camX, camY, camZ) && entity.getOwnerEntityUUID().isPresent();
    }

    @Override
    public void submit(StickyGrabbyRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.mulPose(camera.orientation);
        poseStack.translate(0, 0.2f, 0);
        collector.submitCustomGeometry(poseStack, STICKY_GRABBY_RENDER_TYPE, (pose, buffer) -> {
            vertex(buffer, pose, state.lightCoords, 0.0F, 0, 0, 1);
            vertex(buffer, pose, state.lightCoords, 1.0F, 0, 1, 1);
            vertex(buffer, pose, state.lightCoords, 1.0F, 1, 1, 0);
            vertex(buffer, pose, state.lightCoords, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();
        collector.submitCustomGeometry(poseStack, RenderTypes.leash(), (pose, buffer) -> {
            renderLeash(pose.pose(), buffer, state);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void renderLeash(Matrix4f pose, VertexConsumer builder, StickyGrabbyRenderState state)
    {
        float dx = (float)(state.end.x - state.start.x);
        float dy = (float)(state.end.y - state.start.y);
        float dz = (float)(state.end.z - state.start.z);
        float offsetFactor = Mth.invSqrt(dx * dx + dz * dz) * 0.05F / 2.0F;
        float dxOff = dz * offsetFactor;
        float dzOff = dx * offsetFactor;
        pose.translate((float)state.offset.x, (float)state.offset.y, (float)state.offset.z);

        for (int k = 0; k <= 24; k++) {
            addVertexPair(builder, pose, dx, dy, dz, 0.05F, dxOff, dzOff, k, false, state);
        }

        for (int k = 24; k >= 0; k--) {
            addVertexPair(builder, pose, dx, dy, dz, 0.0F, dxOff, dzOff, k, true, state);
        }
    }

    private static void addVertexPair(
            VertexConsumer builder,
            Matrix4fc pose,
            float dx,
            float dy,
            float dz,
            float fudge,
            float dxOff,
            float dzOff,
            int k,
            boolean backwards,
            StickyGrabbyRenderState state
    ) {
        float progress = k / 24.0F;
        int block = (int)Mth.lerp(progress, state.startBlockLight, state.endBlockLight);
        int sky = (int)Mth.lerp(progress, state.startSkyLight, state.endSkyLight);
        int lightCoords = LightCoordsUtil.pack(block, sky);
        float colorModifier = k % 2 == (backwards ? 1 : 0) ? progress * 0.85f : progress;
        float r = 0.8F * ((colorModifier * 0.3f) + 0.7f);
        float g = 0.5F * ((colorModifier * 0.5f) + 0.5f);
        float b = 0.0F * colorModifier;
        float x = dx * progress;
        float y = dy > 0.0F ? dy * progress * progress : dy - dy * (1.0F - progress) * (1.0F - progress);

        float z = dz * progress;
        builder.addVertex(pose, x - dxOff, y + fudge, z + dzOff).setColor(r, g, b, 1.0F).setLight(lightCoords);
        builder.addVertex(pose, x + dxOff, y + 0.05F - fudge, z - dzOff).setColor(r, g, b, 1.0F).setLight(lightCoords);
    }

    private static void vertex(VertexConsumer builder, PoseStack.Pose pose, int lightCoords, float x, int y, int u, int v) {
        builder.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(lightCoords)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public StickyGrabbyRenderState createRenderState() {
        return new StickyGrabbyRenderState();
    }

    @Override
    public void extractRenderState(StickyGrabbyEntity entity, StickyGrabbyRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Optional<EntityReference<LivingEntity>> ownerUUID = entity.getOwnerEntityUUID();
        if (ownerUUID.isPresent()) {
            Entity owner = entity.level().getEntity(ownerUUID.get().getUUID());
            if (owner instanceof Player player) {
                Vec3 attachOffset = new Vec3(0, -0.15, 0);
                BlockPos entityEyePos = BlockPos.containing(entity.getEyePosition(partialTicks));
                BlockPos roperEyePos = BlockPos.containing(player.getEyePosition(partialTicks));
                int startBlockLight = this.getBlockLightLevel(entity, entityEyePos);
                int endBlockLight = ((EntityRendererAccessor)this.entityRenderDispatcher.getRenderer(player)).bumblezone$GetBlockLightLevel(player, roperEyePos);
                int startSkyLight = entity.level().getBrightness(LightLayer.SKY, entityEyePos);
                int endSkyLight = entity.level().getBrightness(LightLayer.SKY, roperEyePos);

                state.offset = attachOffset;
                state.start = entity.getPosition(partialTicks).add(attachOffset);
                float armSwing = player.getAttackAnim(partialTicks);
                float ownerXRot = player.xRotO * ((float)Math.PI / 180);
                double sin = Mth.sin(ownerXRot);
                double cos = Mth.cos(ownerXRot);
                state.end = player.getRopeHoldPosition(partialTicks).yRot((float) (armSwing * 0.01f * sin)).xRot((float) (armSwing * 0.01f * sin));
                state.startBlockLight = startBlockLight;
                state.endBlockLight = endBlockLight;
                state.startSkyLight = startSkyLight;
                state.endSkyLight = endSkyLight;
            }
        }
    }

    @Override
    protected boolean affectedByCulling(StickyGrabbyEntity entity) {
        return false;
    }
}