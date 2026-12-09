package dev.compat.voxelarmor.mixin;

import dev.compat.voxelarmor.ArmorRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
    @Redirect(
        method = "submitModel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/SubmitNode;)V"
        )
    )
    private <T extends SubmitNode> void voxelArmor$tagSimpleSubmit(SimpleFeatureRenderPhase var1, T var2) {
        ArmorRenderContext.SubmitInfo var3 = ArmorRenderContext.PENDING_SUBMIT.get();
        if (var3 != null && var2 instanceof Submit var4) {
            ArmorRenderContext.SUBMITS.put(var4, var3);
        }

        var1.submit(var2);
    }

    @Redirect(
        method = "submitModel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/FeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/SubmitNode;)V"
        )
    )
    private <T extends SubmitNode> void voxelArmor$tagFeatureSubmit(FeatureRenderPhase<T> var1, T var2) {
        ArmorRenderContext.SubmitInfo var3 = ArmorRenderContext.PENDING_SUBMIT.get();
        if (var3 != null && var2 instanceof Submit var4) {
            ArmorRenderContext.SUBMITS.put(var4, var3);
        }

        var1.submit(var2);
    }
}
