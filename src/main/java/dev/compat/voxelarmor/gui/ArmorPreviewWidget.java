package dev.compat.voxelarmor.gui;

import dev.compat.voxelarmor.VoxelArmorConfig;
import java.util.function.Supplier;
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

    public void setPreviewMob(String mob) {
        this.previewMob = mob;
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
    protected void extractWidgetRenderState(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1F, (float) (now - this.lastTimeMs) / 1000.0F);
        this.lastTimeMs = now;
        if (this.autoRotate) {
            this.yawOffset = (this.yawOffset + dt * 28.0F) % 360.0F;
        }

        int x0 = this.getX();
        int y0 = this.getY();
        int x1 = this.getRight();
        int y1 = this.getBottom();
        gui.fill(x0, y0, x1, y1, 0x55000000);
        gui.fill(x0, y0, x1, y0 + 1, 0x45FFFFFF);
        gui.fill(x0, y1 - 1, x1, y1, 0x45FFFFFF);
        gui.fill(x0, y0, x0 + 1, y1, 0x45FFFFFF);
        gui.fill(x1 - 1, y0, x1, y1, 0x45FFFFFF);

        EntityRenderState state = this.extractEntityRenderState();
        if (state == null) {
            return;
        }
        state.lightCoords = 0x00F000F0;
        applyPreviewArmor(state);

        float cx = (x0 + x1) / 2.0F;
        float cy = (y0 + y1) / 2.0F;
        float lookX = (float) Math.atan((cx - mouseX) / 60.0F);
        float lookY = (float) Math.atan((cy - mouseY) / 60.0F);
        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cam = new Quaternionf().rotateX(lookY * 15.0F * (float) (Math.PI / 180.0));
        pose.mul(cam);

        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = 180.0F + this.yawOffset + lookX * 15.0F;
            living.yRot = lookX * 15.0F;
            living.xRot = living.pose == Pose.FALL_FLYING ? 0.0F : -lookY * 15.0F;
            if (living.scale > 0.0F && living.scale != 1.0F) {
                living.boundingBoxWidth = living.boundingBoxWidth / living.scale;
                living.boundingBoxHeight = living.boundingBoxHeight / living.scale;
            }
            living.scale = 1.0F;
        }

        Vector3f offset = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
        gui.entity(state, this.scale, offset, pose, cam, x0, y0, x1, y1);
    }

    private EntityRenderState extractEntityRenderState() {
        Minecraft mc = Minecraft.getInstance();
        return switch (this.previewMob) {
            case "ZOMBIE" -> createZombieRenderState(false);
            case "BABY_ZOMBIE" -> createZombieRenderState(true);
            case "SKELETON" -> createSkeletonRenderState(false);
            case "BABY_SKELETON" -> createSkeletonRenderState(true);
            default -> {
                LocalPlayer player = mc.player;
                if (player != null) {
                    EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
                    @SuppressWarnings("unchecked")
                    EntityRenderer<LocalPlayer, EntityRenderState> renderer = (EntityRenderer<LocalPlayer, EntityRenderState>) dispatcher.getRenderer(player);
                    yield renderer.createRenderState(player, 1.0F);
                } else {
                    yield createMenuRenderState(mc);
                }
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

    private static EntityRenderState createZombieRenderState(boolean isBaby) {
        ZombieRenderState state = new ZombieRenderState();
        state.entityType = EntityTypes.ZOMBIE;
        state.isAggressive = true;
        state.isBaby = isBaby;
        EntityDimensions dims = EntityTypes.ZOMBIE.getDimensions();
        state.boundingBoxWidth = dims.width();
        state.boundingBoxHeight = dims.height();
        return state;
    }

    private static EntityRenderState createSkeletonRenderState(boolean isBaby) {
        SkeletonRenderState state = new SkeletonRenderState();
        state.entityType = EntityTypes.SKELETON;
        state.isBaby = isBaby;
        EntityDimensions dims = EntityTypes.SKELETON.getDimensions();
        state.boundingBoxWidth = dims.width();
        state.boundingBoxHeight = dims.height();
        return state;
    }

    private static void applyPreviewArmor(EntityRenderState state) {
        if (!(state instanceof HumanoidRenderState humanoid)) {
            return;
        }
        try {
            VoxelArmorConfig cfg = VoxelArmorConfig.get();
            String mat = cfg.previewArmorMaterial;
            if ("EQUIPPED".equals(mat)) {
                if (state instanceof AvatarRenderState) {
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player != null) {
                        humanoid.headEquipment = player.getItemBySlot(EquipmentSlot.HEAD).copy();
                        humanoid.chestEquipment = player.getItemBySlot(EquipmentSlot.CHEST).copy();
                        humanoid.legsEquipment = player.getItemBySlot(EquipmentSlot.LEGS).copy();
                        humanoid.feetEquipment = player.getItemBySlot(EquipmentSlot.FEET).copy();
                        return;
                    }
                }
                mat = "DIAMOND";
            }

            switch (mat) {
                case "NETHERITE" -> {
                    humanoid.headEquipment = new ItemStack(Items.NETHERITE_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.NETHERITE_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.NETHERITE_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.NETHERITE_BOOTS);
                }
                case "GOLD" -> {
                    humanoid.headEquipment = new ItemStack(Items.GOLDEN_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.GOLDEN_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.GOLDEN_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.GOLDEN_BOOTS);
                }
                case "IRON" -> {
                    humanoid.headEquipment = new ItemStack(Items.IRON_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.IRON_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.IRON_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.IRON_BOOTS);
                }
                case "COPPER" -> {
                    humanoid.headEquipment = new ItemStack(Items.COPPER_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.COPPER_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.COPPER_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.COPPER_BOOTS);
                }
                case "CHAINMAIL" -> {
                    humanoid.headEquipment = new ItemStack(Items.CHAINMAIL_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.CHAINMAIL_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.CHAINMAIL_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.CHAINMAIL_BOOTS);
                }
                case "LEATHER" -> {
                    humanoid.headEquipment = new ItemStack(Items.LEATHER_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.LEATHER_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.LEATHER_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.LEATHER_BOOTS);
                }
                default -> {
                    humanoid.headEquipment = new ItemStack(Items.DIAMOND_HELMET);
                    humanoid.chestEquipment = new ItemStack(Items.DIAMOND_CHESTPLATE);
                    humanoid.legsEquipment = new ItemStack(Items.DIAMOND_LEGGINGS);
                    humanoid.feetEquipment = new ItemStack(Items.DIAMOND_BOOTS);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
