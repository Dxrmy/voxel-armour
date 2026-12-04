package dev.compat.voxelarmor.gui;

import dev.compat.voxelarmor.VoxelArmorConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Supplier;

public class ArmorPreviewWidget extends AbstractWidget {
    private static Supplier<PlayerSkin> menuSkinLookup;
    private final float scale;
    private float yawOffset = 0.0F;
    private boolean autoRotate = true;
    private long lastTimeMs = System.currentTimeMillis();
    private String previewMob = "PLAYER";

    public ArmorPreviewWidget(int x, int y, int width, int height, float scale) {
        super(x, y, width, height, CommonComponents.EMPTY);
        this.scale = scale;
        this.active = true;
    }

    public void setPreviewMob(String previewMob) {
        this.previewMob = previewMob;
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        this.autoRotate = false;
        this.yawOffset += (float) dx * 1.5F;
    }

    public void resetRotation() {
        this.yawOffset = 0.0F;
        this.autoRotate = true;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1F, (now - lastTimeMs) / 1000.0F);
        lastTimeMs = now;
        if (autoRotate) {
            yawOffset = (yawOffset + dt * 28.0F) % 360.0F;
        }

        int x1 = getX();
        int y1 = getY();
        int x2 = getRight();
        int y2 = getBottom();
        graphics.fill(x1, y1, x2, y2, 0x55000000);
        graphics.fill(x1, y1, x2, y1 + 1, 0x44FFFFFF);
        graphics.fill(x1, y2 - 1, x2, y2, 0x44FFFFFF);
        graphics.fill(x1, y1, x1 + 1, y2, 0x44FFFFFF);
        graphics.fill(x2 - 1, y1, x2, y2, 0x44FFFFFF);

        EntityRenderState state = extractEntityRenderState();
        applyPreviewArmor(state);

        float centerX = (x1 + x2) / 2.0F;
        float centerY = (y1 + y2) / 2.0F;
        float lookX = (float) Math.atan((centerX - mouseX) / 60.0F);
        float lookY = (float) Math.atan((centerY - mouseY) / 60.0F);

        Quaternionf poseQuat = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cameraQuat = new Quaternionf().rotateX(lookY * 15.0F * ((float) Math.PI / 180.0F));
        poseQuat.mul(cameraQuat);

        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180.0F + yawOffset + lookX * 15.0F;
            living.yRot = lookX * 15.0F;
            living.xRot = living.pose == Pose.FALL_FLYING ? 0.0F : -lookY * 15.0F;
            living.boundingBoxWidth /= living.scale;
            living.boundingBoxHeight /= living.scale;
            living.scale = 1.0F;
        }

        Vector3f translation = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
        graphics.entity(state, this.scale, translation, poseQuat, cameraQuat, x1, y1, x2, y2);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private EntityRenderState extractEntityRenderState() {
        Minecraft mc = Minecraft.getInstance();
        return switch (previewMob) {
            case "ZOMBIE" -> createZombieRenderState(false);
            case "BABY_ZOMBIE" -> createZombieRenderState(true);
            case "SKELETON" -> createSkeletonRenderState(false);
            case "BABY_SKELETON" -> createSkeletonRenderState(true);
            default -> {
                LocalPlayer player = mc.player;
                if (player != null) {
                    EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
                    EntityRenderer renderer = dispatcher.getRenderer(player);
                    yield renderer.createRenderState(player, 1.0F);
                }
                yield createMenuRenderState(mc);
            }
        };
    }

    private static EntityRenderState createMenuRenderState(Minecraft mc) {
        AvatarRenderState state = new AvatarRenderState();
        state.entityType = EntityTypes.PLAYER;
        if (menuSkinLookup == null) {
            menuSkinLookup = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
        }
        state.skin = menuSkinLookup.get();
        state.showHat = true;
        state.showJacket = true;
        state.showLeftSleeve = true;
        state.showRightSleeve = true;
        state.showLeftPants = true;
        state.showRightPants = true;
        EntityDimensions dims = EntityTypes.PLAYER.getDimensions();
        state.boundingBoxWidth = dims.width();
        state.boundingBoxHeight = dims.height();
        return state;
    }

    private static EntityRenderState createZombieRenderState(boolean baby) {
        ZombieRenderState state = new ZombieRenderState();
        state.entityType = EntityTypes.ZOMBIE;
        state.isAggressive = true;
        state.isBaby = baby;
        EntityDimensions dims = EntityTypes.ZOMBIE.getDimensions();
        state.boundingBoxWidth = dims.width();
        state.boundingBoxHeight = dims.height();
        return state;
    }

    private static EntityRenderState createSkeletonRenderState(boolean baby) {
        SkeletonRenderState state = new SkeletonRenderState();
        state.entityType = EntityTypes.SKELETON;
        state.isBaby = baby;
        EntityDimensions dims = EntityTypes.SKELETON.getDimensions();
        state.boundingBoxWidth = dims.width();
        state.boundingBoxHeight = dims.height();
        return state;
    }

    private static void applyPreviewArmor(EntityRenderState state) {
        if (!(state instanceof HumanoidRenderState hrs)) {
            return;
        }
        // On main menu (level == null), item Holder.Reference components are not bound yet
        if (Minecraft.getInstance().level == null) {
            return;
        }
        try {
            VoxelArmorConfig cfg = VoxelArmorConfig.get();
            String mat = cfg.previewArmorMaterial;
            if ("EQUIPPED".equals(mat)) {
                if (state instanceof AvatarRenderState) {
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player != null) {
                        hrs.headEquipment = player.getItemBySlot(EquipmentSlot.HEAD).copy();
                        hrs.chestEquipment = player.getItemBySlot(EquipmentSlot.CHEST).copy();
                        hrs.legsEquipment = player.getItemBySlot(EquipmentSlot.LEGS).copy();
                        hrs.feetEquipment = player.getItemBySlot(EquipmentSlot.FEET).copy();
                        return;
                    }
                }
                mat = "DIAMOND";
            }
            switch (mat) {
                case "NETHERITE" -> {
                    hrs.headEquipment = new ItemStack(Items.NETHERITE_HELMET);
                    hrs.chestEquipment = new ItemStack(Items.NETHERITE_CHESTPLATE);
                    hrs.legsEquipment = new ItemStack(Items.NETHERITE_LEGGINGS);
                    hrs.feetEquipment = new ItemStack(Items.NETHERITE_BOOTS);
                }
                case "GOLD" -> {
                    hrs.headEquipment = new ItemStack(Items.GOLDEN_HELMET);
                    hrs.chestEquipment = new ItemStack(Items.GOLDEN_CHESTPLATE);
                    hrs.legsEquipment = new ItemStack(Items.GOLDEN_LEGGINGS);
                    hrs.feetEquipment = new ItemStack(Items.GOLDEN_BOOTS);
                }
                case "IRON" -> {
                    hrs.headEquipment = new ItemStack(Items.IRON_HELMET);
                    hrs.chestEquipment = new ItemStack(Items.IRON_CHESTPLATE);
                    hrs.legsEquipment = new ItemStack(Items.IRON_LEGGINGS);
                    hrs.feetEquipment = new ItemStack(Items.IRON_BOOTS);
                }
                case "CHAINMAIL" -> {
                    hrs.headEquipment = new ItemStack(Items.CHAINMAIL_HELMET);
                    hrs.chestEquipment = new ItemStack(Items.CHAINMAIL_CHESTPLATE);
                    hrs.legsEquipment = new ItemStack(Items.CHAINMAIL_LEGGINGS);
                    hrs.feetEquipment = new ItemStack(Items.CHAINMAIL_BOOTS);
                }
                case "LEATHER" -> {
                    hrs.headEquipment = new ItemStack(Items.LEATHER_HELMET);
                    hrs.chestEquipment = new ItemStack(Items.LEATHER_CHESTPLATE);
                    hrs.legsEquipment = new ItemStack(Items.LEATHER_LEGGINGS);
                    hrs.feetEquipment = new ItemStack(Items.LEATHER_BOOTS);
                }
                default -> {
                    hrs.headEquipment = new ItemStack(Items.DIAMOND_HELMET);
                    hrs.chestEquipment = new ItemStack(Items.DIAMOND_CHESTPLATE);
                    hrs.legsEquipment = new ItemStack(Items.DIAMOND_LEGGINGS);
                    hrs.feetEquipment = new ItemStack(Items.DIAMOND_BOOTS);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
    }
}
