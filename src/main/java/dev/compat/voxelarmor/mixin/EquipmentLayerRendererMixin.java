package dev.compat.voxelarmor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.compat.voxelarmor.ArmorRenderContext;
import dev.compat.voxelarmor.VoxelArmorConfig;
import java.util.function.Function;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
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

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
    @Unique
    private static final ThreadLocal<Identifier> voxelArmor$currentTexture = new ThreadLocal<>();
    @Unique
    private static final ThreadLocal<LayerType> voxelArmor$currentLayerType = new ThreadLocal<>();

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At("HEAD")
    )
    private <S> void voxelArmor$onEnter(
        LayerType var1,
        ResourceKey<EquipmentAsset> var2,
        Model<? super S> var3,
        S var4,
        ItemStack var5,
        PoseStack var6,
        SubmitNodeCollector var7,
        int var8,
        Identifier var9,
        int var10,
        int var11,
        CallbackInfo var12
    ) {
        voxelArmor$currentLayerType.set(var1);
        voxelArmor$currentTexture.set(null);
    }

    @Inject(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At("RETURN")
    )
    private void voxelArmor$onExit(CallbackInfo var1) {
        voxelArmor$currentLayerType.remove();
        voxelArmor$currentTexture.remove();
    }

    @Redirect(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0)
    )
    private Object voxelArmor$captureTexture(Function<Object, Object> var1, Object var2) {
        Object var3 = var1.apply(var2);
        if (var3 instanceof Identifier var4) {
            voxelArmor$currentTexture.set(var4);
        }

        return var3;
    }

    @Redirect(
        method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"
        )
    )
    private void voxelArmor$submitVoxelBase(
        OrderedSubmitNodeCollector var1, Model var2, Object var3, PoseStack var4, RenderType var5, int var6, int var7, int var8, UvMapping var9, int var10
    ) {
        VoxelArmorConfig var11 = VoxelArmorConfig.get();
        Identifier var12 = voxelArmor$currentTexture.get();
        LayerType var13 = voxelArmor$currentLayerType.get();
        if (var11.enabled && var12 != null && var13 != null) {
            if (var2 instanceof HumanoidModel var14) {
                boolean var15 = var13 == LayerType.HUMANOID || var13 == LayerType.HUMANOID_LEGGINGS || var13 == LayerType.HUMANOID_BABY;
                if (var15) {
                    boolean var16 = var13 == LayerType.HUMANOID_BABY || var3 instanceof LivingEntityRenderState var17 && var17.isBaby;
                    if (!var16 || var11.enableBabyMobArmor) {
                        boolean var21 = var13 == LayerType.HUMANOID_LEGGINGS;
                        if (!var21 || var11.enableLeggings) {
                            ArmorRenderContext.PENDING_SUBMIT
                                .set(
                                    ArmorRenderContext.SubmitInfo.forHumanoid(
                                        var12,
                                        var21,
                                        var16,
                                        ArmorRenderContext.CURRENT_SLOT.get(),
                                        var14.head.visible,
                                        var14.body.visible,
                                        var14.rightArm.visible,
                                        var14.leftArm.visible,
                                        var14.rightLeg.visible,
                                        var14.leftLeg.visible
                                    )
                                );

                            try {
                                var1.submitModel(var2, var3, var4, var5, var6, var7, var8, var9, var10);
                            } finally {
                                ArmorRenderContext.PENDING_SUBMIT.remove();
                            }

                            return;
                        }
                    }
                }
            } else if (var11.enableAnimalArmor && voxelArmor$isAnimalLayer(var13)) {
                boolean isSaddle = voxelArmor$isSaddleLayer(var13);
                ArmorRenderContext.PENDING_SUBMIT.set(ArmorRenderContext.SubmitInfo.forAnimal(var12, isSaddle));
                try {
                    var1.submitModel(var2, var3, var4, var5, var6, var7, var8, var9, var10);
                } finally {
                    ArmorRenderContext.PENDING_SUBMIT.remove();
                }
                return;
            }
        }

        var1.submitModel(var2, var3, var4, var5, var6, var7, var8, var9, var10);
    }

    @Unique
    private static boolean voxelArmor$isAnimalLayer(LayerType type) {
        return switch (type) {
            case WOLF_BODY,
                 HORSE_BODY,
                 LLAMA_BODY,
                 NAUTILUS_BODY,
                 PIG_SADDLE,
                 STRIDER_SADDLE,
                 CAMEL_SADDLE,
                 CAMEL_HUSK_SADDLE,
                 HORSE_SADDLE,
                 DONKEY_SADDLE,
                 MULE_SADDLE,
                 ZOMBIE_HORSE_SADDLE,
                 SKELETON_HORSE_SADDLE,
                 HAPPY_GHAST_BODY,
                 NAUTILUS_SADDLE -> true;
            default -> false;
        };
    }

    @Unique
    private static boolean voxelArmor$isSaddleLayer(LayerType type) {
        return switch (type) {
            case PIG_SADDLE,
                 STRIDER_SADDLE,
                 CAMEL_SADDLE,
                 CAMEL_HUSK_SADDLE,
                 HORSE_SADDLE,
                 DONKEY_SADDLE,
                 MULE_SADDLE,
                 ZOMBIE_HORSE_SADDLE,
                 SKELETON_HORSE_SADDLE,
                 HAPPY_GHAST_BODY,
                 NAUTILUS_SADDLE -> true;
            default -> false;
        };
    }
}
