package dev.compat.voxelarmor.mixin;

import dev.compat.voxelarmor.ArmorRenderContext;
import dev.compat.voxelarmor.VoxelArmorCache;
import dev.compat.voxelarmor.VoxelArmorConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
    @Inject(method = "prepareModel", at = @At("HEAD"))
    private <S> void voxelArmor$beforePrepareModel(Submit<S> var1, CallbackInfo var2) {
        ArmorRenderContext.SubmitInfo var3 = ArmorRenderContext.SUBMITS.remove(var1);
        if (var3 != null && VoxelArmorConfig.get().enabled) {
            if (var3.isAnimal()) {
                if (VoxelArmorConfig.get().enableAnimalArmor && VoxelArmorCache.hasAnimalTexture(var3.texture())) {
                    ArmorRenderContext.ACTIVE_ANIMAL.set(new ArmorRenderContext.ActiveAnimalRender(var3.texture(), var3.isSaddle()));
                }
            } else if (var1.model() instanceof HumanoidModel var4 && (!var3.isBaby() || VoxelArmorConfig.get().enableBabyMobArmor)) {
                VoxelArmorCache.ArmorMeshes var6 = var3.isBaby() ? VoxelArmorCache.getOrBuildBaby(var3.texture()) : VoxelArmorCache.getOrBuild(var3.texture());
                if (var6 != null) {
                    ArmorRenderContext.ACTIVE.set(new ArmorRenderContext.ActiveRender(var4, var6, var3));
                }
            }
        }
    }

    @Inject(method = "prepareModel", at = @At("RETURN"))
    private <S> void voxelArmor$afterPrepareModel(Submit<S> var1, CallbackInfo var2) {
        ArmorRenderContext.ACTIVE.remove();
        ArmorRenderContext.ACTIVE_ANIMAL.remove();
    }
}
