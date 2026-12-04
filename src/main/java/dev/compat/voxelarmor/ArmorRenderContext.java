package dev.compat.voxelarmor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tr7zw.skinlayers.api.Mesh;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class ArmorRenderContext {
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
        boolean leftLegVis
    ) {}

    public record ActiveRender(
        HumanoidModel<?> model,
        VoxelArmorCache.ArmorMeshes meshes,
        SubmitInfo info
    ) {}

    public static final ThreadLocal<EquipmentSlot> CURRENT_SLOT = new ThreadLocal<>();
    public static final ThreadLocal<SubmitInfo> PENDING_SUBMIT = new ThreadLocal<>();
    public static final Map<ModelFeatureRenderer.Submit<?>, SubmitInfo> SUBMITS =
        Collections.synchronizedMap(new WeakHashMap<>());
    public static final ThreadLocal<ActiveRender> ACTIVE = new ThreadLocal<>();
    private static java.lang.reflect.Field emfVanillaNameField;
    private static boolean emfVanillaFieldChecked = false;

    private ArmorRenderContext() {}

    private static String getEmfVanillaName(ModelPart part) {
        if (!part.getClass().getName().equals("traben.entity_model_features.models.parts.EMFModelPartVanilla")) {
            return null;
        }
        if (!emfVanillaFieldChecked) {
            emfVanillaFieldChecked = true;
            try {
                java.lang.reflect.Field f = part.getClass().getDeclaredField("name");
                f.setAccessible(true);
                emfVanillaNameField = f;
            } catch (Throwable ignored) {
            }
        }
        if (emfVanillaNameField != null) {
            try {
                return (String) emfVanillaNameField.get(part);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static boolean tryRenderPart(
        ModelPart self,
        PoseStack poseStack,
        VertexConsumer consumer,
        int light,
        int overlay,
        int color
    ) {
        ActiveRender active = ACTIVE.get();
        if (active == null || !self.visible) {
            return false;
        }

        SubmitInfo info = active.info();
        EquipmentSlot slot = info.slot();
        VoxelArmorConfig cfg = VoxelArmorConfig.get();
        HumanoidModel<?> hm = active.model();
        VoxelArmorCache.ArmorMeshes meshes = active.meshes();
        boolean isLeggings = info.isLeggings();
        boolean isBaby = info.isBaby();
        String emfName = getEmfVanillaName(self);

        Mesh mesh = null;
        float scaleX = 1.0F, scaleY = 1.0F, scaleZ = 1.0F;
        float xOffsetPixels = 0.0F;
        float yCenterPixels = 0.0F;
        float userOffX = 0.0F, userOffY = 0.0F, userOffZ = 0.0F;

        if ((self == hm.head || "head".equals(emfName))) {
            if (!info.headVis() || (slot != null && slot != EquipmentSlot.HEAD)) return true;
            if (!isLeggings && cfg.enableHelmet) {
                mesh = meshes.head;
                scaleX = isBaby ? cfg.babyMobScaleX : cfg.headScaleX;
                scaleY = isBaby ? cfg.babyMobScaleY : cfg.headScaleY;
                scaleZ = isBaby ? cfg.babyMobScaleZ : cfg.headScaleZ;
                yCenterPixels = isBaby ? -3.0F : -4.0F;
                userOffX = isBaby ? cfg.babyMobOffsetX : cfg.headOffsetX;
                userOffY = isBaby ? cfg.babyMobOffsetY : cfg.headOffsetY;
                userOffZ = isBaby ? cfg.babyMobOffsetZ : cfg.headOffsetZ;
            }
        } else if ((self == hm.body || "body".equals(emfName))) {
            if (!info.bodyVis() || (slot != null && slot != EquipmentSlot.CHEST && slot != EquipmentSlot.LEGS)) return true;
            if (isLeggings ? cfg.enableLeggings : cfg.enableChestplate) {
                mesh = meshes.body;
                scaleX = isBaby ? cfg.babyMobScaleX : (isLeggings ? cfg.legsScaleX : cfg.chestScaleX);
                scaleY = isBaby ? cfg.babyMobScaleY : (isLeggings ? cfg.legsScaleY : cfg.chestScaleY);
                scaleZ = isBaby ? cfg.babyMobScaleZ : (isLeggings ? cfg.legsScaleZ : cfg.chestScaleZ);
                yCenterPixels = isBaby ? -0.5F : 6.0F;
                userOffX = isBaby ? cfg.babyMobOffsetX : (isLeggings ? cfg.legsOffsetX : cfg.chestOffsetX);
                userOffY = isBaby ? cfg.babyMobOffsetY : (isLeggings ? cfg.legsOffsetY : cfg.chestOffsetY);
                userOffZ = isBaby ? cfg.babyMobOffsetZ : (isLeggings ? cfg.legsOffsetZ : cfg.chestOffsetZ);
            }
        } else if ((self == hm.rightArm || "right_arm".equals(emfName))) {
            if (!info.rightArmVis() || (slot != null && slot != EquipmentSlot.CHEST)) return true;
            if (isLeggings ? cfg.enableLeggings : cfg.enableChestplate) {
                mesh = meshes.rightArm;
                scaleX = isBaby ? cfg.babyMobScaleX : (isLeggings ? cfg.legsScaleX : cfg.chestScaleX);
                scaleY = isBaby ? cfg.babyMobScaleY : (isLeggings ? cfg.legsScaleY : cfg.chestScaleY);
                scaleZ = isBaby ? cfg.babyMobScaleZ : (isLeggings ? cfg.legsScaleZ : cfg.chestScaleZ);
                xOffsetPixels = isBaby ? 0.0F : -1.0F;
                yCenterPixels = isBaby ? 2.5F : 4.0F;
                userOffX = isBaby ? cfg.babyMobOffsetX : (isLeggings ? cfg.legsOffsetX : cfg.chestOffsetX);
                userOffY = isBaby ? cfg.babyMobOffsetY : (isLeggings ? cfg.legsOffsetY : cfg.chestOffsetY);
                userOffZ = isBaby ? cfg.babyMobOffsetZ : (isLeggings ? cfg.legsOffsetZ : cfg.chestOffsetZ);
            }
        } else if ((self == hm.leftArm || "left_arm".equals(emfName))) {
            if (!info.leftArmVis() || (slot != null && slot != EquipmentSlot.CHEST)) return true;
            if (isLeggings ? cfg.enableLeggings : cfg.enableChestplate) {
                mesh = meshes.leftArm;
                scaleX = isBaby ? cfg.babyMobScaleX : (isLeggings ? cfg.legsScaleX : cfg.chestScaleX);
                scaleY = isBaby ? cfg.babyMobScaleY : (isLeggings ? cfg.legsScaleY : cfg.chestScaleY);
                scaleZ = isBaby ? cfg.babyMobScaleZ : (isLeggings ? cfg.legsScaleZ : cfg.chestScaleZ);
                xOffsetPixels = isBaby ? 0.0F : 1.0F;
                yCenterPixels = isBaby ? 2.5F : 4.0F;
                userOffX = isBaby ? cfg.babyMobOffsetX : (isLeggings ? cfg.legsOffsetX : cfg.chestOffsetX);
                userOffY = isBaby ? cfg.babyMobOffsetY : (isLeggings ? cfg.legsOffsetY : cfg.chestOffsetY);
                userOffZ = isBaby ? cfg.babyMobOffsetZ : (isLeggings ? cfg.legsOffsetZ : cfg.chestOffsetZ);
            }
        } else if ((self == hm.rightLeg || "right_leg".equals(emfName))) {
            if (!info.rightLegVis() || (slot != null && slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET)) return true;
            if (isLeggings ? cfg.enableLeggings : cfg.enableBoots) {
                mesh = meshes.rightLeg;
                scaleX = isBaby ? cfg.babyMobScaleX : (isLeggings ? cfg.legsScaleX : cfg.bootsScaleX);
                scaleY = isBaby ? cfg.babyMobScaleY : (isLeggings ? cfg.legsScaleY : cfg.bootsScaleY);
                scaleZ = isBaby ? cfg.babyMobScaleZ : (isLeggings ? cfg.legsScaleZ : cfg.bootsScaleZ);
                xOffsetPixels = isBaby ? -0.5F : 0.0F;
                yCenterPixels = isBaby ? 1.8F : 6.0F;
                userOffX = isBaby ? cfg.babyMobOffsetX : (isLeggings ? cfg.legsOffsetX : cfg.bootsOffsetX);
                userOffY = isBaby ? cfg.babyMobOffsetY : (isLeggings ? cfg.legsOffsetY : cfg.bootsOffsetY);
                userOffZ = isBaby ? cfg.babyMobOffsetZ : (isLeggings ? cfg.legsOffsetZ : cfg.bootsOffsetZ);
            }
        } else if ((self == hm.leftLeg || "left_leg".equals(emfName))) {
            if (!info.leftLegVis() || (slot != null && slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET)) return true;
            if (isLeggings ? cfg.enableLeggings : cfg.enableBoots) {
                mesh = meshes.leftLeg;
                scaleX = isBaby ? cfg.babyMobScaleX : (isLeggings ? cfg.legsScaleX : cfg.bootsScaleX);
                scaleY = isBaby ? cfg.babyMobScaleY : (isLeggings ? cfg.legsScaleY : cfg.bootsScaleY);
                scaleZ = isBaby ? cfg.babyMobScaleZ : (isLeggings ? cfg.legsScaleZ : cfg.bootsScaleZ);
                xOffsetPixels = isBaby ? -0.5F : 0.0F;
                yCenterPixels = isBaby ? 1.8F : 6.0F;
                userOffX = isBaby ? cfg.babyMobOffsetX : (isLeggings ? cfg.legsOffsetX : cfg.bootsOffsetX);
                userOffY = isBaby ? cfg.babyMobOffsetY : (isLeggings ? cfg.legsOffsetY : cfg.bootsOffsetY);
                userOffZ = isBaby ? cfg.babyMobOffsetZ : (isLeggings ? cfg.legsOffsetZ : cfg.bootsOffsetZ);
            }
        }

        if (mesh != null) {
            poseStack.pushPose();
            self.translateAndRotate(poseStack);
            VoxelArmorCache.renderBoneMesh(mesh, self, poseStack.last(), consumer, light, overlay, color, scaleX, scaleY, scaleZ, xOffsetPixels, yCenterPixels, userOffX, userOffY, userOffZ);
            if (mesh == meshes.head && meshes.headHat != null && cfg.enableOuterLayer) {
                VoxelArmorCache.renderBoneMesh(
                    meshes.headHat, self, poseStack.last(), consumer, light, overlay, color,
                    scaleX * cfg.outerScaleX, scaleY * cfg.outerScaleY, scaleZ * cfg.outerScaleZ,
                    xOffsetPixels, yCenterPixels,
                    userOffX + cfg.outerOffsetX, userOffY + cfg.outerOffsetY, userOffZ + cfg.outerOffsetZ
                );
            }
            poseStack.popPose();
            return true;
        }
        return false;
    }
}
