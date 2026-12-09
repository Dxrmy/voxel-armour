package dev.compat.voxelarmor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.compat.voxelarmor.mixin.ModelPartAccessor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public final class ArmorRenderContext {
    public static final ThreadLocal<EquipmentSlot> CURRENT_SLOT = new ThreadLocal<>();
    public static final ThreadLocal<ArmorRenderContext.SubmitInfo> PENDING_SUBMIT = new ThreadLocal<>();
    public static final Map<Submit<?>, ArmorRenderContext.SubmitInfo> SUBMITS = Collections.synchronizedMap(new WeakHashMap<>());
    public static final ThreadLocal<ArmorRenderContext.ActiveRender> ACTIVE = new ThreadLocal<>();
    public static final ThreadLocal<ArmorRenderContext.ActiveAnimalRender> ACTIVE_ANIMAL = new ThreadLocal<>();
    private static Field emfVanillaNameField;
    private static boolean emfVanillaFieldChecked = false;

    private ArmorRenderContext() {
    }

    private static String getEmfVanillaName(ModelPart var0) {
        if (!var0.getClass().getName().equals("traben.entity_model_features.models.parts.EMFModelPartVanilla")) {
            return null;
        }

        if (!emfVanillaFieldChecked) {
            emfVanillaFieldChecked = true;

            try {
                Field var1 = var0.getClass().getDeclaredField("name");
                var1.setAccessible(true);
                emfVanillaNameField = var1;
            } catch (Throwable var2) {
            }
        }

        if (emfVanillaNameField != null) {
            try {
                return (String)emfVanillaNameField.get(var0);
            } catch (Throwable var3) {
            }
        }

        return null;
    }

    public static boolean tryRenderPart(ModelPart var0, PoseStack var1, VertexConsumer var2, int var3, int var4, int var5) {
        if (ShadowPassHelper.isShadowPass()) {
            return false;
        }
        ArmorRenderContext.ActiveRender var6 = ACTIVE.get();
        if (var6 != null && var0.visible) {
            ArmorRenderContext.SubmitInfo var7 = var6.info();
            EquipmentSlot var8 = var7.slot();
            VoxelArmorConfig var9 = VoxelArmorConfig.get();
            HumanoidModel var10 = var6.model();
            VoxelArmorCache.ArmorMeshes var11 = var6.meshes();
            boolean var12 = var7.isLeggings();
            boolean var13 = var7.isBaby();
            String var14 = getEmfVanillaName(var0);
            VoxelMesh var15 = null;
            float var16 = 1.0F;
            float var17 = 1.0F;
            float var18 = 1.0F;
            float var19 = 0.0F;
            float var20 = 0.0F;
            float var21 = 0.0F;
            float var22 = 0.0F;
            float var23 = 0.0F;
            if (var0 != var10.head && !"head".equals(var14)) {
                if (var0 != var10.body && !"body".equals(var14)) {
                    if (var0 != var10.rightArm && !"right_arm".equals(var14)) {
                        if (var0 != var10.leftArm && !"left_arm".equals(var14)) {
                            if (var0 != var10.rightLeg && !"right_leg".equals(var14)) {
                                if (var0 == var10.leftLeg || "left_leg".equals(var14)) {
                                    if (!var7.leftLegVis() || var8 != null && var8 != EquipmentSlot.LEGS && var8 != EquipmentSlot.FEET) {
                                        return true;
                                    }

                                    if (var12 ? var9.enableLeggings : var9.enableBoots) {
                                        var15 = var11.leftLeg;
                                        var16 = var13 ? var9.babyMobScaleX : (var12 ? var9.legsScaleX : var9.bootsScaleX);
                                        var17 = var13 ? var9.babyMobScaleY : (var12 ? var9.legsScaleY : var9.bootsScaleY);
                                        var18 = var13 ? var9.babyMobScaleZ : (var12 ? var9.legsScaleZ : var9.bootsScaleZ);
                                        var19 = var13 ? -0.5F : 0.0F;
                                        var20 = var13 ? 1.8F : 6.0F;
                                        var21 = var13 ? var9.babyMobOffsetX : (var12 ? var9.legsOffsetX : var9.bootsOffsetX);
                                        var22 = var13 ? var9.babyMobOffsetY : (var12 ? var9.legsOffsetY : var9.bootsOffsetY);
                                        var23 = var13 ? var9.babyMobOffsetZ : (var12 ? var9.legsOffsetZ : var9.bootsOffsetZ);
                                    }
                                }
                            } else {
                                if (!var7.rightLegVis() || var8 != null && var8 != EquipmentSlot.LEGS && var8 != EquipmentSlot.FEET) {
                                    return true;
                                }

                                if (var12 ? var9.enableLeggings : var9.enableBoots) {
                                    var15 = var11.rightLeg;
                                    var16 = var13 ? var9.babyMobScaleX : (var12 ? var9.legsScaleX : var9.bootsScaleX);
                                    var17 = var13 ? var9.babyMobScaleY : (var12 ? var9.legsScaleY : var9.bootsScaleY);
                                    var18 = var13 ? var9.babyMobScaleZ : (var12 ? var9.legsScaleZ : var9.bootsScaleZ);
                                    var19 = var13 ? -0.5F : 0.0F;
                                    var20 = var13 ? 1.8F : 6.0F;
                                    var21 = var13 ? var9.babyMobOffsetX : (var12 ? var9.legsOffsetX : var9.bootsOffsetX);
                                    var22 = var13 ? var9.babyMobOffsetY : (var12 ? var9.legsOffsetY : var9.bootsOffsetY);
                                    var23 = var13 ? var9.babyMobOffsetZ : (var12 ? var9.legsOffsetZ : var9.bootsOffsetZ);
                                }
                            }
                        } else {
                            if (!var7.leftArmVis() || var8 != null && var8 != EquipmentSlot.CHEST) {
                                return true;
                            }

                            if (var12 ? var9.enableLeggings : var9.enableChestplate) {
                                var15 = var11.leftArm;
                                var16 = var13 ? var9.babyMobScaleX : (var12 ? var9.legsScaleX : var9.chestScaleX);
                                var17 = var13 ? var9.babyMobScaleY : (var12 ? var9.legsScaleY : var9.chestScaleY);
                                var18 = var13 ? var9.babyMobScaleZ : (var12 ? var9.legsScaleZ : var9.chestScaleZ);
                                var19 = var13 ? 0.0F : 1.0F;
                                var20 = var13 ? 2.5F : 4.0F;
                                var21 = var13 ? var9.babyMobOffsetX : (var12 ? var9.legsOffsetX : var9.chestOffsetX);
                                var22 = var13 ? var9.babyMobOffsetY : (var12 ? var9.legsOffsetY : var9.chestOffsetY);
                                var23 = var13 ? var9.babyMobOffsetZ : (var12 ? var9.legsOffsetZ : var9.chestOffsetZ);
                            }
                        }
                    } else {
                        if (!var7.rightArmVis() || var8 != null && var8 != EquipmentSlot.CHEST) {
                            return true;
                        }

                        if (var12 ? var9.enableLeggings : var9.enableChestplate) {
                            var15 = var11.rightArm;
                            var16 = var13 ? var9.babyMobScaleX : (var12 ? var9.legsScaleX : var9.chestScaleX);
                            var17 = var13 ? var9.babyMobScaleY : (var12 ? var9.legsScaleY : var9.chestScaleY);
                            var18 = var13 ? var9.babyMobScaleZ : (var12 ? var9.legsScaleZ : var9.chestScaleZ);
                            var19 = var13 ? 0.0F : -1.0F;
                            var20 = var13 ? 2.5F : 4.0F;
                            var21 = var13 ? var9.babyMobOffsetX : (var12 ? var9.legsOffsetX : var9.chestOffsetX);
                            var22 = var13 ? var9.babyMobOffsetY : (var12 ? var9.legsOffsetY : var9.chestOffsetY);
                            var23 = var13 ? var9.babyMobOffsetZ : (var12 ? var9.legsOffsetZ : var9.chestOffsetZ);
                        }
                    }
                } else {
                    if (!var7.bodyVis() || var8 != null && var8 != EquipmentSlot.CHEST && var8 != EquipmentSlot.LEGS) {
                        return true;
                    }

                    if (var12 ? var9.enableLeggings : var9.enableChestplate) {
                        var15 = var11.body;
                        var16 = var13 ? var9.babyMobScaleX : (var12 ? var9.legsScaleX : var9.chestScaleX);
                        var17 = var13 ? var9.babyMobScaleY : (var12 ? var9.legsScaleY : var9.chestScaleY);
                        var18 = var13 ? var9.babyMobScaleZ : (var12 ? var9.legsScaleZ : var9.chestScaleZ);
                        var20 = var13 ? -0.5F : 6.0F;
                        var21 = var13 ? var9.babyMobOffsetX : (var12 ? var9.legsOffsetX : var9.chestOffsetX);
                        var22 = var13 ? var9.babyMobOffsetY : (var12 ? var9.legsOffsetY : var9.chestOffsetY);
                        var23 = var13 ? var9.babyMobOffsetZ : (var12 ? var9.legsOffsetZ : var9.chestOffsetZ);
                    }
                }
            } else {
                if (!var7.headVis() || var8 != null && var8 != EquipmentSlot.HEAD) {
                    return true;
                }

                if (!var12 && var9.enableHelmet) {
                    var15 = var11.head;
                    var16 = var13 ? var9.babyMobScaleX : var9.headScaleX;
                    var17 = var13 ? var9.babyMobScaleY : var9.headScaleY;
                    var18 = var13 ? var9.babyMobScaleZ : var9.headScaleZ;
                    var20 = var13 ? -3.0F : -4.0F;
                    var21 = var13 ? var9.babyMobOffsetX : var9.headOffsetX;
                    var22 = var13 ? var9.babyMobOffsetY : var9.headOffsetY;
                    var23 = var13 ? var9.babyMobOffsetZ : var9.headOffsetZ;
                }
            }

            if (var15 != null) {
                var1.pushPose();
                var0.translateAndRotate(var1);
                VoxelArmorCache.renderBoneMesh(var15, var0, var1.last(), var2, var3, var4, var5, var16, var17, var18, var19, var20, var21, var22, var23);
                if (var15 == var11.head && var11.headHat != null && var9.enableOuterLayer) {
                    VoxelArmorCache.renderBoneMesh(
                        var11.headHat,
                        var0,
                        var1.last(),
                        var2,
                        var3,
                        var4,
                        var5,
                        var16 * var9.outerScaleX,
                        var17 * var9.outerScaleY,
                        var18 * var9.outerScaleZ,
                        var19,
                        var20,
                        var21 + var9.outerOffsetX,
                        var22 + var9.outerOffsetY,
                        var23 + var9.outerOffsetZ
                    );
                }

                var1.popPose();
                return true;
            } else {
                return false;
            }
        } else {
            ArmorRenderContext.ActiveAnimalRender animal = ACTIVE_ANIMAL.get();
            if (animal != null && var0.visible) {
                return tryRenderAnimalPart(var0, animal, var1, var2, var3, var4, var5);
            }
            return false;
        }
    }

    private static boolean tryRenderAnimalPart(
        ModelPart part,
        ArmorRenderContext.ActiveAnimalRender animal,
        PoseStack poseStack,
        VertexConsumer vc,
        int light,
        int overlay,
        int color
    ) {
        ModelPartAccessor accessor = (ModelPartAccessor)(Object)part;
        List<ModelPart.Cube> cubes = accessor.voxelArmor$getCubes();
        Map<String, ModelPart> children = accessor.voxelArmor$getChildren();
        if (cubes.isEmpty() && children.isEmpty()) {
            return true;
        }

        poseStack.pushPose();
        part.translateAndRotate(poseStack);

        if (!part.skipDraw && !cubes.isEmpty()) {
            PoseStack.Pose pose = poseStack.last();
            for (ModelPart.Cube cube : cubes) {
                VoxelMesh.CubeMeshResult res = VoxelArmorCache.getOrBuildAnimalCube(animal.texture(), cube, animal.isSaddle());
                if (res.passthrough()) {
                    cube.compile(pose, vc, light, overlay, color);
                } else if (res.mesh() != null && !res.mesh().isEmpty()) {
                    res.mesh().render(poseStack, vc, light, overlay, color);
                }
            }
        }

        if (!children.isEmpty()) {
            for (ModelPart child : children.values()) {
                child.render(poseStack, vc, light, overlay, color);
            }
        }

        poseStack.popPose();
        return true;
    }

    public record ActiveRender(HumanoidModel<?> model, VoxelArmorCache.ArmorMeshes meshes, ArmorRenderContext.SubmitInfo info) {
    }

    public record ActiveAnimalRender(Identifier texture, boolean isSaddle) {
    }

    public record SubmitInfo(
        Identifier texture,
        boolean isLeggings,
        boolean isBaby,
        EquipmentSlot slot,
        boolean headVis,
        boolean bodyVis,
        boolean rightArmVis,
        boolean leftArmVis,
        boolean rightLegVis,
        boolean leftLegVis,
        boolean isAnimal,
        boolean isSaddle
    ) {
        public static SubmitInfo forHumanoid(
            Identifier texture,
            boolean isLeggings,
            boolean isBaby,
            EquipmentSlot slot,
            boolean headVis,
            boolean bodyVis,
            boolean rightArmVis,
            boolean leftArmVis,
            boolean rightLegVis,
            boolean leftLegVis
        ) {
            return new SubmitInfo(
                texture, isLeggings, isBaby, slot, headVis, bodyVis, rightArmVis, leftArmVis, rightLegVis, leftLegVis, false, false
            );
        }

        public static SubmitInfo forAnimal(Identifier texture, boolean isSaddle) {
            return new SubmitInfo(texture, false, false, null, true, true, true, true, true, true, true, isSaddle);
        }
    }
}
