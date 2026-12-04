# Voxel Armor

A lightweight **Minecraft 26.3 (Fabric)** client-side mod that renders equipped humanoid armor in **3D voxels** using [3D Skin Layers](https://modrinth.com/mod/3dskinlayers).

## Features

- **3D Voxelized Armor** for:
  - Players
  - Humanoid Mobs (e.g. Zombies, Skeletons, Piglins, Armor Stands, etc.)
  - Baby Humanoid Mobs (dedicated baby-proportioned voxel mesh layout)
- **Mod Menu Config Screen** (`config/voxel-armor.json`):
  - Independent toggles for **Players**, **Humanoid Mobs**, and **Baby Mobs**
  - Live interactive 3D entity preview (`Player`, `Zombie`, `Baby Zombie`, `Skeleton`, `Baby Skeleton`)
  - Per-category scale & offset sliders (`X`, `Y`, `Z`)
  - Armor trims support and EMF compatibility

## Requirements

- **Minecraft**: `26.3`
- **Fabric Loader**: `>=0.16.0`
- **3D Skin Layers**: `skinlayers3d` (tested with `skinlayers3d-fabric-1.11.4-mc26.3.jar`)
- **Mod Menu** *(optional, for in-game configuration UI)*

## Installation

1. Download `voxel-armor-1.0.0.jar` from [Releases](https://github.com/Dxrmy/voxel-armour/releases).
2. Drop it into your instance's `mods/` folder alongside Fabric Loader and 3D Skin Layers.

## Building from Source

This project compiles directly with **JDK 21** (`javac --release 21` and `jar`) against the Minecraft `26.3` client jar and runtime dependencies—no Gradle wrapper required.

### Prerequisites

- **JDK 21**
- Minecraft `26.3` client jar and libraries (`sponge-mixin`, `joml`, `jspecify`, `fastutil`, `guava`, `gson`, `brigadier`, `authlib`, `datafixerupper`, `fabric-loader`, `slf4j-api`)
- `skinlayers3d-fabric-1.11.4-mc26.3.jar`
- `modmenu-21.0.2.jar` (optional if compiling `VoxelArmorModMenuIntegration.java`)

### Build Steps (Windows PowerShell)

Adjust `$libs` and `$mods` to match your Prism Launcher / Minecraft directory:

```powershell
$javac = "javac.exe"
$jar   = "jar.exe"
$libs  = "$env:APPDATA\PrismLauncher\libraries"
$mods  = "$env:APPDATA\PrismLauncher\instances\YOUR_INSTANCE\minecraft\mods"

$cpEntries = @(
  (Get-ChildItem $libs -Recurse -Filter 'minecraft-26.3-client.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'sponge-mixin-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'joml-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'jspecify-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'fastutil-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'guava-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'gson-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'brigadier-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'authlib-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'datafixerupper-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'fabric-loader-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Get-ChildItem $libs -Recurse -Filter 'slf4j-api-*.jar' | Select-Object -First 1 -ExpandProperty FullName),
  (Join-Path $mods 'skinlayers3d-fabric-1.11.4-mc26.3.jar'),
  (Join-Path $mods 'modmenu-21.0.2.jar')
) | Where-Object { $_ -and (Test-Path $_) }

$cp = $cpEntries -join ';'
New-Item -ItemType Directory -Path build\classes -Force | Out-Null

$javaFiles = Get-ChildItem src\main\java -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName
& $javac --release 21 -cp $cp -d build\classes $javaFiles
Copy-Item -Path src\main\resources\* -Destination build\classes -Recurse -Force
& $jar cf build\voxel-armor-1.0.0.jar -C build\classes .
```

The compiled mod jar will be at `build/voxel-armor-1.0.0.jar`.

## License

[MIT](LICENSE)
