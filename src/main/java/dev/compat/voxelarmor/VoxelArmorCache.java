package dev.compat.voxelarmor;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.io.InputStream;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

public final class VoxelArmorCache {
    private static final Map<Identifier, Optional<VoxelArmorCache.ArmorMeshes>> ADULT_CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, Optional<VoxelArmorCache.ArmorMeshes>> BABY_CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, Optional<NativeImage>> ANIMAL_IMAGES = new ConcurrentHashMap<>();
    private static final Map<AnimalCubeKey, Map<ModelPart.Cube, VoxelMesh.CubeMeshResult>> ANIMAL_CUBES = new ConcurrentHashMap<>();

    private VoxelArmorCache() {
    }

    public static void clear() {
        ADULT_CACHE.clear();
        BABY_CACHE.clear();
        ANIMAL_CUBES.clear();
        for (Optional<NativeImage> opt : ANIMAL_IMAGES.values()) {
            opt.ifPresent(NativeImage::close);
        }
        ANIMAL_IMAGES.clear();
    }

    public static boolean hasAnimalTexture(Identifier id) {
        return getAnimalImage(id) != null;
    }

    public static VoxelMesh.CubeMeshResult getOrBuildAnimalCube(Identifier id, ModelPart.Cube cube, boolean isSaddle) {
        NativeImage img = getAnimalImage(id);
        if (img == null) {
            return VoxelMesh.CubeMeshResult.PASSTHROUGH;
        }
        Map<ModelPart.Cube, VoxelMesh.CubeMeshResult> map = ANIMAL_CUBES.computeIfAbsent(
            new AnimalCubeKey(id, isSaddle),
            k -> Collections.synchronizedMap(new IdentityHashMap<>())
        );
        VoxelMesh.CubeMeshResult cached = map.get(cube);
        if (cached != null) {
            return cached;
        }
        VoxelMesh.CubeMeshResult built = VoxelMesh.createFromCube(img, cube, isSaddle);
        map.put(cube, built);
        return built;
    }

    private static NativeImage getAnimalImage(Identifier id) {
        return ANIMAL_IMAGES.computeIfAbsent(id, VoxelArmorCache::loadAnimalImage).orElse(null);
    }

    private static Optional<NativeImage> loadAnimalImage(Identifier id) {
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(id);
            if (res.isEmpty()) {
                return Optional.empty();
            }
            try (InputStream is = res.get().open()) {
                return Optional.of(NativeImage.read(is));
            }
        } catch (Throwable t) {
            return Optional.empty();
        }
    }

    private record AnimalCubeKey(Identifier texture, boolean isSaddle) {
    }

    public static VoxelArmorCache.ArmorMeshes getOrBuild(Identifier id) {
        return ADULT_CACHE.computeIfAbsent(id, VoxelArmorCache::buildAdult).orElse(null);
    }

    public static VoxelArmorCache.ArmorMeshes getOrBuildBaby(Identifier id) {
        return BABY_CACHE.computeIfAbsent(id, VoxelArmorCache::buildBaby).orElse(null);
    }

    public static void renderBoneMesh(
            VoxelMesh mesh,
            ModelPart part,
            Pose pose,
            VertexConsumer consumer,
            int light,
            int overlay,
            int color,
            float sx,
            float sy,
            float sz,
            float ox,
            float oy,
            float extraOx,
            float extraOy,
            float extraOz
    ) {
        if (mesh != null && !mesh.isEmpty()) {
            PoseStack stack = new PoseStack();
            stack.last().pose().set(pose.pose());
            stack.last().normal().set(pose.normal());
            stack.translate((ox + extraOx) / 16.0F, (oy + extraOy) / 16.0F, extraOz / 16.0F);
            stack.scale(sx, sy, sz);
            stack.translate(0.0F, -oy / 16.0F, 0.0F);
            mesh.render(stack, consumer, light, overlay, color);
        }
    }

    private static Optional<VoxelArmorCache.ArmorMeshes> buildAdult(Identifier id) {
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(id);
            if (res.isEmpty()) {
                return Optional.empty();
            }
            try (InputStream is = res.get().open(); NativeImage img = NativeImage.read(is)) {
                VoxelMesh head = VoxelMesh.create3DMesh(img, 8, 8, 8, 0, 0, false, 0.0F);
                VoxelMesh headHat = VoxelMesh.create3DMesh(img, 8, 8, 8, 32, 0, false, 0.0F);
                if (headHat.isEmpty()) headHat = null;
                VoxelMesh body = VoxelMesh.create3DMesh(img, 8, 12, 4, 16, 16, true, 0.0F);
                VoxelMesh rightArm = VoxelMesh.create3DMesh(img, 4, 12, 4, 40, 16, true, -2.0F);
                VoxelMesh leftArm = VoxelMesh.create3DMesh(img, 4, 12, 4, 40, 16, true, -2.0F);
                VoxelMesh rightLeg = VoxelMesh.create3DMesh(img, 4, 12, 4, 0, 16, true, 0.0F);
                VoxelMesh leftLeg = VoxelMesh.create3DMesh(img, 4, 12, 4, 0, 16, true, 0.0F);
                return Optional.of(new VoxelArmorCache.ArmorMeshes(head, headHat, body, rightArm, leftArm, rightLeg, leftLeg));
            }
        } catch (Throwable t) {
            return Optional.empty();
        }
    }

    private static Optional<VoxelArmorCache.ArmorMeshes> buildBaby(Identifier id) {
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(id);
            if (res.isEmpty()) {
                return Optional.empty();
            }
            try (InputStream is = res.get().open(); NativeImage img = NativeImage.read(is)) {
                VoxelMesh head = VoxelMesh.create3DMesh(img, 9, 8, 8, 0, 0, false, 1.0F);
                VoxelMesh headHat = VoxelMesh.create3DMesh(img, 9, 8, 8, 32, 0, false, 1.0F);
                if (headHat.isEmpty()) headHat = null;
                VoxelMesh body = VoxelMesh.create3DMesh(img, 6, 5, 3, 0, 17, true, -3.0F);
                VoxelMesh rightArm = VoxelMesh.create3DMesh(img, 2, 5, 3, 30, 25, true, 0.0F);
                VoxelMesh leftArm = VoxelMesh.create3DMesh(img, 2, 5, 3, 30, 17, true, 0.0F);
                VoxelMesh rightLeg = VoxelMesh.create3DMesh(img, 3, 4, 3, 18, 24, true, -0.2F);
                VoxelMesh leftLeg = VoxelMesh.create3DMesh(img, 3, 4, 3, 18, 24, true, -0.2F);
                return Optional.of(new VoxelArmorCache.ArmorMeshes(head, headHat, body, rightArm, leftArm, rightLeg, leftLeg));
            }
        } catch (Throwable t) {
            return Optional.empty();
        }
    }

    public static final class ArmorMeshes {
        public final VoxelMesh head;
        public final VoxelMesh headHat;
        public final VoxelMesh body;
        public final VoxelMesh rightArm;
        public final VoxelMesh leftArm;
        public final VoxelMesh rightLeg;
        public final VoxelMesh leftLeg;

        public ArmorMeshes(
                VoxelMesh head,
                VoxelMesh headHat,
                VoxelMesh body,
                VoxelMesh rightArm,
                VoxelMesh leftArm,
                VoxelMesh rightLeg,
                VoxelMesh leftLeg
        ) {
            this.head = head;
            this.headHat = headHat;
            this.body = body;
            this.rightArm = rightArm;
            this.leftArm = leftArm;
            this.rightLeg = rightLeg;
            this.leftLeg = leftLeg;
        }
    }
}
