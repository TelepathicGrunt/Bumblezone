package com.telepathicgrunt.the_bumblezone.client.armor;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.client.rendering.armor.FlowerHeadwearModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FlowerHeadwearModelProvider implements ArmorModelProvider {
    private FlowerHeadwearModel cachedModel;
    private FlowerHeadwearModel cachedBabyModel;

    private static final Identifier ARMOR_TEXTURE = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/models/armor/flower_headwear_layer.png");

    @Override
    public Identifier getArmorTexture(ItemStack stack, boolean isBaby) {
        return ARMOR_TEXTURE;
    }

    @Override
    public @NotNull HumanoidModel<? super HumanoidRenderState> getModel(ItemStack stack, @Nullable EquipmentSlot equipmentSlot, HumanoidModel<? super HumanoidRenderState> original, boolean isBaby) {
        if (isBaby) {
            if (this.cachedBabyModel == null) {
                ModelLayerLocation layerLocation = FlowerHeadwearModel.FLOWER_HEADWEAR_BABY_LAYER_LOCATION;
                ModelPart layer = Minecraft.getInstance().getEntityModels().bakeLayer(layerLocation);
                this.cachedBabyModel = new FlowerHeadwearModel(layer);
            }
            return this.cachedBabyModel;
        }

        if (this.cachedModel == null) {
            ModelLayerLocation layerLocation = FlowerHeadwearModel.FLOWER_HEADWEAR_LAYER_LOCATION;
            ModelPart layer = Minecraft.getInstance().getEntityModels().bakeLayer(layerLocation);
            this.cachedModel = new FlowerHeadwearModel(layer);
        }
        return this.cachedModel;
    }
}
