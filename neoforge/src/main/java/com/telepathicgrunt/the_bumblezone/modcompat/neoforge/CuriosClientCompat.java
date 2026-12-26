package com.telepathicgrunt.the_bumblezone.modcompat.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.telepathicgrunt.the_bumblezone.client.armor.ArmorModelProvider;
import com.telepathicgrunt.the_bumblezone.client.neoforge.NeoforgeArmorProviders;
import com.telepathicgrunt.the_bumblezone.modcompat.ModCompat;
import com.telepathicgrunt.the_bumblezone.modinit.BzItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class CuriosClientCompat implements ModCompat {
    public CuriosClientCompat() {
        ICurioRenderer.register(BzItems.FLOWER_HEADWEAR.get(), FlowerHeadwearCuriosRenderer::new);
    }

    public static class FlowerHeadwearCuriosRenderer implements ICurioRenderer {

        private ArmorModelProvider provider;

        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            S renderState,
            RenderLayerParent<S, M> renderLayerParent,
            EntityRendererProvider.Context context,
            float yRotation,
            float xRotation)
        {
            LivingEntity entity = slotContext.entity();
            if (renderLayerParent.getModel() instanceof HumanoidModel<?> humanoidModel) {
                poseStack.pushPose();
                if (provider == null) {
                    provider = NeoforgeArmorProviders.get(stack.getItem());
                }
                Model<? super HumanoidRenderState> finalModel = provider.getFinalModel(stack, null, (HumanoidModel<? super HumanoidRenderState>) humanoidModel, entity.isBaby());
                if (finalModel != null) {
                    int dyeColor = DyedItemColor.getOrDefault(stack, stack.is(BzItems.FLOWER_HEADWEAR.get()) ? 0xFFE65439 : 0);
                    submitNodeCollector.order(1).submitModel(
                            finalModel,
                            (HumanoidRenderState)renderState,
                            poseStack,
                            RenderTypes.armorCutoutNoCull(provider.getArmorTexture(stack, entity.isBaby())),
                            packedLight,
                            OverlayTexture.NO_OVERLAY,
                            dyeColor,
                            null,
                            renderState.outlineColor,
                            null);
                }
                poseStack.popPose();
            }
        }
    }
}
