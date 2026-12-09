package dev.compat.voxelarmor.mixin;

import dev.compat.voxelarmor.VoxelArmorCache;
import java.util.List;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPackResourceManager.class)
public class MultiPackResourceManagerMixin {
    @Inject(method = "<init>", at = @At("HEAD"))
    private void voxelArmor$clearCacheOnReload(PackType type, List<?> packs, CallbackInfo ci) {
        if (type == PackType.CLIENT_RESOURCES) {
            VoxelArmorCache.clear();
        }
    }
}
