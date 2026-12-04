package dev.compat.voxelarmor.mixin;

import dev.compat.voxelarmor.ArmorRenderContext;
import dev.compat.voxelarmor.VoxelArmorCache;
import dev.compat.voxelarmor.VoxelArmorConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
    @Inject(method = "prepareModel", at = @At("HEAD"))
    private <S> void voxelArmor$beforePrepareModel(ModelFeatureRenderer.Submit<S> submit, CallbackInfo ci) {
        ArmorRenderContext.SubmitInfo info = ArmorRenderContext.SUBMITS.remove(submit);
        if (info == null || !VoxelArmorConfig.get().enabled) {
            return;
        }
        if (submit.model() instanceof HumanoidModel<?> hm && (!info.isBaby() || VoxelArmorConfig.get().enableBabyMobArmor)) {
            VoxelArmorCache.ArmorMeshes meshes = info.isBaby()
                ? VoxelArmorCache.getOrBuildBaby(info.texture())
                : VoxelArmorCache.getOrBuild(info.texture());
            if (meshes != null) {
                ArmorRenderContext.ACTIVE.set(new ArmorRenderContext.ActiveRender(hm, meshes, info));
            }
        }
    }

    @Inject(method = "prepareModel", at = @At("RETURN"))
    private <S> void voxelArmor$afterPrepareModel(ModelFeatureRenderer.Submit<S> submit, CallbackInfo ci) {
        ArmorRenderContext.ACTIVE.remove();
    }
}
