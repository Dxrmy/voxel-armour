package dev.compat.voxelarmor.gui;

import dev.compat.voxelarmor.VoxelArmorConfig;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class VoxelArmorConfigScreen extends Screen {
    private static final String[] PREVIEW_MATERIALS = new String[]{"DIAMOND", "NETHERITE", "GOLD", "IRON", "COPPER", "CHAINMAIL", "LEATHER", "EQUIPPED"};
    private static final String[] PREVIEW_MOBS = new String[]{"PLAYER", "ZOMBIE", "BABY_ZOMBIE", "SKELETON", "BABY_SKELETON"};
    private static final String[] OFFSET_PARTS = new String[]{"HELMET", "OUTER_LAYER", "CHESTPLATE", "LEGGINGS", "BOOTS", "BABY_MOB"};
    private final Screen parent;
    private ArmorPreviewWidget previewWidget;
    private String selectedMob = "PLAYER";
    private boolean showOffsetsPage = false;
    private String selectedOffsetPart = "HELMET";

    public VoxelArmorConfigScreen(Screen var1) {
        super(Component.literal("Voxel Armor"));
        this.parent = var1;
    }

    protected void init() {
        VoxelArmorConfig var1 = VoxelArmorConfig.get();
        int var3 = 200;
        int var2 = Math.max(24, this.width / 4 - var3 / 2);
        byte var4 = 17;
        byte var5 = 19;
        int var6 = 26;
        this.addRenderableWidget(
            CycleButton.<Boolean>builder(var0 -> var0 ? Component.literal("Offsets & Scale") : Component.literal("General"), () -> this.showOffsetsPage)
                .withValues(new Boolean[]{Boolean.FALSE, Boolean.TRUE})
                .create(var2, var6, var3, var4, Component.literal("Page"), (var1x, var2x) -> {
                    this.showOffsetsPage = var2x;
                    this.rebuildWidgets();
                })
        );
        var6 += var5 + 2;
        if (!this.showOffsetsPage) {
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enabled)
                    .create(var2, var6, var3, var4, Component.literal("3D Voxel Armor"), (var1x, var2x) -> var1.enabled = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableHelmet)
                    .create(var2, var6, var3, var4, Component.literal("3D Helmet"), (var1x, var2x) -> var1.enableHelmet = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableChestplate)
                    .create(var2, var6, var3, var4, Component.literal("3D Chestplate"), (var1x, var2x) -> var1.enableChestplate = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableLeggings)
                    .create(var2, var6, var3, var4, Component.literal("3D Leggings"), (var1x, var2x) -> var1.enableLeggings = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableBoots)
                    .create(var2, var6, var3, var4, Component.literal("3D Boots"), (var1x, var2x) -> var1.enableBoots = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableOuterLayer)
                    .create(var2, var6, var3, var4, Component.literal("3D Outer Layer"), (var1x, var2x) -> var1.enableOuterLayer = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableBabyMobArmor)
                    .create(var2, var6, var3, var4, Component.literal("3D Baby Mobs"), (var1x, var2x) -> var1.enableBabyMobArmor = var2x)
            );
            var6 += var5;
            this.addRenderableWidget(
                CycleButton.onOffBuilder(var1.enableAnimalArmor)
                    .create(var2, var6, var3, var4, Component.literal("3D Animal Armor"), (var1x, var2x) -> var1.enableAnimalArmor = var2x)
            );
        } else {
            this.addRenderableWidget(
                CycleButton.<String>builder(var0 -> Component.literal(formatName(var0)), () -> this.selectedOffsetPart)
                    .withValues(OFFSET_PARTS)
                    .create(var2, var6, var3, var4, Component.literal("Part"), (var1x, var2x) -> {
                        this.selectedOffsetPart = var2x;
                        this.rebuildWidgets();
                    })
            );
            var6 += var5 + 2;
            this.addRenderableWidget(
                new VoxelArmorConfigScreen.FloatSlider(
                    var2, var6, var3, var4, "Offset X (px)", -3.0F, 3.0F, () -> this.getOffset(var1, 0), var2x -> this.setOffset(var1, 0, var2x)
                )
            );
            var6 += var5;
            this.addRenderableWidget(
                new VoxelArmorConfigScreen.FloatSlider(
                    var2, var6, var3, var4, "Offset Y (px)", -3.0F, 3.0F, () -> this.getOffset(var1, 1), var2x -> this.setOffset(var1, 1, var2x)
                )
            );
            var6 += var5;
            this.addRenderableWidget(
                new VoxelArmorConfigScreen.FloatSlider(
                    var2, var6, var3, var4, "Offset Z (px)", -3.0F, 3.0F, () -> this.getOffset(var1, 2), var2x -> this.setOffset(var1, 2, var2x)
                )
            );
            var6 += var5;
            this.addRenderableWidget(
                new VoxelArmorConfigScreen.FloatSlider(
                    var2, var6, var3, var4, "Scale X", 1.0F, 1.4F, () -> this.getPartScale(var1, 0), var2x -> this.setPartScale(var1, 0, var2x)
                )
            );
            var6 += var5;
            this.addRenderableWidget(
                new VoxelArmorConfigScreen.FloatSlider(
                    var2, var6, var3, var4, "Scale Y", 1.0F, 1.4F, () -> this.getPartScale(var1, 1), var2x -> this.setPartScale(var1, 1, var2x)
                )
            );
            var6 += var5;
            this.addRenderableWidget(
                new VoxelArmorConfigScreen.FloatSlider(
                    var2, var6, var3, var4, "Scale Z", 1.0F, 1.4F, () -> this.getPartScale(var1, 2), var2x -> this.setPartScale(var1, 2, var2x)
                )
            );
            var6 += var5 + 2;
            this.addRenderableWidget(Button.builder(Component.literal("Reset Part"), var2x -> {
                this.setOffset(var1, 0, 0.0F);
                this.setOffset(var1, 1, 0.0F);
                this.setOffset(var1, 2, 0.0F);
                this.resetPartScale(var1);
                this.rebuildWidgets();
            }).bounds(var2, var6, var3, var4).build());
        }

        int rightStart = this.width / 2 + 12;
        int availRight = this.width - rightStart - 24;
        if (availRight >= 120) {
            int pw = Math.min(200, availRight);
            int px = rightStart + (availRight - pw) / 2;
            int py = 28;
            int ph = Math.max(120, this.height - 114);
            float pScale = Math.max(34.0F, Math.min(64.0F, ph * 0.34F));
            this.previewWidget = new ArmorPreviewWidget(px, py, pw, ph, pScale);
            this.previewWidget.setPreviewMob(this.selectedMob);
            this.addRenderableWidget(this.previewWidget);
            this.addRenderableWidget(
                CycleButton.<String>builder(var0 -> Component.literal(formatName(var0)), () -> this.selectedMob)
                    .withValues(PREVIEW_MOBS)
                    .create(px, py + ph + 5, pw, var4, Component.literal("Preview Mob"), (var1x, var2x) -> {
                        this.selectedMob = var2x;
                        if (this.previewWidget != null) {
                            this.previewWidget.setPreviewMob(var2x);
                        }
                    })
            );
            this.addRenderableWidget(
                CycleButton.<String>builder(var0 -> Component.literal(formatName(var0)), () -> var1.previewArmorMaterial)
                    .withValues(PREVIEW_MATERIALS)
                    .create(px, py + ph + 26, pw, var4, Component.literal("Preview Armor"), (var1x, var2x) -> var1.previewArmorMaterial = var2x)
            );
        }

        int var12 = this.height - 26;
        byte var13 = 96;
        int var14 = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Reset"), var2x -> {
            var1.resetToDefaults();
            this.selectedMob = "PLAYER";
            if (this.previewWidget != null) {
                this.previewWidget.setPreviewMob("PLAYER");
                this.previewWidget.resetRotation();
            }
            this.rebuildWidgets();
        }).bounds(var14 - var13 - 6, var12, var13, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, var1x -> this.onClose()).bounds(var14 + 6, var12, var13, 20).build());
    }

    private float getOffset(VoxelArmorConfig var1, int var2) {
        return switch (this.selectedOffsetPart) {
            case "HELMET" -> var2 == 0 ? var1.headOffsetX : (var2 == 1 ? var1.headOffsetY : var1.headOffsetZ);
            case "OUTER_LAYER" -> var2 == 0 ? var1.outerOffsetX : (var2 == 1 ? var1.outerOffsetY : var1.outerOffsetZ);
            case "CHESTPLATE" -> var2 == 0 ? var1.chestOffsetX : (var2 == 1 ? var1.chestOffsetY : var1.chestOffsetZ);
            case "LEGGINGS" -> var2 == 0 ? var1.legsOffsetX : (var2 == 1 ? var1.legsOffsetY : var1.legsOffsetZ);
            case "BOOTS" -> var2 == 0 ? var1.bootsOffsetX : (var2 == 1 ? var1.bootsOffsetY : var1.bootsOffsetZ);
            default -> var2 == 0 ? var1.babyMobOffsetX : (var2 == 1 ? var1.babyMobOffsetY : var1.babyMobOffsetZ);
        };
    }

    private void setOffset(VoxelArmorConfig var1, int var2, float var3) {
        switch (this.selectedOffsetPart) {
            case "HELMET":
                if (var2 == 0) {
                    var1.headOffsetX = var3;
                } else if (var2 == 1) {
                    var1.headOffsetY = var3;
                } else {
                    var1.headOffsetZ = var3;
                }
                break;
            case "OUTER_LAYER":
                if (var2 == 0) {
                    var1.outerOffsetX = var3;
                } else if (var2 == 1) {
                    var1.outerOffsetY = var3;
                } else {
                    var1.outerOffsetZ = var3;
                }
                break;
            case "CHESTPLATE":
                if (var2 == 0) {
                    var1.chestOffsetX = var3;
                } else if (var2 == 1) {
                    var1.chestOffsetY = var3;
                } else {
                    var1.chestOffsetZ = var3;
                }
                break;
            case "LEGGINGS":
                if (var2 == 0) {
                    var1.legsOffsetX = var3;
                } else if (var2 == 1) {
                    var1.legsOffsetY = var3;
                } else {
                    var1.legsOffsetZ = var3;
                }
                break;
            case "BOOTS":
                if (var2 == 0) {
                    var1.bootsOffsetX = var3;
                } else if (var2 == 1) {
                    var1.bootsOffsetY = var3;
                } else {
                    var1.bootsOffsetZ = var3;
                }
                break;
            default:
                if (var2 == 0) {
                    var1.babyMobOffsetX = var3;
                } else if (var2 == 1) {
                    var1.babyMobOffsetY = var3;
                } else {
                    var1.babyMobOffsetZ = var3;
                }
        }
    }

    private float getPartScale(VoxelArmorConfig var1, int var2) {
        return switch (this.selectedOffsetPart) {
            case "HELMET" -> var2 == 0 ? var1.headScaleX : (var2 == 1 ? var1.headScaleY : var1.headScaleZ);
            case "OUTER_LAYER" -> var2 == 0 ? var1.outerScaleX : (var2 == 1 ? var1.outerScaleY : var1.outerScaleZ);
            case "CHESTPLATE" -> var2 == 0 ? var1.chestScaleX : (var2 == 1 ? var1.chestScaleY : var1.chestScaleZ);
            case "LEGGINGS" -> var2 == 0 ? var1.legsScaleX : (var2 == 1 ? var1.legsScaleY : var1.legsScaleZ);
            case "BOOTS" -> var2 == 0 ? var1.bootsScaleX : (var2 == 1 ? var1.bootsScaleY : var1.bootsScaleZ);
            default -> var2 == 0 ? var1.babyMobScaleX : (var2 == 1 ? var1.babyMobScaleY : var1.babyMobScaleZ);
        };
    }

    private void setPartScale(VoxelArmorConfig var1, int var2, float var3) {
        switch (this.selectedOffsetPart) {
            case "HELMET":
                if (var2 == 0) {
                    var1.headScaleX = var3;
                } else if (var2 == 1) {
                    var1.headScaleY = var3;
                } else {
                    var1.headScaleZ = var3;
                }
                break;
            case "OUTER_LAYER":
                if (var2 == 0) {
                    var1.outerScaleX = var3;
                } else if (var2 == 1) {
                    var1.outerScaleY = var3;
                } else {
                    var1.outerScaleZ = var3;
                }
                break;
            case "CHESTPLATE":
                if (var2 == 0) {
                    var1.chestScaleX = var3;
                } else if (var2 == 1) {
                    var1.chestScaleY = var3;
                } else {
                    var1.chestScaleZ = var3;
                }
                break;
            case "LEGGINGS":
                if (var2 == 0) {
                    var1.legsScaleX = var3;
                } else if (var2 == 1) {
                    var1.legsScaleY = var3;
                } else {
                    var1.legsScaleZ = var3;
                }
                break;
            case "BOOTS":
                if (var2 == 0) {
                    var1.bootsScaleX = var3;
                } else if (var2 == 1) {
                    var1.bootsScaleY = var3;
                } else {
                    var1.bootsScaleZ = var3;
                }
                break;
            default:
                if (var2 == 0) {
                    var1.babyMobScaleX = var3;
                } else if (var2 == 1) {
                    var1.babyMobScaleY = var3;
                } else {
                    var1.babyMobScaleZ = var3;
                }
        }
    }

    private void resetPartScale(VoxelArmorConfig var1) {
        switch (this.selectedOffsetPart) {
            case "HELMET":
                var1.headScaleX = 1.12F;
                var1.headScaleY = 1.12F;
                var1.headScaleZ = 1.12F;
                break;
            case "OUTER_LAYER":
                var1.outerScaleX = 1.06F;
                var1.outerScaleY = 1.06F;
                var1.outerScaleZ = 1.06F;
                break;
            case "CHESTPLATE":
                var1.chestScaleX = 1.12F;
                var1.chestScaleY = 1.12F;
                var1.chestScaleZ = 1.12F;
                break;
            case "LEGGINGS":
                var1.legsScaleX = 1.08F;
                var1.legsScaleY = 1.08F;
                var1.legsScaleZ = 1.08F;
                break;
            case "BOOTS":
                var1.bootsScaleX = 1.14F;
                var1.bootsScaleY = 1.14F;
                var1.bootsScaleZ = 1.14F;
                break;
            default:
                var1.babyMobScaleX = 1.06F;
                var1.babyMobScaleY = 1.06F;
                var1.babyMobScaleZ = 1.06F;
        }
    }

    public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
        super.extractRenderState(var1, var2, var3, var4);
        var1.centeredText(this.font, this.title, this.width / 2, 10, -1);
    }

    public void onClose() {
        VoxelArmorConfig.get().save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private static String formatName(String var0) {
        if (var0 != null && !var0.isEmpty()) {
            String var1 = var0.toLowerCase(Locale.ROOT);
            return Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
        } else {
            return "";
        }
    }

    private static final class FloatSlider extends AbstractSliderButton {
        private final String label;
        private final float min;
        private final float max;
        private final Consumer<Float> setter;

        FloatSlider(int var1, int var2, int var3, int var4, String var5, float var6, float var7, Supplier<Float> var8, Consumer<Float> var9) {
            super(var1, var2, var3, var4, CommonComponents.EMPTY, ((Float)var8.get() - var6) / (var7 - var6));
            this.label = var5;
            this.min = var6;
            this.max = var7;
            this.setter = var9;
            this.updateMessage();
        }

        protected void updateMessage() {
            float var1 = this.min + (float)this.value * (this.max - this.min);
            var1 = Math.round(var1 * 100.0F) / 100.0F;
            this.setMessage(Component.literal(String.format(Locale.ROOT, "%s: %.2f", this.label, var1)));
        }

        protected void applyValue() {
            float var1 = this.min + (float)this.value * (this.max - this.min);
            var1 = Math.round(var1 * 100.0F) / 100.0F;
            this.setter.accept(var1);
        }
    }
}
