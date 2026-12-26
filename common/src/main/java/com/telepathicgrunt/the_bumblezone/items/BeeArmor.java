package com.telepathicgrunt.the_bumblezone.items;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.modcompat.BackpackedCompat;
import com.telepathicgrunt.the_bumblezone.modcompat.ModChecker;
import com.telepathicgrunt.the_bumblezone.modcompat.ModCompat;
import com.telepathicgrunt.the_bumblezone.modinit.BzTags;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public abstract class BeeArmor extends BzArmor {
    private final int variant;
    private final boolean transTexture;
    private final Identifier armorTexture;
    private final Identifier armorTextureBaby;
    private final Identifier armorTextureTrans;
    private final Identifier armorTextureTransBaby;

    public BeeArmor(Properties properties, int variant, boolean transTexture) {
        super(properties);
        this.variant = variant;
        this.transTexture = transTexture;
        armorTexture = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/models/armor/bee_material_layer_" + variant + ".png");
        armorTextureBaby = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/models/armor/bee_baby_material_layer_" + variant + ".png");
        armorTextureTrans = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/models/armor/trans_bee_material_layer_" + variant + ".png");
        armorTextureTransBaby = Identifier.fromNamespaceAndPath(Bumblezone.MODID, "textures/models/armor/trans_bee_baby_material_layer_" + variant + ".png");
    }

    public boolean hasTransTexture() {
        return transTexture;
    }

    public int getVariant() {
        return variant;
    }

    public Identifier getArmorTexture() {
        return hasTransTexture() ? armorTextureTrans : armorTexture;
    }

    public Identifier getArmorTextureBaby() {
        return hasTransTexture() ? armorTextureTransBaby : armorTextureBaby;
    }

    public static int getBeeThemedWearablesCount(Entity entity) {
        int beeWearablesCount = 0;
        if (entity instanceof LivingEntity livingEntity) {
            for (EquipmentSlot equipmentSlot : EquipmentSlotGroup.ARMOR) {
                if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    ItemStack armor = livingEntity.getItemBySlot(equipmentSlot);
                    if (armor.is(BzTags.BZ_ARMOR_ABILITY_ENHANCING_WEARABLES)) {
                        if (isAllowedBeeArmorBoosting(armor)) {
                            beeWearablesCount++;
                        }
                    }
                }
            }
        }
        for (ModCompat compat : ModChecker.CUSTOM_EQUIPMENT_SLOTS_COMPATS) {
            beeWearablesCount += compat.getNumberOfMatchingEquippedItemsInCustomSlots(entity, (itemStack) -> {
                if (itemStack.is(BzTags.BZ_ARMOR_ABILITY_ENHANCING_WEARABLES)) {
                    if (ModChecker.backpackedPresent) {
                        return BackpackedCompat.isBackpackedHoneyThemedOrOtherItem(itemStack);
                    }
                    else {
                        return true;
                    }
                }
                return false;
            });
        }
        return beeWearablesCount;
    }

    private static boolean isAllowedBeeArmorBoosting(ItemStack armor) {
        for (ModCompat compat : ModChecker.BEE_WEARABLES_BOOSTING_COMPATS) {
            if (compat.isItemExplicitlyDisallowedFromBeeWearablesBoosting(armor)) {
                return false;
            }
        }
        return true;
    }
}