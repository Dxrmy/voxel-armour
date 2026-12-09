package dev.compat.voxelarmor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.compat.voxelarmor.ArmorRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {
    @Inject(
        method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
        at = @At("HEAD")
    )
    private <S extends HumanoidRenderState> void voxelArmor$beforeRenderArmorPiece(
        PoseStack var1, SubmitNodeCollector var2, ItemStack var3, EquipmentSlot var4, int var5, S var6, CallbackInfo var7
    ) {
        ArmorRenderContext.CURRENT_SLOT.set(var4);
    }

    @Inject(
        method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
        at = @At("RETURN")
    )
    private <S extends HumanoidRenderState> void voxelArmor$afterRenderArmorPiece(
        PoseStack var1, SubmitNodeCollector var2, ItemStack var3, EquipmentSlot var4, int var5, S var6, CallbackInfo var7
    ) {
        ArmorRenderContext.CURRENT_SLOT.remove();
    }
}
