<div align="center">
  <img width="100%" src="https://raw.githubusercontent.com/Dxrmy/voxel-armour/main/docs/banner_v4.png" alt="3D Armour Layers Banner">
</div>

<div align="center">
  <img width="100%" src="https://raw.githubusercontent.com/Dxrmy/voxel-armour/main/docs/divider.png" alt="divider">
</div>

<div align="center">
  <img width="100%" src="https://raw.githubusercontent.com/Dxrmy/voxel-armour/main/docs/gifs/voxel_armor_showcase.gif?v=4" alt="Voxel Armor 6-Panel Live Showcase">
</div>

<div align="center">
  <p>
    <b>Voxel Armor</b> renders equipped armor in standalone 3D voxels instead of flat 2D boxes.
    Works out of the box with vanilla, dyed, and modded armor, trims, and outer layers on players, zombies, skeletons, baby mobs, wolves, and horses.
  </p>
  <p>
    <img src="https://img.shields.io/badge/Minecraft-26.3-4CAF50?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft 26.3" />
    <img src="https://img.shields.io/badge/Fabric-0.16+-2196F3?style=for-the-badge" alt="Fabric" />
    <img src="https://img.shields.io/badge/Standalone-No%20Extra%20Deps-00BCD4?style=for-the-badge" alt="Standalone" />
  </p>
</div>

<div align="center">
  <img width="100%" src="https://raw.githubusercontent.com/Dxrmy/voxel-armour/main/docs/divider.png" alt="divider">
</div>

<div align="center">
  <h2>What It Does</h2>
  <p>
    <b>3D Extruded Armor</b>: replaces flat armor boxes with real 3D voxel meshes for vanilla, dyed, and modded armor sets plus armor trims.<br>
    <b>Players, Mobs &amp; Baby Mobs</b>: works on players, zombies, skeletons, baby mobs (dedicated baby-proportioned meshes), wolves, and horses.<br>
    <b>EMF / ETF &amp; Shader Friendly</b>: preserves custom entity models and Iris shadow pass handling.<br>
    <b>In-Game Menu (Mod Menu)</b>: interactive 3D entity preview (<code>Player</code>, <code>Zombie</code>, <code>Baby Zombie</code>, <code>Skeleton</code>, <code>Baby Skeleton</code>), armor material switcher, piece toggles, and per-part X/Y/Z offset &amp; scale sliders saved to <code>config/voxel-armor.json</code>.
  </p>
</div>

<div align="center">
  <img width="100%" src="https://raw.githubusercontent.com/Dxrmy/voxel-armour/main/docs/divider.png" alt="divider">
</div>

<div align="center">
  <h2>Quick Install</h2>
  <p>
    Requires <b>Minecraft 26.3</b> and <b>Fabric Loader (&gt;= 0.16.0)</b> (standalone, no 3D Skin Layers dependency needed).<br>
    <i>(Optional: <b>Mod Menu</b> for the in-game 3D preview &amp; offset settings.)</i><br><br>
    Download <code>voxel-armor-1.0.0.jar</code> from <a href="https://github.com/Dxrmy/voxel-armour/releases">Releases</a> and drop it into <code>.minecraft/mods/</code>.
  </p>
</div>

<div align="center">
  <img width="100%" src="https://raw.githubusercontent.com/Dxrmy/voxel-armour/main/docs/divider.png" alt="divider">
</div>

<details>
<summary><strong>Technical Details</strong></summary>

- `VoxelMesh` + `VoxelArmorCache` build cached per-texture 3D voxel meshes for adult, baby, wolf, and horse armor layers.
- `HumanoidArmorLayerMixin`, `EquipmentLayerRendererMixin`, `ModelFeatureRendererMixin`, and `SubmitNodeCollectionMixin` render the 3D voxel pass cleanly without breaking EMF or Iris shadow passes (`ShadowPassHelper`).

</details>
