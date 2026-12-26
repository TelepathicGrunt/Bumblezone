package com.telepathicgrunt.the_bumblezone.modcompat.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.client.armor.ArmorModelProvider;
import com.telepathicgrunt.the_bumblezone.client.armor.FlowerHeadwearModelProvider;
import com.telepathicgrunt.the_bumblezone.client.neoforge.NeoforgeArmorProviders;
import com.telepathicgrunt.the_bumblezone.client.rendering.armor.FlowerHeadwearModel;
import com.telepathicgrunt.the_bumblezone.modcompat.ModCompat;
import com.telepathicgrunt.the_bumblezone.modinit.BzItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class CuriosClientCompat implements ModCompat {
    public CuriosClientCompat() {
        CuriosRendererRegistry.register(BzItems.FLOWER_HEADWEAR.get(), FlowerHeadwearCuriosRenderer::new);
    }

    public static class FlowerHeadwearCuriosRenderer implements ICurioRenderer {

        private ArmorModelProvider provider;

        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack poseStack,
                RenderLayerParent<T, M> renderLayerParent,
                MultiBufferSource renderTypeBuffer,
                int light,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch)
        {
            LivingEntity entity = slotContext.entity();
            if (renderLayerParent.getModel() instanceof HumanoidModel<?> humanoidModel) {
                poseStack.pushPose();
                if (provider == null) {
                    provider = NeoforgeArmorProviders.get(stack.getItem());
                }
                provider.getFinalModel(entity, stack, null, humanoidModel)
                        .renderToBuffer(
                                poseStack,
                                renderTypeBuffer.getBuffer(RenderType.armorCutoutNoCull(provider.getArmorTexture(entity, stack, null, null))),
                                light,
                                OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }
        }
    }
}
