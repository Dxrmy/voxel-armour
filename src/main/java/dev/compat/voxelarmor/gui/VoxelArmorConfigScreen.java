package dev.compat.voxelarmor.gui;

import dev.compat.voxelarmor.VoxelArmorConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class VoxelArmorConfigScreen extends Screen {
    private static final String[] PREVIEW_MATERIALS = {
        "DIAMOND", "NETHERITE", "GOLD", "IRON", "CHAINMAIL", "LEATHER", "EQUIPPED"
    };
    private static final String[] PREVIEW_MOBS = {
        "PLAYER", "ZOMBIE", "BABY_ZOMBIE", "SKELETON", "BABY_SKELETON"
    };
    private static final String[] OFFSET_PARTS = {
        "HELMET", "OUTER_LAYER", "CHESTPLATE", "LEGGINGS", "BOOTS", "BABY_MOB"
    };

    private final Screen parent;
    private ArmorPreviewWidget previewWidget;
    private String selectedMob = "PLAYER";
    private boolean showOffsetsPage = false;
    private String selectedOffsetPart = "HELMET";

    public VoxelArmorConfigScreen(Screen parent) {
        super(Component.literal("Voxel Armor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        VoxelArmorConfig cfg = VoxelArmorConfig.get();

        int leftMargin = Math.max(16, this.width / 2 - 210);
        int colWidth = Math.min(200, Math.max(150, (this.width / 2) - leftMargin - 12));
        int rowHeight = 17;
        int rowGap = 19;
        int y = 26;

        addRenderableWidget(CycleButton.<Boolean>builder(
                val -> val ? Component.literal("Offsets & Scale") : Component.literal("General"),
                () -> this.showOffsetsPage
            )
            .withValues(Boolean.FALSE, Boolean.TRUE)
            .create(leftMargin, y, colWidth, rowHeight, Component.literal("Page"), (btn, val) -> {
                this.showOffsetsPage = val;
                this.rebuildWidgets();
            }));
        y += rowGap + 2;

        if (!this.showOffsetsPage) {
            addRenderableWidget(CycleButton.onOffBuilder(cfg.enabled)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Voxel Armor"), (btn, val) -> cfg.enabled = val));
            y += rowGap;

            addRenderableWidget(CycleButton.onOffBuilder(cfg.enableHelmet)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Helmet"), (btn, val) -> cfg.enableHelmet = val));
            y += rowGap;

            addRenderableWidget(CycleButton.onOffBuilder(cfg.enableChestplate)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Chestplate"), (btn, val) -> cfg.enableChestplate = val));
            y += rowGap;

            addRenderableWidget(CycleButton.onOffBuilder(cfg.enableLeggings)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Leggings"), (btn, val) -> cfg.enableLeggings = val));
            y += rowGap;

            addRenderableWidget(CycleButton.onOffBuilder(cfg.enableBoots)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Boots"), (btn, val) -> cfg.enableBoots = val));
            y += rowGap;

            addRenderableWidget(CycleButton.onOffBuilder(cfg.enableOuterLayer)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Outer Layer"), (btn, val) -> cfg.enableOuterLayer = val));
            y += rowGap;

            addRenderableWidget(CycleButton.onOffBuilder(cfg.enableBabyMobArmor)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("3D Baby Mobs"), (btn, val) -> cfg.enableBabyMobArmor = val));
        } else {
            addRenderableWidget(CycleButton.<String>builder(
                    p -> Component.literal(formatName(p)),
                    () -> this.selectedOffsetPart
                )
                .withValues(OFFSET_PARTS)
                .create(leftMargin, y, colWidth, rowHeight, Component.literal("Part"), (btn, val) -> {
                    this.selectedOffsetPart = val;
                    this.rebuildWidgets();
                }));
            y += rowGap + 2;

            addRenderableWidget(new FloatSlider(leftMargin, y, colWidth, rowHeight,
                "Offset X (px)", -3.00F, 3.00F, () -> getOffset(cfg, 0), v -> setOffset(cfg, 0, v)));
            y += rowGap;

            addRenderableWidget(new FloatSlider(leftMargin, y, colWidth, rowHeight,
                "Offset Y (px)", -3.00F, 3.00F, () -> getOffset(cfg, 1), v -> setOffset(cfg, 1, v)));
            y += rowGap;

            addRenderableWidget(new FloatSlider(leftMargin, y, colWidth, rowHeight,
                "Offset Z (px)", -3.00F, 3.00F, () -> getOffset(cfg, 2), v -> setOffset(cfg, 2, v)));
            y += rowGap;

            addRenderableWidget(new FloatSlider(leftMargin, y, colWidth, rowHeight,
                "Scale X", 1.00F, 1.40F, () -> getPartScale(cfg, 0), v -> setPartScale(cfg, 0, v)));
            y += rowGap;

            addRenderableWidget(new FloatSlider(leftMargin, y, colWidth, rowHeight,
                "Scale Y", 1.00F, 1.40F, () -> getPartScale(cfg, 1), v -> setPartScale(cfg, 1, v)));
            y += rowGap;

            addRenderableWidget(new FloatSlider(leftMargin, y, colWidth, rowHeight,
                "Scale Z", 1.00F, 1.40F, () -> getPartScale(cfg, 2), v -> setPartScale(cfg, 2, v)));
            y += rowGap + 2;

            addRenderableWidget(Button.builder(Component.literal("Reset Part"), btn -> {
                setOffset(cfg, 0, 0.0F);
                setOffset(cfg, 1, 0.0F);
                setOffset(cfg, 2, 0.0F);
                resetPartScale(cfg);
                this.rebuildWidgets();
            }).bounds(leftMargin, y, colWidth, rowHeight).build());
        }

        // Right column: Live 3D Preview + Mob Switcher + Armor Switcher
        int previewX = leftMargin + colWidth + 16;
        int previewW = Math.min(200, Math.max(130, this.width - previewX - 16));
        int previewY = 28;
        int previewH = Math.max(120, this.height - 114);
        float previewScale = Math.max(34.0F, Math.min(66.0F, previewH * 0.34F));

        this.previewWidget = new ArmorPreviewWidget(previewX, previewY, previewW, previewH, previewScale);
        this.previewWidget.setPreviewMob(this.selectedMob);
        addRenderableWidget(this.previewWidget);

        addRenderableWidget(CycleButton.<String>builder(
                mob -> Component.literal(formatName(mob)),
                () -> this.selectedMob
            )
            .withValues(PREVIEW_MOBS)
            .create(previewX, previewY + previewH + 5, previewW, rowHeight,
                Component.literal("Preview Mob"), (btn, val) -> {
                    this.selectedMob = val;
                    if (this.previewWidget != null) {
                        this.previewWidget.setPreviewMob(val);
                    }
                }));

        addRenderableWidget(CycleButton.<String>builder(
                mat -> Component.literal(formatName(mat)),
                () -> cfg.previewArmorMaterial
            )
            .withValues(PREVIEW_MATERIALS)
            .create(previewX, previewY + previewH + 26, previewW, rowHeight,
                Component.literal("Preview Armor"), (btn, val) -> cfg.previewArmorMaterial = val));

        // Bottom bar: Reset & Done
        int bottomY = this.height - 26;
        int btnW = 96;
        int center = this.width / 2;
        addRenderableWidget(Button.builder(Component.literal("Reset"), btn -> {
            cfg.resetToDefaults();
            this.selectedMob = "PLAYER";
            if (this.previewWidget != null) {
                this.previewWidget.setPreviewMob("PLAYER");
                this.previewWidget.resetRotation();
            }
            this.rebuildWidgets();
        }).bounds(center - btnW - 6, bottomY, btnW, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> onClose())
            .bounds(center + 6, bottomY, btnW, 20).build());
    }

    private float getOffset(VoxelArmorConfig cfg, int axis) {
        return switch (this.selectedOffsetPart) {
            case "HELMET" -> axis == 0 ? cfg.headOffsetX : (axis == 1 ? cfg.headOffsetY : cfg.headOffsetZ);
            case "OUTER_LAYER" -> axis == 0 ? cfg.outerOffsetX : (axis == 1 ? cfg.outerOffsetY : cfg.outerOffsetZ);
            case "CHESTPLATE" -> axis == 0 ? cfg.chestOffsetX : (axis == 1 ? cfg.chestOffsetY : cfg.chestOffsetZ);
            case "LEGGINGS" -> axis == 0 ? cfg.legsOffsetX : (axis == 1 ? cfg.legsOffsetY : cfg.legsOffsetZ);
            case "BOOTS" -> axis == 0 ? cfg.bootsOffsetX : (axis == 1 ? cfg.bootsOffsetY : cfg.bootsOffsetZ);
            default -> axis == 0 ? cfg.babyMobOffsetX : (axis == 1 ? cfg.babyMobOffsetY : cfg.babyMobOffsetZ);
        };
    }

    private void setOffset(VoxelArmorConfig cfg, int axis, float v) {
        switch (this.selectedOffsetPart) {
            case "HELMET" -> { if (axis == 0) cfg.headOffsetX = v; else if (axis == 1) cfg.headOffsetY = v; else cfg.headOffsetZ = v; }
            case "OUTER_LAYER" -> { if (axis == 0) cfg.outerOffsetX = v; else if (axis == 1) cfg.outerOffsetY = v; else cfg.outerOffsetZ = v; }
            case "CHESTPLATE" -> { if (axis == 0) cfg.chestOffsetX = v; else if (axis == 1) cfg.chestOffsetY = v; else cfg.chestOffsetZ = v; }
            case "LEGGINGS" -> { if (axis == 0) cfg.legsOffsetX = v; else if (axis == 1) cfg.legsOffsetY = v; else cfg.legsOffsetZ = v; }
            case "BOOTS" -> { if (axis == 0) cfg.bootsOffsetX = v; else if (axis == 1) cfg.bootsOffsetY = v; else cfg.bootsOffsetZ = v; }
            default -> { if (axis == 0) cfg.babyMobOffsetX = v; else if (axis == 1) cfg.babyMobOffsetY = v; else cfg.babyMobOffsetZ = v; }
        }
    }

    private float getPartScale(VoxelArmorConfig cfg, int axis) {
        return switch (this.selectedOffsetPart) {
            case "HELMET" -> axis == 0 ? cfg.headScaleX : (axis == 1 ? cfg.headScaleY : cfg.headScaleZ);
            case "OUTER_LAYER" -> axis == 0 ? cfg.outerScaleX : (axis == 1 ? cfg.outerScaleY : cfg.outerScaleZ);
            case "CHESTPLATE" -> axis == 0 ? cfg.chestScaleX : (axis == 1 ? cfg.chestScaleY : cfg.chestScaleZ);
            case "LEGGINGS" -> axis == 0 ? cfg.legsScaleX : (axis == 1 ? cfg.legsScaleY : cfg.legsScaleZ);
            case "BOOTS" -> axis == 0 ? cfg.bootsScaleX : (axis == 1 ? cfg.bootsScaleY : cfg.bootsScaleZ);
            default -> axis == 0 ? cfg.babyMobScaleX : (axis == 1 ? cfg.babyMobScaleY : cfg.babyMobScaleZ);
        };
    }

    private void setPartScale(VoxelArmorConfig cfg, int axis, float v) {
        switch (this.selectedOffsetPart) {
            case "HELMET" -> { if (axis == 0) cfg.headScaleX = v; else if (axis == 1) cfg.headScaleY = v; else cfg.headScaleZ = v; }
            case "OUTER_LAYER" -> { if (axis == 0) cfg.outerScaleX = v; else if (axis == 1) cfg.outerScaleY = v; else cfg.outerScaleZ = v; }
            case "CHESTPLATE" -> { if (axis == 0) cfg.chestScaleX = v; else if (axis == 1) cfg.chestScaleY = v; else cfg.chestScaleZ = v; }
            case "LEGGINGS" -> { if (axis == 0) cfg.legsScaleX = v; else if (axis == 1) cfg.legsScaleY = v; else cfg.legsScaleZ = v; }
            case "BOOTS" -> { if (axis == 0) cfg.bootsScaleX = v; else if (axis == 1) cfg.bootsScaleY = v; else cfg.bootsScaleZ = v; }
            default -> { if (axis == 0) cfg.babyMobScaleX = v; else if (axis == 1) cfg.babyMobScaleY = v; else cfg.babyMobScaleZ = v; }
        }
    }

    private void resetPartScale(VoxelArmorConfig cfg) {
        switch (this.selectedOffsetPart) {
            case "HELMET" -> { cfg.headScaleX = 1.12F; cfg.headScaleY = 1.12F; cfg.headScaleZ = 1.12F; }
            case "OUTER_LAYER" -> { cfg.outerScaleX = 1.06F; cfg.outerScaleY = 1.06F; cfg.outerScaleZ = 1.06F; }
            case "CHESTPLATE" -> { cfg.chestScaleX = 1.12F; cfg.chestScaleY = 1.12F; cfg.chestScaleZ = 1.12F; }
            case "LEGGINGS" -> { cfg.legsScaleX = 1.08F; cfg.legsScaleY = 1.08F; cfg.legsScaleZ = 1.08F; }
            case "BOOTS" -> { cfg.bootsScaleX = 1.14F; cfg.bootsScaleY = 1.14F; cfg.bootsScaleZ = 1.14F; }
            default -> { cfg.babyMobScaleX = 1.06F; cfg.babyMobScaleY = 1.06F; cfg.babyMobScaleZ = 1.06F; }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 10, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        VoxelArmorConfig.get().save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private static String formatName(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String lower = raw.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static final class FloatSlider extends AbstractSliderButton {
        private final String label;
        private final float min;
        private final float max;
        private final Consumer<Float> setter;

        FloatSlider(int x, int y, int width, int height, String label, float min, float max,
                    Supplier<Float> getter, Consumer<Float> setter) {
            super(x, y, width, height, CommonComponents.EMPTY, (getter.get() - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            float val = min + (float) this.value * (max - min);
            val = Math.round(val * 100.0F) / 100.0F;
            setMessage(Component.literal(String.format(Locale.ROOT, "%s: %.2f", label, val)));
        }

        @Override
        protected void applyValue() {
            float val = min + (float) this.value * (max - min);
            val = Math.round(val * 100.0F) / 100.0F;
            setter.accept(val);
        }
    }
}
