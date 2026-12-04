package dev.compat.voxelarmor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.compat.voxelarmor.ArmorRenderContext;
import dev.compat.voxelarmor.VoxelArmorConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
    @Unique
    private static final ThreadLocal<Identifier> voxelArmor$currentTexture = new ThreadLocal<>();
    @Unique
    private static final ThreadLocal<EquipmentClientInfo.LayerType> voxelArmor$currentLayerType = new ThreadLocal<>();

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At("HEAD")
    )
    private <S> void voxelArmor$onEnter(
        EquipmentClientInfo.LayerType layerType,
        ResourceKey<EquipmentAsset> assetKey,
        Model<? super S> model,
        S renderState,
        ItemStack stack,
        PoseStack poseStack,
        net.minecraft.client.renderer.SubmitNodeCollector collector,
        int light,
        Identifier overrideTexture,
        int outlineColor,
        int order,
        CallbackInfo ci
    ) {
        voxelArmor$currentLayerType.set(layerType);
        voxelArmor$currentTexture.set(null);
    }

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At("RETURN")
    )
    private void voxelArmor$onExit(CallbackInfo ci) {
        voxelArmor$currentLayerType.remove();
        voxelArmor$currentTexture.remove();
    }

    @Redirect(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0)
    )
    private Object voxelArmor$captureTexture(Function<Object, Object> fn, Object key) {
        Object res = fn.apply(key);
        if (res instanceof Identifier id) {
            voxelArmor$currentTexture.set(id);
        }
        return res;
    }

    @Redirect(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"
        )
    )
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void voxelArmor$submitVoxelBase(
        OrderedSubmitNodeCollector collector,
        Model model,
        Object renderState,
        PoseStack poseStack,
        RenderType renderType,
        int light,
        int overlay,
        int color,
        UvMapping uvMapping,
        int outlineColor
    ) {
        VoxelArmorConfig cfg = VoxelArmorConfig.get();
        Identifier texId = voxelArmor$currentTexture.get();
        EquipmentClientInfo.LayerType layerType = voxelArmor$currentLayerType.get();
        if (cfg.enabled && texId != null && model instanceof HumanoidModel<?> hm && layerType != null) {
            boolean isHumanoidLayer = (layerType == EquipmentClientInfo.LayerType.HUMANOID
                || layerType == EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS
                || layerType == EquipmentClientInfo.LayerType.HUMANOID_BABY);
            if (isHumanoidLayer) {
                boolean isBaby = (layerType == EquipmentClientInfo.LayerType.HUMANOID_BABY)
                    || (renderState instanceof LivingEntityRenderState living && living.isBaby);
                if (!isBaby || cfg.enableBabyMobArmor) {
                    boolean isLeggings = (layerType == EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS);
                    if (!isLeggings || cfg.enableLeggings) {
                        ArmorRenderContext.PENDING_SUBMIT.set(new ArmorRenderContext.SubmitInfo(
                            texId, isLeggings, isBaby, ArmorRenderContext.CURRENT_SLOT.get(),
                            hm.head.visible, hm.body.visible, hm.rightArm.visible, hm.leftArm.visible, hm.rightLeg.visible, hm.leftLeg.visible
                        ));
                        try {
                            collector.submitModel(model, renderState, poseStack, renderType, light, overlay, color, uvMapping, outlineColor);
                        } finally {
                            ArmorRenderContext.PENDING_SUBMIT.remove();
                        }
                        return;
                    }
                }
            }
        }
        collector.submitModel(model, renderState, poseStack, renderType, light, overlay, color, uvMapping, outlineColor);
    }
}
