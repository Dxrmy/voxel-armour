package dev.compat.voxelarmor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class VoxelArmorConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static VoxelArmorConfig instance;

    public boolean enabled = true;
    public boolean enableHelmet = true;
    public boolean enableChestplate = true;
    public boolean enableLeggings = true;
    public boolean enableBoots = true;
    public boolean enableOuterLayer = true;
    public boolean enableBabyMobArmor = true;

    public float headScaleX = 1.12F, headScaleY = 1.12F, headScaleZ = 1.12F;
    public float chestScaleX = 1.12F, chestScaleY = 1.12F, chestScaleZ = 1.12F;
    public float legsScaleX = 1.08F, legsScaleY = 1.08F, legsScaleZ = 1.08F;
    public float bootsScaleX = 1.14F, bootsScaleY = 1.14F, bootsScaleZ = 1.14F;
    public float outerScaleX = 1.06F, outerScaleY = 1.06F, outerScaleZ = 1.06F;
    public float babyMobScaleX = 1.06F, babyMobScaleY = 1.06F, babyMobScaleZ = 1.06F;

    public float headOffsetX = 0.0F, headOffsetY = 0.0F, headOffsetZ = 0.0F;
    public float chestOffsetX = 0.0F, chestOffsetY = 0.0F, chestOffsetZ = 0.0F;
    public float legsOffsetX = 0.0F, legsOffsetY = 0.0F, legsOffsetZ = 0.0F;
    public float bootsOffsetX = 0.0F, bootsOffsetY = 0.0F, bootsOffsetZ = 0.0F;
    public float outerOffsetX = 0.0F, outerOffsetY = 0.0F, outerOffsetZ = 0.0F;
    public float babyMobOffsetX = 0.0F, babyMobOffsetY = 0.0F, babyMobOffsetZ = 0.0F;

    public String previewArmorMaterial = "DIAMOND";

    public static VoxelArmorConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static Path getConfigPath() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("voxel-armor.json");
    }

    public static VoxelArmorConfig load() {
        Path path = getConfigPath();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                VoxelArmorConfig loaded = GSON.fromJson(reader, VoxelArmorConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    return loaded;
                }
            } catch (Exception ignored) {
            }
        }
        VoxelArmorConfig defaults = new VoxelArmorConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        clamp();
        Path path = getConfigPath();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }

    public void resetToDefaults() {
        this.enabled = true;
        this.enableHelmet = true;
        this.enableChestplate = true;
        this.enableLeggings = true;
        this.enableBoots = true;
        this.enableOuterLayer = true;
        this.enableBabyMobArmor = true;
        this.headScaleX = 1.12F; this.headScaleY = 1.12F; this.headScaleZ = 1.12F;
        this.chestScaleX = 1.12F; this.chestScaleY = 1.12F; this.chestScaleZ = 1.12F;
        this.legsScaleX = 1.08F; this.legsScaleY = 1.08F; this.legsScaleZ = 1.08F;
        this.bootsScaleX = 1.14F; this.bootsScaleY = 1.14F; this.bootsScaleZ = 1.14F;
        this.outerScaleX = 1.06F; this.outerScaleY = 1.06F; this.outerScaleZ = 1.06F;
        this.babyMobScaleX = 1.06F; this.babyMobScaleY = 1.06F; this.babyMobScaleZ = 1.06F;
        this.headOffsetX = 0.0F; this.headOffsetY = 0.0F; this.headOffsetZ = 0.0F;
        this.chestOffsetX = 0.0F; this.chestOffsetY = 0.0F; this.chestOffsetZ = 0.0F;
        this.legsOffsetX = 0.0F; this.legsOffsetY = 0.0F; this.legsOffsetZ = 0.0F;
        this.bootsOffsetX = 0.0F; this.bootsOffsetY = 0.0F; this.bootsOffsetZ = 0.0F;
        this.outerOffsetX = 0.0F; this.outerOffsetY = 0.0F; this.outerOffsetZ = 0.0F;
        this.babyMobOffsetX = 0.0F; this.babyMobOffsetY = 0.0F; this.babyMobOffsetZ = 0.0F;
        this.previewArmorMaterial = "DIAMOND";
    }

    private void clamp() {
        this.headScaleX = clampRange(this.headScaleX, 1.00F, 1.40F);
        this.headScaleY = clampRange(this.headScaleY, 1.00F, 1.40F);
        this.headScaleZ = clampRange(this.headScaleZ, 1.00F, 1.40F);
        this.chestScaleX = clampRange(this.chestScaleX, 1.00F, 1.40F);
        this.chestScaleY = clampRange(this.chestScaleY, 1.00F, 1.40F);
        this.chestScaleZ = clampRange(this.chestScaleZ, 1.00F, 1.40F);
        this.legsScaleX = clampRange(this.legsScaleX, 1.00F, 1.40F);
        this.legsScaleY = clampRange(this.legsScaleY, 1.00F, 1.40F);
        this.legsScaleZ = clampRange(this.legsScaleZ, 1.00F, 1.40F);
        this.bootsScaleX = clampRange(this.bootsScaleX, 1.00F, 1.40F);
        this.bootsScaleY = clampRange(this.bootsScaleY, 1.00F, 1.40F);
        this.bootsScaleZ = clampRange(this.bootsScaleZ, 1.00F, 1.40F);
        this.outerScaleX = clampRange(this.outerScaleX, 1.00F, 1.40F);
        this.outerScaleY = clampRange(this.outerScaleY, 1.00F, 1.40F);
        this.outerScaleZ = clampRange(this.outerScaleZ, 1.00F, 1.40F);
        this.babyMobScaleX = clampRange(this.babyMobScaleX, 1.00F, 1.40F);
        this.babyMobScaleY = clampRange(this.babyMobScaleY, 1.00F, 1.40F);
        this.babyMobScaleZ = clampRange(this.babyMobScaleZ, 1.00F, 1.40F);
        this.headOffsetX = clampRange(this.headOffsetX, -3.0F, 3.0F);
        this.headOffsetY = clampRange(this.headOffsetY, -3.0F, 3.0F);
        this.headOffsetZ = clampRange(this.headOffsetZ, -3.0F, 3.0F);
        this.chestOffsetX = clampRange(this.chestOffsetX, -3.0F, 3.0F);
        this.chestOffsetY = clampRange(this.chestOffsetY, -3.0F, 3.0F);
        this.chestOffsetZ = clampRange(this.chestOffsetZ, -3.0F, 3.0F);
        this.legsOffsetX = clampRange(this.legsOffsetX, -3.0F, 3.0F);
        this.legsOffsetY = clampRange(this.legsOffsetY, -3.0F, 3.0F);
        this.legsOffsetZ = clampRange(this.legsOffsetZ, -3.0F, 3.0F);
        this.bootsOffsetX = clampRange(this.bootsOffsetX, -3.0F, 3.0F);
        this.bootsOffsetY = clampRange(this.bootsOffsetY, -3.0F, 3.0F);
        this.bootsOffsetZ = clampRange(this.bootsOffsetZ, -3.0F, 3.0F);
        this.outerOffsetX = clampRange(this.outerOffsetX, -3.0F, 3.0F);
        this.outerOffsetY = clampRange(this.outerOffsetY, -3.0F, 3.0F);
        this.outerOffsetZ = clampRange(this.outerOffsetZ, -3.0F, 3.0F);
        this.babyMobOffsetX = clampRange(this.babyMobOffsetX, -3.0F, 3.0F);
        this.babyMobOffsetY = clampRange(this.babyMobOffsetY, -3.0F, 3.0F);
        this.babyMobOffsetZ = clampRange(this.babyMobOffsetZ, -3.0F, 3.0F);
        if (this.previewArmorMaterial == null || this.previewArmorMaterial.isEmpty()) {
            this.previewArmorMaterial = "DIAMOND";
        }
    }

    private static float clampRange(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
