package com.telepathicgrunt.the_bumblezone.client.rendering.armor;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.List;

public class BeeBabyArmorModel extends HumanoidModel<HumanoidRenderState> {

    public static final List<ModelLayerLocation> VARIANT_1_ARMOR_LAYER_LOCATIONS = Arrays.asList(
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_1"), "baby_helmet"),
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_1"), "baby_chestplate"),
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_1"), "baby_leggings"),
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_1"), "baby_boots")
    );
    public static final List<ModelLayerLocation> VARIANT_2_ARMOR_LAYER_LOCATIONS = Arrays.asList(
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_2"), "baby_helmet"),
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_2"), "baby_chestplate"),
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_2"), "baby_leggings"),
        new ModelLayerLocation(Identifier.fromNamespaceAndPath(Bumblezone.MODID, "bee_baby_armor_2"), "baby_boots")
    );

    public final ModelPart leftWing;
    public final ModelPart rightWing;
    public final ModelPart leftPollen;
    public final ModelPart rightPollen;
    public final ModelPart trueRightLeg;
    public final ModelPart trueLeftLeg;
    public final ModelPart footRight;
    public final ModelPart footLeft;

    public BeeBabyArmorModel(ModelPart part) {
        super(part);
        this.leftWing = part.getChild("body").getChild("left_wing");
        this.rightWing = part.getChild("body").getChild("right_wing");
        this.leftPollen = part.getChild("left_leg").getChild("true_left_leg").getChild("pollen_left");
        this.rightPollen = part.getChild("right_leg").getChild("true_right_leg").getChild("pollen_right");
        this.trueLeftLeg = part.getChild("left_leg").getChild("true_left_leg");
        this.trueRightLeg = part.getChild("right_leg").getChild("true_right_leg");
        this.footRight = part.getChild("right_leg").getChild("right_foot");
        this.footLeft = part.getChild("left_leg").getChild("left_foot");
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        if(state instanceof HumanoidRenderStateInterface itf) {
            if (itf.theBumblezone$isChestplateFlying()) {
                float currentProg = Mth.abs(Mth.sin(state.ageInTicks));
                if (itf.theBumblezone$getChestplateVariant() == 1) {
                    leftWing.yRot = 0.35f;
                    rightWing.yRot = -0.35f;
                }
                else {
                    leftWing.yRot = 0.75f;
                    rightWing.yRot = -0.75f;

                    leftWing.zRot = 0.1f;
                    rightWing.zRot = -0.1f;
                }
                leftWing.xRot = Mth.lerp(currentProg, -0.5f, 1.5f);
                rightWing.xRot = Mth.lerp(currentProg, -0.5f, 1.5f);
            }
            else {
                leftWing.yRot = 0f;
                rightWing.yRot = 0f;

                leftWing.xRot = 0f;
                rightWing.xRot = 0f;

                if (itf.theBumblezone$getChestplateVariant() == 2) {
                    leftWing.zRot = -0.6134f;
                    rightWing.zRot = 0.6134f;
                }
            }

            if (itf.theBumblezone$isLeggingsPollinated()) {
                leftPollen.visible = true;
                rightPollen.visible = true;
            } else {
                leftPollen.visible = false;
                rightPollen.visible = false;
            }
        }
    }

    public static void setupBlankBodyDefaults(PartDefinition root) {
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        head.addOrReplaceChild("hat", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));

        PartDefinition leftWing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        PartDefinition rightWing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));

        leftWing.addOrReplaceChild("left_wing_parts", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        rightWing.addOrReplaceChild("right_wing_parts", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));

        PartDefinition right_leg_main = root.addOrReplaceChild("right_leg", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        PartDefinition right_leg = right_leg_main.addOrReplaceChild("true_right_leg", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        right_leg.addOrReplaceChild("pollen_right", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        right_leg_main.addOrReplaceChild("right_foot",  CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));

        PartDefinition left_leg_main = root.addOrReplaceChild("left_leg", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        PartDefinition left_leg = left_leg_main.addOrReplaceChild("true_left_leg", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        left_leg.addOrReplaceChild("pollen_left", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
        left_leg_main.addOrReplaceChild("left_foot", CubeListBuilder.create().addBox(0, 0, 0, 0, 0, 0, new CubeDeformation(0)), PartPose.offset(0, 0, 0));
    }

    public static LayerDefinition createVariant1Head() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -9.0F, -6.0F, 10.0F, 9.0F, 12.0F, new CubeDeformation(-1F)),
                PartPose.offset(0.0F, 16F, 0.0F));

        PartDefinition left_antenna = head.addOrReplaceChild("left_antenna", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 0.5F));

        left_antenna.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                    .texOffs(28, 21).addBox(2.0F, -12.5F, 1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        left_antenna.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                    .texOffs(4, 21).addBox(2.0F, -12.0F, 6.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(16, 21).addBox(1.5F, -14.0F, 6.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, 0.0F));

        PartDefinition right_antenna = head.addOrReplaceChild("right_antenna", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 0.5F));

        right_antenna.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                    .texOffs(24, 21).addBox(-3.0F, -12.5F, 1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        right_antenna.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                    .texOffs(0, 21).addBox(-3.0F, -12.0F, 6.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(8, 21).addBox(-3.5F, -14.0F, 6.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, 0.0F));


        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant1Chestplate() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                    .texOffs(12, 41).addBox(-3.5F, 16.0F, -1.5F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.05F, 0F, 0.5F))
                    .texOffs(12, 37).addBox(-2.5F, 15.0F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.05F, 0F, 0.5F)),
                PartPose.offset(0.5F, 0F, 0.0F));

        body.addOrReplaceChild("stinger_r1", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 9.5F, -9.25F, 1.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 7.0F, -3.0F, 1.0908F, 0.0F, 0.0F));

        PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(1.1582F, 16.6889F, 2F));

        left_wing.addOrReplaceChild("left_wing_parts", CubeListBuilder.create()
                .texOffs(37, 2).addBox(-0.6633F, -7.8087F, 2.4872F, 0.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(35, 4).addBox(-0.6633F, -7.7985F, 1.1607F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(35, 2).addBox(-0.6383F, -6.8087F, 1.1607F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(34, 4).addBox(-0.6633F, -7.1352F, 0.4974F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(33, 2).addBox(-0.6633F, -6.8087F, -0.1658F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(36, 1).addBox(-0.6633F, -5.1454F, 1.824F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(35, 0).addBox(-0.6633F, -4.4821F, 1.1607F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(33, -2).addBox(-0.6633F, -3.8189F, -0.1658F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-0.6633F, -5.4821F, -0.8291F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5536F, -1.1773F, -1.625F, -0.8013F, 0.9461F, 1.5729F));

        PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-2.1582F, 17.3522F, 2F));

        right_wing.addOrReplaceChild("right_wing_parts", CubeListBuilder.create()
                .texOffs(37, 2).mirror().addBox(0.6633F, -7.8087F, 2.4872F, 0.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(35, 4).mirror().addBox(0.6633F, -7.7985F, 1.1607F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(35, 2).mirror().addBox(0.6383F, -6.8087F, 1.1607F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(34, 4).mirror().addBox(0.6633F, -7.1352F, 0.4974F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(33, 2).mirror().addBox(0.6633F, -6.8087F, -0.1658F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(35, 0).mirror().addBox(0.6633F, -5.1454F, 1.824F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(36, 1).mirror().addBox(0.6633F, -4.4821F, 1.1607F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(33, -2).mirror().addBox(0.6633F, -3.8189F, -0.1658F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(32, 0).mirror().addBox(0.6633F, -5.4821F, -0.8291F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.5536F, -1.8406F, -1.625F, -0.8013F, -0.9461F, -1.5729F));

        root.addOrReplaceChild("armorRightArm", CubeListBuilder.create(), PartPose.offset(0, 0, 0));

        root.addOrReplaceChild("armorLeftArm", CubeListBuilder.create(), PartPose.offset(0, 0, 0));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant1Leggings() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        root.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, -7.0F, -1.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0F, -0.05F, -0.05F)), PartPose.offset(0F, 25.1F, -0.5F));

        PartDefinition right_leg_main = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1F, 20.0F, 0.5F));
        right_leg_main.addOrReplaceChild("true_right_leg", CubeListBuilder.create().texOffs(18, 25).addBox(-1.5F, 0.0F, -2F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        right_leg_main.addOrReplaceChild("pollen_right", CubeListBuilder.create().texOffs(0, 30).addBox(-1.75F, 0.02F, -1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_leg_main = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1F, 20.0F, 0.5F));
        left_leg_main.addOrReplaceChild("true_left_leg", CubeListBuilder.create().texOffs(18, 31).addBox(-1.5F, 0.0F, -2F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        left_leg_main.addOrReplaceChild("pollen_left", CubeListBuilder.create().texOffs(6, 30).addBox(0.75F, 0.02F, -1.5F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant1Boots() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        PartDefinition right_leg_main = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1F, 20.0F, -0.5F));
        right_leg_main.addOrReplaceChild("right_foot", CubeListBuilder.create()
                    .texOffs(0, 38).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.15F))
                    .texOffs(0, 34).addBox(-0.5F, 1.75F, -2.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)),
                PartPose.offset(-0.25F, 0.0F, 1.0F));

        PartDefinition left_leg_main = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1F, 20.0F, -0.5F));
        left_leg_main.addOrReplaceChild("left_foot", CubeListBuilder.create()
                    .texOffs(0, 43).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.15F))
                    .texOffs(5, 34).addBox(-0.5F, 1.75F, -2.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.15F)),
                PartPose.offset(0.25F, 0.0F, 1.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant2Head() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-5.0F, -9.0F, -6.0F, 10.0F, 4.0F, 12.0F, new CubeDeformation(-1F, 0F, -1F)),
                PartPose.offset(0.0F, 16F, 0.0F));

        PartDefinition antennas = head.addOrReplaceChild("antennas", CubeListBuilder.create(), PartPose.offset(0.0F, -3F, 4.0F));

        PartDefinition right_antenna = antennas.addOrReplaceChild("right_antenna", CubeListBuilder.create(), PartPose.offset(0.5F, 0.0F, 0.0F));

        right_antenna.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                    .texOffs(4, 21).addBox(-3.0F, -12.0F, 6.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(16, 21).addBox(-3.5F, -14.0F, 6.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.6144F, 0.0F, 0.0F));

        right_antenna.addOrReplaceChild("cube_r2", CubeListBuilder.create()
                    .texOffs(28, 21).addBox(-3.0F, -12.5F, 1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1345F, 0.0F, 0.0F));

        PartDefinition left_antenna = antennas.addOrReplaceChild("left_antenna", CubeListBuilder.create(), PartPose.offset(-0.5F, 0.0F, 0.0F));

        left_antenna.addOrReplaceChild("cube_r3", CubeListBuilder.create()
                    .texOffs(0, 21).addBox(2.0F, -12.0F, 6.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                    .texOffs(8, 21).addBox(1.5F, -14.0F, 6.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.6144F, 0.0F, 0.0F));

        left_antenna.addOrReplaceChild("cube_r4", CubeListBuilder.create()
                    .texOffs(24, 21).addBox(2.0F, -12.5F, 1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1345F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant2Chestplate() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(12, 37).addBox(-3.0F, 7.0F, -1.5F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.05F, 0F, 0.5F)), PartPose.offset(0.0F, 8F, 0.0F));

        body.addOrReplaceChild("stinger_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 1.5F, 0.75F, 1.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 1.5708F, 0.0F, 0.0F));

        PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offsetAndRotation(1.3893F, 8.2109F, 1.95F, -0.3523F, -0.0283F, -0.6134F));

        left_wing.addOrReplaceChild("left_wing_parts", CubeListBuilder.create()
                .texOffs(35, 23).addBox(-0.6633F, -7.8087F, 2.4872F, 0.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(38, 24).addBox(-0.6633F, -6.8087F, 1.1607F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(37, 19).addBox(-0.6633F, -7.7985F, 1.1607F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(37, 20).addBox(-0.6883F, -7.1352F, 0.4974F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(37, 20).addBox(-0.6633F, -4.4821F, 1.1607F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(37, 20).addBox(-0.6383F, -5.1454F, 1.824F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(35, 24).addBox(-0.6633F, -6.8087F, -0.1658F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(32, 21).addBox(-0.6633F, -3.8189F, -0.1658F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(32, 24).addBox(-0.6633F, -5.4821F, -0.8291F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8867F, -1.9609F, -1.9228F, -0.9071F, 0.8312F, 1.7963F));

        PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.3893F, 8.2109F, 1.95F, -0.3523F, 0.0283F, 0.6134F));

        right_wing.addOrReplaceChild("right_wing_parts", CubeListBuilder.create()
                .texOffs(35, 23).mirror().addBox(0.6633F, -7.8087F, 2.4872F, 0.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(38, 24).mirror().addBox(0.6633F, -6.8087F, 1.1607F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(37, 19).mirror().addBox(0.6633F, -7.7985F, 1.1607F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(37, 20).mirror().addBox(0.6883F, -7.1352F, 0.4974F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(37, 20).mirror().addBox(0.6633F, -4.4821F, 1.1607F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(37, 20).mirror().addBox(0.6383F, -5.1454F, 1.824F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(35, 24).mirror().addBox(0.6633F, -6.8087F, -0.1658F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(32, 21).mirror().addBox(0.6633F, -3.8189F, -0.1658F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(32, 24).mirror().addBox(0.6633F, -5.4821F, -0.8291F, 0.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.8867F, -1.9609F, -1.9228F, -0.9071F, -0.8312F, -1.7963F));

        root.addOrReplaceChild("armorRightArm", CubeListBuilder.create(), PartPose.offset(0, 0, 0));

        root.addOrReplaceChild("armorLeftArm", CubeListBuilder.create(), PartPose.offset(0, 0, 0));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant2Leggings() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        root.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, -7.0F, -1.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0.0F, -0.05F, -0.05F)), PartPose.offset(0.0F, 25.1F, -0.5F));

        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-0.75F, 20.0F, 0F));
        right_leg.addOrReplaceChild("true_right_leg", CubeListBuilder.create().texOffs(18, 31).addBox(-1.75F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        right_leg.addOrReplaceChild("pollen_right", CubeListBuilder.create().texOffs(0, 34).addBox(-2F, 0.02F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1F, 20.0F, 0F));
        left_leg.addOrReplaceChild("true_left_leg", CubeListBuilder.create().texOffs(18, 25).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        left_leg.addOrReplaceChild("pollen_left", CubeListBuilder.create().texOffs(0, 30).addBox(0.75F, 0.02F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createVariant2Boots() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        setupBlankBodyDefaults(root);

        PartDefinition right_leg_main = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1F, 20.0F, -0.5F));
        right_leg_main.addOrReplaceChild("right_foot", CubeListBuilder.create()
                        .texOffs(0, 43).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.2F)),
                PartPose.offset(-0.25F, 0.0F, 1.0F));

        PartDefinition left_leg_main = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1F, 20.0F, -0.5F));
        left_leg_main.addOrReplaceChild("left_foot", CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-1.5F, 2.0F, -2.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.2F)),
                PartPose.offset(0.25F, 0.0F, 1.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
