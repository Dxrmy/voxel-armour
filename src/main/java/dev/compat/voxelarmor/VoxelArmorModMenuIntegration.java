package dev.compat.voxelarmor;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.compat.voxelarmor.gui.VoxelArmorConfigScreen;

public final class VoxelArmorModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return VoxelArmorConfigScreen::new;
    }
}
