package com.telepathicgrunt.the_bumblezone.client.armor;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.client.rendering.armor.BeeArmorModel;
import com.telepathicgrunt.the_bumblezone.client.rendering.armor.BeeBabyArmorModel;
import com.telepathicgrunt.the_bumblezone.items.BeeArmor;
import com.telepathicgrunt.the_bumblezone.items.BumbleBeeChestplate;
import com.telepathicgrunt.the_bumblezone.items.CarpenterBeeBoots;
import com.telepathicgrunt.the_bumblezone.items.HoneyBeeLeggings;
import com.telepathicgrunt.the_bumblezone.items.StinglessBeeHelmet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentHashMap;

public class BeeArmorModelProvider implements ArmorModelProvider {

    private final ConcurrentHashMap<Integer, BeeArmorModel> cachedModels = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, BeeBabyArmorModel> cachedBabyModels = new ConcurrentHashMap<>();

    @Override
    public Identifier getArmorTexture(ItemStack stack, boolean isBaby) {
        if (stack.getItem() instanceof BeeArmor beeArmor) {
            if (isBaby) {
                return beeArmor.getArmorTextureBaby();
            }
            else {
                return beeArmor.getArmorTexture();
            }
        }

        // Default
        return Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/models/armor/bee_material_layer_1.png");
    }

    @Override
    public  @Nullable HumanoidModel<? super HumanoidRenderState> getModel(ItemStack stack, @Nullable EquipmentSlot equipmentSlot, HumanoidModel<? super HumanoidRenderState> original, boolean isBaby) {
        if (stack.getItem() instanceof BeeArmor beeArmor) {
            int variant = beeArmor.getVariant();
            if (isBaby) {
                BeeBabyArmorModel cachedBabyModel = this.cachedBabyModels.get(variant);
                if (cachedBabyModel == null) {
                    int layerIndex = getLayerIndex(stack, equipmentSlot);
                    if (layerIndex == -1) {
                        return null;
                    }

                    ModelPart layer = null;
                    if (variant == 1) {
                        layer = Minecraft.getInstance().getEntityModels().bakeLayer(BeeBabyArmorModel.VARIANT_1_ARMOR_LAYER_LOCATIONS.get(layerIndex));
                    }
                    else if (variant == 2) {
                        layer = Minecraft.getInstance().getEntityModels().bakeLayer(BeeBabyArmorModel.VARIANT_2_ARMOR_LAYER_LOCATIONS.get(layerIndex));
                    }

                    if (layer == null) {
                        layer = Minecraft.getInstance().getEntityModels().bakeLayer(BeeBabyArmorModel.VARIANT_1_ARMOR_LAYER_LOCATIONS.get(layerIndex));
                    }

                    BeeBabyArmorModel newModel = new BeeBabyArmorModel(layer);
                    this.cachedBabyModels.put(variant, newModel);
                    return newModel;
                }
                return cachedBabyModel;
            }
            else {
                BeeArmorModel cachedModel = this.cachedModels.get(variant);
                if (cachedModel == null) {
                    int layerIndex = getLayerIndex(stack, equipmentSlot);
                    if (layerIndex == -1) {
                        return null;
                    }

                    ModelPart layer = null;
                    if (variant == 1) {
                        layer = Minecraft.getInstance().getEntityModels().bakeLayer(BeeArmorModel.VARIANT_1_ARMOR_LAYER_LOCATIONS.get(layerIndex));
                    }
                    else if (variant == 2) {
                        layer = Minecraft.getInstance().getEntityModels().bakeLayer(BeeArmorModel.VARIANT_2_ARMOR_LAYER_LOCATIONS.get(layerIndex));
                    }

                    if (layer == null) {
                        layer = Minecraft.getInstance().getEntityModels().bakeLayer(BeeArmorModel.VARIANT_1_ARMOR_LAYER_LOCATIONS.get(layerIndex));
                    }

                    BeeArmorModel newModel = new BeeArmorModel(layer);
                    this.cachedModels.put(variant, newModel);
                    return newModel;
                }

                return cachedModel;
            }
        }

        return original;
    }

    private static int getLayerIndex(ItemStack stack, @Nullable EquipmentSlot equipmentSlot) {
        int layerIndex = -1;
        switch (equipmentSlot) {
            case HEAD -> layerIndex = 0;
            case CHEST -> layerIndex = 1;
            case LEGS -> layerIndex = 2;
            case FEET -> layerIndex = 3;
            case null, default -> {
                Item item = stack.getItem();
                switch (item) {
                    case StinglessBeeHelmet _ -> layerIndex = 0;
                    case BumbleBeeChestplate _ -> layerIndex = 1;
                    case HoneyBeeLeggings _ -> layerIndex = 2;
                    case CarpenterBeeBoots _ -> layerIndex = 3;
                    default -> {}
                }
            }
        }
        return layerIndex;
    }
}
