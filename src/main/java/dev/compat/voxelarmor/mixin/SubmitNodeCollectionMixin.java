package dev.compat.voxelarmor.mixin;

import dev.compat.voxelarmor.ArmorRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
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
    @SuppressWarnings("unchecked")
    private <T extends SubmitNode> void voxelArmor$tagSimpleSubmit(SimpleFeatureRenderPhase phase, T node) {
        ArmorRenderContext.SubmitInfo info = ArmorRenderContext.PENDING_SUBMIT.get();
        if (info != null && node instanceof ModelFeatureRenderer.Submit<?> ms) {
            ArmorRenderContext.SUBMITS.put(ms, info);
        }
        phase.submit(node);
    }

    @Redirect(
        method = "submitModel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/FeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/SubmitNode;)V"
        )
    )
    private <T extends SubmitNode> void voxelArmor$tagFeatureSubmit(FeatureRenderPhase<T> phase, T node) {
        ArmorRenderContext.SubmitInfo info = ArmorRenderContext.PENDING_SUBMIT.get();
        if (info != null && node instanceof ModelFeatureRenderer.Submit<?> ms) {
            ArmorRenderContext.SUBMITS.put(ms, info);
        }
        phase.submit(node);
    }
}
