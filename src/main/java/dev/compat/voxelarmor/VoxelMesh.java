package dev.compat.voxelarmor;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

// standalone 3d voxel mesh builder + renderer for armor textures
public final class VoxelMesh {
    public static final VoxelMesh EMPTY = new VoxelMesh(new float[0], new int[7]);

    private static final int FLOATS_PER_QUAD = 20; // 4 vertices * (x, y, z, u, v)
    private static final float UV_EPS = 0.001F;

    private final float[] polygonData;
    private final int[] faceOffsets; // 7 entries: start float offset for each of the 6 Face ordinals + end

    private VoxelMesh(float[] polygonData, int[] faceOffsets) {
        this.polygonData = polygonData;
        this.faceOffsets = faceOffsets;
    }

    public boolean isEmpty() {
        return polygonData.length == 0;
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int light, int overlay, int color) {
        float[] data = this.polygonData;
        if (data.length == 0) {
            return;
        }
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        Matrix3f normMat = pose.normal();

        // cache 4x3 matrix fields locally so we aren't allocating per quad
        float m00 = mat.m00(), m10 = mat.m10(), m20 = mat.m20(), m30 = mat.m30();
        float m01 = mat.m01(), m11 = mat.m11(), m21 = mat.m21(), m31 = mat.m31();
        float m02 = mat.m02(), m12 = mat.m12(), m22 = mat.m22(), m32 = mat.m32();

        // transform the 6 face normals once per bone
        float n00 = normMat.m00(), n01 = normMat.m01(), n02 = normMat.m02();
        float n10 = normMat.m10(), n11 = normMat.m11(), n12 = normMat.m12();
        float n20 = normMat.m20(), n21 = normMat.m21(), n22 = normMat.m22();

        int[] offsets = this.faceOffsets;
        for (int f = 0; f < 6; f++) {
            int start = offsets[f];
            int end = offsets[f + 1];
            if (start == end) {
                continue;
            }
            float nx, ny, nz;
            switch (f) {
                case 0 -> { nx = -n10; ny = -n11; nz = -n12; } // DOWN  (0, -1, 0)
                case 1 -> { nx =  n10; ny =  n11; nz =  n12; } // UP    (0, +1, 0)
                case 2 -> { nx = -n20; ny = -n21; nz = -n22; } // NORTH (0, 0, -1)
                case 3 -> { nx =  n20; ny =  n21; nz =  n22; } // SOUTH (0, 0, +1)
                case 4 -> { nx = -n00; ny = -n01; nz = -n02; } // WEST  (-1, 0, 0)
                default -> { nx = n00; ny =  n01; nz =  n02; } // EAST  (+1, 0, 0)
            }
            for (int i = start; i < end; i += 5) {
                float x = data[i];
                float y = data[i + 1];
                float z = data[i + 2];
                float px = m00 * x + m10 * y + m20 * z + m30;
                float py = m01 * x + m11 * y + m21 * z + m31;
                float pz = m02 * x + m12 * y + m22 * z + m32;
                vertexConsumer.addVertex(px, py, pz, color, data[i + 3], data[i + 4], overlay, light, nx, ny, nz);
            }
        }
    }

    private enum Face {
        DOWN(0, -1, 0, 1, 0, -1, 0),
        UP(0, 1, 0, 1, 0, 1, 0),
        NORTH(0, 0, -1, 2, 0, 0, -1),
        SOUTH(0, 0, 1, 2, 0, 0, 1),
        WEST(-1, 0, 0, 0, -1, 0, 0),
        EAST(1, 0, 0, 0, 1, 0, 0);

        final int sx, sy, sz;
        final int axis; // 0=X, 1=Y, 2=Z
        final float nx, ny, nz;

        Face(int sx, int sy, int sz, int axis, float nx, float ny, float nz) {
            this.sx = sx;
            this.sy = sy;
            this.sz = sz;
            this.axis = axis;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }

        Face opposite() {
            return switch (this) {
                case DOWN -> UP;
                case UP -> DOWN;
                case NORTH -> SOUTH;
                case SOUTH -> NORTH;
                case WEST -> EAST;
                case EAST -> WEST;
            };
        }
    }

    public record CubeMeshResult(VoxelMesh mesh, boolean passthrough) {
        public static final CubeMeshResult EMPTY = new CubeMeshResult(VoxelMesh.EMPTY, false);
        public static final CubeMeshResult PASSTHROUGH = new CubeMeshResult(null, true);
    }

    public static CubeMeshResult createFromCube(NativeImage image, ModelPart.Cube cube, boolean skipIfFullyOpaque) {
        if (cube == null || cube.polygons == null || cube.polygons.length == 0) {
            return CubeMeshResult.EMPTY;
        }
        int texW = image.getWidth();
        int texH = image.getHeight();

        boolean hasOpaque = false;
        boolean hasTransparent = false;

        int polyCount = cube.polygons.length;
        int[] polyStepsU = new int[polyCount];
        int[] polyStepsV = new int[polyCount];
        boolean[][][] polyPresent = new boolean[polyCount][][];
        boolean[][][] polySolid = new boolean[polyCount][][];
        int[][][] polyTexU = new int[polyCount][][];
        int[][][] polyTexV = new int[polyCount][][];

        for (int p = 0; p < polyCount; p++) {
            ModelPart.Polygon poly = cube.polygons[p];
            if (poly == null || poly.vertices() == null || poly.vertices().length < 4) {
                continue;
            }
            ModelPart.Vertex[] verts = poly.vertices();
            float uMin = Float.POSITIVE_INFINITY, uMax = Float.NEGATIVE_INFINITY;
            float vMin = Float.POSITIVE_INFINITY, vMax = Float.NEGATIVE_INFINITY;
            for (int k = 0; k < 4; k++) {
                float u = verts[k].u() * texW;
                float v = verts[k].v() * texH;
                if (u < uMin) uMin = u;
                if (u > uMax) uMax = u;
                if (v < vMin) vMin = v;
                if (v > vMax) vMax = v;
            }
            if (uMax - uMin < 0.01F || vMax - vMin < 0.01F) {
                continue;
            }
            int stepsU = Math.max(1, Math.round(uMax - uMin));
            int stepsV = Math.max(1, Math.round(vMax - vMin));
            polyStepsU[p] = stepsU;
            polyStepsV[p] = stepsV;
            polyPresent[p] = new boolean[stepsU][stepsV];
            polySolid[p] = new boolean[stepsU][stepsV];
            polyTexU[p] = new int[stepsU][stepsV];
            polyTexV[p] = new int[stepsU][stepsV];

            for (int iu = 0; iu < stepsU; iu++) {
                float s = (iu + 0.5F) / stepsU;
                for (int iv = 0; iv < stepsV; iv++) {
                    float t = (iv + 0.5F) / stepsV;
                    float uNorm = bilerp(verts[1].u(), verts[0].u(), verts[2].u(), verts[3].u(), s, t);
                    float vNorm = bilerp(verts[1].v(), verts[0].v(), verts[2].v(), verts[3].v(), s, t);
                    int pxU = clampInt((int) Math.floor(uNorm * texW), 0, texW - 1);
                    int pxV = clampInt((int) Math.floor(vNorm * texH), 0, texH - 1);
                    polyTexU[p][iu][iv] = pxU;
                    polyTexV[p][iu][iv] = pxV;
                    boolean present = isPresent(image, texW, texH, pxU, pxV);
                    polyPresent[p][iu][iv] = present;
                    if (present) {
                        hasOpaque = true;
                        polySolid[p][iu][iv] = isSolid(image, texW, texH, pxU, pxV);
                    } else {
                        hasTransparent = true;
                    }
                }
            }
        }

        if (!hasOpaque) {
            return CubeMeshResult.EMPTY;
        }
        if (skipIfFullyOpaque && !hasTransparent) {
            return CubeMeshResult.PASSTHROUGH;
        }

        @SuppressWarnings("unchecked")
        List<float[]>[] buckets = new List[6];
        for (int i = 0; i < 6; i++) {
            buckets[i] = new ArrayList<>(32);
        }

        float extrudeOut = 0.5F / 16.0F;
        float extrudeIn = -0.25F / 16.0F;

        for (int p = 0; p < polyCount; p++) {
            if (polyPresent[p] == null) {
                continue;
            }
            ModelPart.Polygon poly = cube.polygons[p];
            ModelPart.Vertex[] verts = poly.vertices();
            Face frontFace = faceFromVector(poly.normal());
            Face backFace = frontFace.opposite();
            float ox = frontFace.nx * extrudeOut;
            float oy = frontFace.ny * extrudeOut;
            float oz = frontFace.nz * extrudeOut;
            float ix = frontFace.nx * extrudeIn;
            float iy = frontFace.ny * extrudeIn;
            float iz = frontFace.nz * extrudeIn;

            int stepsU = polyStepsU[p];
            int stepsV = polyStepsV[p];
            boolean[][] present = polyPresent[p];
            boolean[][] solid = polySolid[p];
            int[][] tU = polyTexU[p];
            int[][] tV = polyTexV[p];

            for (int iu = 0; iu < stepsU; iu++) {
                float s0 = iu / (float) stepsU;
                float s1 = (iu + 1) / (float) stepsU;
                for (int iv = 0; iv < stepsV; iv++) {
                    if (!present[iu][iv]) {
                        continue;
                    }
                    float t0 = iv / (float) stepsV;
                    float t1 = (iv + 1) / (float) stepsV;

                    float x00 = bilerp(verts[1].x(), verts[0].x(), verts[2].x(), verts[3].x(), s0, t0) / 16.0F;
                    float y00 = bilerp(verts[1].y(), verts[0].y(), verts[2].y(), verts[3].y(), s0, t0) / 16.0F;
                    float z00 = bilerp(verts[1].z(), verts[0].z(), verts[2].z(), verts[3].z(), s0, t0) / 16.0F;

                    float x10 = bilerp(verts[1].x(), verts[0].x(), verts[2].x(), verts[3].x(), s1, t0) / 16.0F;
                    float y10 = bilerp(verts[1].y(), verts[0].y(), verts[2].y(), verts[3].y(), s1, t0) / 16.0F;
                    float z10 = bilerp(verts[1].z(), verts[0].z(), verts[2].z(), verts[3].z(), s1, t0) / 16.0F;

                    float x01 = bilerp(verts[1].x(), verts[0].x(), verts[2].x(), verts[3].x(), s0, t1) / 16.0F;
                    float y01 = bilerp(verts[1].y(), verts[0].y(), verts[2].y(), verts[3].y(), s0, t1) / 16.0F;
                    float z01 = bilerp(verts[1].z(), verts[0].z(), verts[2].z(), verts[3].z(), s0, t1) / 16.0F;

                    float x11 = bilerp(verts[1].x(), verts[0].x(), verts[2].x(), verts[3].x(), s1, t1) / 16.0F;
                    float y11 = bilerp(verts[1].y(), verts[0].y(), verts[2].y(), verts[3].y(), s1, t1) / 16.0F;
                    float z11 = bilerp(verts[1].z(), verts[0].z(), verts[2].z(), verts[3].z(), s1, t1) / 16.0F;

                    float u0 = (tU[iu][iv] + UV_EPS) / texW;
                    float v0 = (tV[iu][iv] + UV_EPS) / texH;
                    float u1 = (tU[iu][iv] + 1.0F - UV_EPS) / texW;
                    float v1 = (tV[iu][iv] + 1.0F - UV_EPS) / texH;

                    addOrientedQuad(
                        buckets[frontFace.ordinal()], frontFace,
                        x10 + ox, y10 + oy, z10 + oz,
                        x00 + ox, y00 + oy, z00 + oz,
                        x01 + ox, y01 + oy, z01 + oz,
                        x11 + ox, y11 + oy, z11 + oz,
                        u0, v0, u1, v1
                    );

                    boolean isCurSolid = solid[iu][iv];
                    boolean emitLeft = iu == 0 || !present[iu - 1][iv] || (isCurSolid && !solid[iu - 1][iv]);
                    boolean emitRight = iu == stepsU - 1 || !present[iu + 1][iv] || (isCurSolid && !solid[iu + 1][iv]);
                    boolean emitTop = iv == 0 || !present[iu][iv - 1] || (isCurSolid && !solid[iu][iv - 1]);
                    boolean emitBottom = iv == stepsV - 1 || !present[iu][iv + 1] || (isCurSolid && !solid[iu][iv + 1]);

                    if (hasTransparent || emitLeft || emitRight || emitTop || emitBottom) {
                        addOrientedQuad(
                            buckets[backFace.ordinal()], backFace,
                            x00 + ix, y00 + iy, z00 + iz,
                            x10 + ix, y10 + iy, z10 + iz,
                            x11 + ix, y11 + iy, z11 + iz,
                            x01 + ix, y01 + iy, z01 + iz,
                            u0, v0, u1, v1
                        );
                    }

                    if (emitLeft) {
                        addSideQuad(buckets, frontFace,
                            x00 + ox, y00 + oy, z00 + oz,
                            x00 + ix, y00 + iy, z00 + iz,
                            x01 + ix, y01 + iy, z01 + iz,
                            x01 + ox, y01 + oy, z01 + oz,
                            u0, v0, u1, v1);
                    }
                    if (emitRight) {
                        addSideQuad(buckets, frontFace,
                            x11 + ox, y11 + oy, z11 + oz,
                            x11 + ix, y11 + iy, z11 + iz,
                            x10 + ix, y10 + iy, z10 + iz,
                            x10 + ox, y10 + oy, z10 + oz,
                            u0, v0, u1, v1);
                    }
                    if (emitTop) {
                        addSideQuad(buckets, frontFace,
                            x10 + ox, y10 + oy, z10 + oz,
                            x10 + ix, y10 + iy, z10 + iz,
                            x00 + ix, y00 + iy, z00 + iz,
                            x00 + ox, y00 + oy, z00 + oz,
                            u0, v0, u1, v1);
                    }
                    if (emitBottom) {
                        addSideQuad(buckets, frontFace,
                            x01 + ox, y01 + oy, z01 + oz,
                            x01 + ix, y01 + iy, z01 + iz,
                            x11 + ix, y11 + iy, z11 + iz,
                            x11 + ox, y11 + oy, z11 + oz,
                            u0, v0, u1, v1);
                    }
                }
            }
        }

        int totalQuads = 0;
        for (int f = 0; f < 6; f++) {
            totalQuads += buckets[f].size();
        }
        if (totalQuads == 0) {
            return CubeMeshResult.EMPTY;
        }
        float[] flat = new float[totalQuads * FLOATS_PER_QUAD];
        int[] offsets = new int[7];
        int offset = 0;
        for (int f = 0; f < 6; f++) {
            offsets[f] = offset;
            for (float[] q : buckets[f]) {
                System.arraycopy(q, 0, flat, offset, FLOATS_PER_QUAD);
                offset += FLOATS_PER_QUAD;
            }
        }
        offsets[6] = offset;
        return new CubeMeshResult(new VoxelMesh(flat, offsets), false);
    }

    private static void addSideQuad(
            List<float[]>[] buckets, Face excludeFace,
            float ax, float ay, float az,
            float bx, float by, float bz,
            float cx, float cy, float cz,
            float dx, float dy, float dz,
            float u0, float v0, float u1, float v1
    ) {
        float ux = bx - ax, uy = by - ay, uz = bz - az;
        float vx = cx - ax, vy = cy - ay, vz = cz - az;
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        Face f = faceFromComponents(nx, ny, nz);
        if (f == excludeFace) {
            f = f.opposite();
        }
        addOrientedQuad(buckets[f.ordinal()], f, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, u0, v0, u1, v1);
    }

    private static void addOrientedQuad(
            List<float[]> bucket, Face face,
            float ax, float ay, float az,
            float bx, float by, float bz,
            float cx, float cy, float cz,
            float dx, float dy, float dz,
            float u0, float v0, float u1, float v1
    ) {
        float ux = bx - ax, uy = by - ay, uz = bz - az;
        float vx = cx - ax, vy = cy - ay, vz = cz - az;
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float dot = nx * face.nx + ny * face.ny + nz * face.nz;
        if (dot >= 0.0F) {
            bucket.add(makeQuad(ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, u0, v0, u1, v1));
        } else {
            bucket.add(makeQuad(dx, dy, dz, cx, cy, cz, bx, by, bz, ax, ay, az, u0, v0, u1, v1));
        }
    }

    private static Face faceFromVector(Vector3fc n) {
        return faceFromComponents(n.x(), n.y(), n.z());
    }

    private static Face faceFromComponents(float nx, float ny, float nz) {
        float ax = Math.abs(nx), ay = Math.abs(ny), az = Math.abs(nz);
        if (ay >= ax && ay >= az) {
            return ny < 0.0F ? Face.DOWN : Face.UP;
        } else if (az >= ax) {
            return nz < 0.0F ? Face.NORTH : Face.SOUTH;
        } else {
            return nx < 0.0F ? Face.WEST : Face.EAST;
        }
    }

    private static float bilerp(float v00, float v10, float v01, float v11, float s, float t) {
        float top = v00 + (v10 - v00) * s;
        float bot = v01 + (v11 - v01) * s;
        return top + (bot - top) * t;
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    public static VoxelMesh create3DMesh(
            NativeImage image,
            int width,
            int height,
            int depth,
            int textureU,
            int textureV,
            boolean topPivot,
            float rotationOffset
    ) {
        int texW = image.getWidth();
        int texH = image.getHeight();
        float staticX = -width / 2.0F;
        float staticY = topPivot ? rotationOffset : -height + rotationOffset;
        float staticZ = -depth / 2.0F;

        @SuppressWarnings("unchecked")
        List<float[]>[] buckets = new List[6];
        for (int i = 0; i < 6; i++) {
            buckets[i] = new ArrayList<>(64);
        }

        for (Face face : Face.values()) {
            int sizeU = getSizeU(width, height, depth, face);
            int sizeV = getSizeV(width, height, depth, face);
            for (int u = 0; u < sizeU; u++) {
                for (int v = 0; v < sizeV; v++) {
                    int texPxU = getOnTextureU(textureU, u, width, depth, face);
                    int texPxV = getOnTextureV(textureV, v, depth, face);
                    if (!isPresent(image, texW, texH, texPxU, texPxV)) {
                        continue;
                    }

                    int vx = uvToX(u, v, width, depth, face);
                    int vy = uvToY(u, v, height, face);
                    int vz = uvToZ(u, v, depth, face);
                    boolean solid = isSolid(image, texW, texH, texPxU, texPxV);

                    int hideMask = 0;
                    boolean isOnBorder = false;
                    boolean backsideOverlaps = false;

                    for (Face nb : Face.values()) {
                        if (nb.axis == face.axis) continue;
                        int nvx = vx + nb.sx;
                        int nvy = vy + nb.sy;
                        int nvz = vz + nb.sz;
                        int nu = xyzToU(nvx, nvy, nvz, width, depth, face);
                        int nv = xyzToV(nvx, nvy, nvz, depth, face);
                        if (nu >= 0 && nu < sizeU && nv >= 0 && nv < sizeV) {
                            int ntu = getOnTextureU(textureU, nu, width, depth, face);
                            int ntv = getOnTextureV(textureV, nv, depth, face);
                            if (isPresent(image, texW, texH, ntu, ntv)) {
                                if (!solid || isSolid(image, texW, texH, ntu, ntv)) {
                                    hideMask |= (1 << nb.ordinal());
                                }
                            } else {
                                int fvx = nvx + nb.sx;
                                int fvy = nvy + nb.sy;
                                int fvz = nvz + nb.sz;
                                int fu = xyzToU(fvx, fvy, fvz, width, depth, face);
                                int fv = xyzToV(fvx, fvy, fvz, depth, face);
                                if (!(fu >= 0 && fu < sizeU && fv >= 0 && fv < sizeV)) {
                                    int fnu = xyzToU(fvx, fvy, fvz, width, depth, nb);
                                    int fnv = xyzToV(fvx, fvy, fvz, depth, nb);
                                    int fntu = getOnTextureU(textureU, fnu, width, depth, nb);
                                    int fntv = getOnTextureV(textureV, fnv, depth, nb);
                                    if (isPresent(image, texW, texH, fntu, fntv)
                                            && (!solid || isSolid(image, texW, texH, fntu, fntv))) {
                                        hideMask |= (1 << nb.ordinal());
                                    }
                                }
                            }
                        } else {
                            isOnBorder = true;
                            int bu = xyzToU(vx, vy, vz, width, depth, nb);
                            int bv = xyzToV(vx, vy, vz, depth, nb);
                            int btu = getOnTextureU(textureU, bu, width, depth, nb);
                            int btv = getOnTextureV(textureV, bv, depth, nb);
                            if (isPresent(image, texW, texH, btu, btv)) {
                                backsideOverlaps = true;
                                hideMask |= (1 << nb.ordinal());
                            } else {
                                int du = xyzToU(vx - face.sx, vy - face.sy, vz - face.sz, width, depth, nb);
                                int dv = xyzToV(vx - face.sx, vy - face.sy, vz - face.sz, depth, nb);
                                int dtu = getOnTextureU(textureU, du, width, depth, nb);
                                int dtv = getOnTextureV(textureV, dv, depth, nb);
                                if (isPresent(image, texW, texH, dtu, dtv)) {
                                    backsideOverlaps = true;
                                }
                            }
                        }
                    }

                    if (!isOnBorder || backsideOverlaps) {
                        hideMask |= (1 << face.opposite().ordinal());
                    }

                    emitVoxelCube(buckets, staticX + vx, staticY + vy, staticZ + vz, texPxU, texPxV, texW, texH, hideMask);
                }
            }
        }

        int totalQuads = 0;
        for (int f = 0; f < 6; f++) {
            totalQuads += buckets[f].size();
        }
        if (totalQuads == 0) {
            return EMPTY;
        }
        float[] flat = new float[totalQuads * FLOATS_PER_QUAD];
        int[] offsets = new int[7];
        int offset = 0;
        for (int f = 0; f < 6; f++) {
            offsets[f] = offset;
            for (float[] q : buckets[f]) {
                System.arraycopy(q, 0, flat, offset, FLOATS_PER_QUAD);
                offset += FLOATS_PER_QUAD;
            }
        }
        offsets[6] = offset;
        return new VoxelMesh(flat, offsets);
    }

    private static void emitVoxelCube(
            List<float[]>[] buckets, float x, float y, float z,
            int u, int v, int texW, int texH, int hideMask
    ) {
        float x0 = x / 16.0F;
        float y0 = y / 16.0F;
        float z0 = z / 16.0F;
        float x1 = (x + 1.0F) / 16.0F;
        float y1 = (y + 1.0F) / 16.0F;
        float z1 = (z + 1.0F) / 16.0F;

        float u0 = (u + UV_EPS) / texW;
        float v0 = (v + UV_EPS) / texH;
        float u1 = (u + 1.0F - UV_EPS) / texW;
        float v1 = (v + 1.0F - UV_EPS) / texH;

        if ((hideMask & (1 << Face.DOWN.ordinal())) == 0) {
            buckets[Face.DOWN.ordinal()].add(makeQuad(x1, y0, z1, x0, y0, z1, x0, y0, z0, x1, y0, z0, u0, v0, u1, v1));
        }
        if ((hideMask & (1 << Face.UP.ordinal())) == 0) {
            buckets[Face.UP.ordinal()].add(makeQuad(x1, y1, z0, x0, y1, z0, x0, y1, z1, x1, y1, z1, u0, v0, u1, v1));
        }
        if ((hideMask & (1 << Face.NORTH.ordinal())) == 0) {
            buckets[Face.NORTH.ordinal()].add(makeQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, u0, v0, u1, v1));
        }
        if ((hideMask & (1 << Face.SOUTH.ordinal())) == 0) {
            buckets[Face.SOUTH.ordinal()].add(makeQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, u0, v0, u1, v1));
        }
        if ((hideMask & (1 << Face.WEST.ordinal())) == 0) {
            buckets[Face.WEST.ordinal()].add(makeQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, u0, v0, u1, v1));
        }
        if ((hideMask & (1 << Face.EAST.ordinal())) == 0) {
            buckets[Face.EAST.ordinal()].add(makeQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, u0, v0, u1, v1));
        }
    }

    private static float[] makeQuad(
            float ax, float ay, float az,
            float bx, float by, float bz,
            float cx, float cy, float cz,
            float dx, float dy, float dz,
            float u0, float v0, float u1, float v1
    ) {
        return new float[]{
                ax, ay, az, u1, v0,
                bx, by, bz, u0, v0,
                cx, cy, cz, u0, v1,
                dx, dy, dz, u1, v1
        };
    }

    private static boolean isPresent(NativeImage img, int w, int h, int u, int v) {
        if (u < 0 || v < 0 || u >= w || v >= h) return false;
        return ((img.getPixel(u, v) >>> 24) & 0xFF) != 0;
    }

    private static boolean isSolid(NativeImage img, int w, int h, int u, int v) {
        if (u < 0 || v < 0 || u >= w || v >= h) return false;
        return ((img.getPixel(u, v) >>> 24) & 0xFF) == 255;
    }

    private static int getSizeU(int width, int height, int depth, Face face) {
        return (face == Face.DOWN || face == Face.UP || face == Face.NORTH || face == Face.SOUTH) ? width : depth;
    }

    private static int getSizeV(int width, int height, int depth, Face face) {
        return (face == Face.DOWN || face == Face.UP) ? depth : height;
    }

    private static int getOnTextureU(int texU, int onU, int width, int depth, Face face) {
        return switch (face) {
            case DOWN, NORTH -> texU + depth + onU;
            case UP -> texU + width + depth + onU;
            case SOUTH -> texU + depth + width + depth + onU;
            case WEST -> texU + onU;
            case EAST -> texU + depth + width + onU;
        };
    }

    private static int getOnTextureV(int texV, int onV, int depth, Face face) {
        return (face == Face.DOWN || face == Face.UP) ? (texV + onV) : (texV + depth + onV);
    }

    private static int uvToX(int u, int v, int width, int depth, Face face) {
        return switch (face) {
            case DOWN, UP, NORTH -> u;
            case SOUTH -> width - 1 - u;
            case WEST -> 0;
            case EAST -> width - 1;
        };
    }

    private static int uvToY(int u, int v, int height, Face face) {
        return switch (face) {
            case DOWN -> 0;
            case UP -> height - 1;
            default -> v;
        };
    }

    private static int uvToZ(int u, int v, int depth, Face face) {
        return switch (face) {
            case DOWN, UP -> depth - 1 - v;
            case NORTH -> 0;
            case SOUTH -> depth - 1;
            case WEST -> depth - 1 - u;
            case EAST -> u;
        };
    }

    private static int xyzToU(int x, int y, int z, int width, int depth, Face face) {
        return switch (face) {
            case DOWN, UP, NORTH -> x;
            case SOUTH -> width - 1 - x;
            case WEST -> depth - 1 - z;
            case EAST -> z;
        };
    }

    private static int xyzToV(int x, int y, int z, int depth, Face face) {
        return (face == Face.DOWN || face == Face.UP) ? (depth - 1 - z) : y;
    }
}
