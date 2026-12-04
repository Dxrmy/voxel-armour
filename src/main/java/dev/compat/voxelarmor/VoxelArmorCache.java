package dev.compat.voxelarmor;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.compat.svaemf.CompatSplitTarget;
import dev.tr7zw.skinlayers.api.Mesh;
import dev.tr7zw.skinlayers.api.MeshHelper;
import dev.tr7zw.skinlayers.api.SkinLayersAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class VoxelArmorCache {
    public static final class ArmorMeshes {
        public final Mesh head;
        public final Mesh headHat;
        public final Mesh body;
        public final Mesh rightArm;
        public final Mesh leftArm;
        public final Mesh rightLeg;
        public final Mesh leftLeg;

        public ArmorMeshes(Mesh head, Mesh headHat, Mesh body, Mesh rightArm, Mesh leftArm, Mesh rightLeg, Mesh leftLeg) {
            this.head = head;
            this.headHat = headHat;
            this.body = body;
            this.rightArm = rightArm;
            this.leftArm = leftArm;
            this.rightLeg = rightLeg;
            this.leftLeg = leftLeg;
        }
    }

    private static final Map<Identifier, Optional<ArmorMeshes>> ADULT_CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, Optional<ArmorMeshes>> BABY_CACHE = new ConcurrentHashMap<>();
    private static final ThreadLocal<ModelPart> DUMMY_PART = ThreadLocal.withInitial(() -> new ModelPart(Collections.emptyList(), Collections.emptyMap()));

    private VoxelArmorCache() {}

    public static void clear() {
        ADULT_CACHE.clear();
        BABY_CACHE.clear();
    }

    public static ArmorMeshes getOrBuild(Identifier textureId) {
        return ADULT_CACHE.computeIfAbsent(textureId, VoxelArmorCache::buildAdult).orElse(null);
    }

    public static ArmorMeshes getOrBuildBaby(Identifier textureId) {
        return BABY_CACHE.computeIfAbsent(textureId, VoxelArmorCache::buildBaby).orElse(null);
    }

    public static void renderBoneMesh(
        Mesh mesh,
        ModelPart srcPart,
        PoseStack.Pose pose,
        VertexConsumer consumer,
        int light,
        int overlay,
        int color,
        float scaleX,
        float scaleY,
        float scaleZ,
        float xOffsetPixels,
        float yCenterPixels,
        float userOffsetX,
        float userOffsetY,
        float userOffsetZ
    ) {
        if (mesh == null) {
            return;
        }
        ModelPart dummy = DUMMY_PART.get();
        PoseStack ps = new PoseStack();
        ps.last().pose().set(pose.pose());
        ps.last().normal().set(pose.normal());
        ps.translate((xOffsetPixels + userOffsetX) / 16.0F, (yCenterPixels + userOffsetY) / 16.0F, userOffsetZ / 16.0F);
        ps.scale(scaleX, scaleY, scaleZ);
        ps.translate(0.0F, -yCenterPixels / 16.0F, 0.0F);

        dummy.visible = true;
        dummy.setPos(0.0F, 0.0F, 0.0F);
        dummy.setRotation(0.0F, 0.0F, 0.0F);
        dummy.xScale = 1.0F;
        dummy.yScale = 1.0F;
        dummy.zScale = 1.0F;
        if ((Object) srcPart instanceof CompatSplitTarget src && (Object) dummy instanceof CompatSplitTarget target) {
            target.svaCompat$setSplit(
                src.svaCompat$isSplitHead(),
                src.svaCompat$isMoveWithTopHalf(),
                src.svaCompat$getSplitHeight(),
                src.svaCompat$getSplitRotation(),
                src.svaCompat$getSplitDistance()
            );
        }

        mesh.render(dummy, ps, consumer, light, overlay, color);
    }

    private static Optional<ArmorMeshes> buildAdult(Identifier textureId) {
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(textureId);
            if (res.isEmpty()) {
                return Optional.empty();
            }
            try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
                MeshHelper mh = SkinLayersAPI.getMeshHelper();
                Mesh head = mh.create3DMesh(img, 8, 8, 8, 0, 0, false, 0.0F, false);
                Mesh headHat = mh.create3DMesh(img, 8, 8, 8, 32, 0, false, 0.0F, false);
                if (headHat == Mesh.EMPTY) {
                    headHat = null;
                }
                Mesh body = mh.create3DMesh(img, 8, 12, 4, 16, 16, true, 0.0F, false);
                Mesh rightArm = mh.create3DMesh(img, 4, 12, 4, 40, 16, true, -2.0F, false);
                Mesh leftArm = mh.create3DMesh(img, 4, 12, 4, 40, 16, true, -2.0F, false);
                Mesh rightLeg = mh.create3DMesh(img, 4, 12, 4, 0, 16, true, 0.0F, false);
                Mesh leftLeg = mh.create3DMesh(img, 4, 12, 4, 0, 16, true, 0.0F, false);
                return Optional.of(new ArmorMeshes(head, headHat, body, rightArm, leftArm, rightLeg, leftLeg));
            }
        } catch (Throwable t) {
            return Optional.empty();
        }
    }

    private static Optional<ArmorMeshes> buildBaby(Identifier textureId) {
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(textureId);
            if (res.isEmpty()) {
                return Optional.empty();
            }
            try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
                MeshHelper mh = SkinLayersAPI.getMeshHelper();
                Mesh head = mh.create3DMesh(img, 9, 8, 8, 0, 0, false, 1.0F, false);
                Mesh headHat = mh.create3DMesh(img, 9, 8, 8, 32, 0, false, 1.0F, false);
                if (headHat == Mesh.EMPTY) {
                    headHat = null;
                }
                Mesh body = mh.create3DMesh(img, 6, 5, 3, 0, 17, true, -3.0F, false);
                Mesh rightArm = mh.create3DMesh(img, 2, 5, 3, 30, 25, true, 0.0F, false);
                Mesh leftArm = mh.create3DMesh(img, 2, 5, 3, 30, 17, true, 0.0F, false);
                Mesh rightLeg = mh.create3DMesh(img, 3, 4, 3, 18, 24, true, -0.2F, false);
                Mesh leftLeg = mh.create3DMesh(img, 3, 4, 3, 18, 24, true, -0.2F, false);
                return Optional.of(new ArmorMeshes(head, headHat, body, rightArm, leftArm, rightLeg, leftLeg));
            }
        } catch (Throwable t) {
            return Optional.empty();
        }
    }
}
