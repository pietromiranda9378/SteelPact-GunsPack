[🇺🇸 English](README.md) | [🇧🇷 Português (BR)](README.pt-BR.md)

# SteelPact GunsPack (`v0.48-alpha`) & SteelPact Tweaks (`v1.2.0`)

The official infantry arsenal, tactical medical system, and ballistic armor mod for the **SteelPact** modpack (Minecraft **Forge 1.20.1** / **TaCZ 1.2.0**).

Bundles a curated, deduplicated, and balanced unified gunpack (**`SteelPact-GunsPack-0.8-Alpha.zip`**) together with **`steelpact-tacz-sbw-tweaks-1.2.0.jar`**, which embeds **SteelPact Uniforms**, **TaCZ Overhaul** (customized), **LesRaisins Tactical Equipments**, custom **Stims & Cigarettes**, and **SBW Optimized / MeshLoader** directly via Jar-in-Jar.

---

## Key Features for Players

- **Real-World Ballistics & Postures:** Real muzzle velocities and gravity, standardized caliber-based damage & penetration, realistic `0.0` armor-penetration buckshot (leg meta / blunt trauma), prone recoil/spread reduction, 1-block low-wall bipod bracing for HMGs/Mk19, and heavy weapon crouch/prone firing gates.
- **Unified `poly_mesh` Arsenal (No Arcana Required):** EFT assets included directly; 138+ duplicate ammos and exact duplicate guns removed; unified real-world magazine families (`STANAG 5.56`, `AK-74`, `AKM`, `SVD`, `FAL`, `G3`, `MP5`, `Glock`, etc.).
- **True Barrel-Aligned Free Aim & `F8` Config UI:** `TaCZ Overhaul` Free Aim is disabled; `TaCZ Additions` is the sole Free Aim/fire-kick system with physical barrel-to-bullet alignment, Squad-style stance kick, and a live `F8` configuration screen (including `TACZOP` PiP controls).
- **Free Blueprint Box, 3D Armorer Workbench & HBM Integration:** Free catalog browser on `superbwarfare:blueprint_research_table`, interactive 360° 3D preset builder on `tacz:gun_smith_table` (`steelpact_tweaks:preset_blueprint`), and automatic suppression of TaCZ crafting recipes when **HBM SteelPact Edition** is installed.
- **Voxy / LOD Compatibility & Far Bullet Impacts:** Optional Neo-Voxy Forge `getQuads` compatibility patch for HBM/Golem-Core blocks and always-visible, distance-scaled TaCZ bullet impact VFX (`32m–1500m`).
- **Tarkov-Style 6-Limb Medical System (`H` key):** Light/heavy bleed, fractures, concussion, blacked-out limbs, painkillers (`Golden Star` 10m, `Ibuprofen` 5m, `Vaseline` 3m) allowing walking on broken legs (sprinting still damages), surgery kits (`CMS`/`Surv12`), durable medkits (`AI-2` 200, `CAR` 2000), `Cigarettes` (3s suppression immunity), and `Stim Shot` (bleed cure + 1m immunity + 2m regen & painkiller).
- **Ballistic Plates & Helmet Ricochet:** Curios `ballistic_plate` items (`NIJ I–IV`) protect the **thorax only** (requiring a tactical vest); uniforms/vests have infinite durability while plates and helmets wear down. Helmets have caliber-based ricochet (`55%`/`45%`/`35%` -> concussion only); `Altyn` stops up to 3 pistol hits or 1 rifle hit.
- **2 km MANPADS & ATGMs (`Stinger FIM-92` / `FGM-172`):** Far LOD lock-on, clean centered text HUD (`SEEKING`/`LOCKING`/`LOCKED`), and mutually exclusive 3D positional audio stages.

---

## Installation

1. **Minecraft `1.20.1`** with **Forge `47.3.19+`**, **TaCZ `1.2.0-hotfix2`**, and **Curios API**.
2. **Mandatory client dependency:** [**Accelerated Rendering**](https://github.com/Argon4W/AcceleratedRendering) (`1.0.18-1.20.1-alpha` or compatible — required so `poly_mesh` weapons render on the GPU instead of dropping from ~71 to ~27 FPS on the CPU).
3. Download **both** assets from the latest [Release](https://github.com/pietromiranda9378/SteelPact-GunsPack/releases):
   - `steelpact-tacz-sbw-tweaks-1.2.0.jar` → place in **`mods/`**.
   - `SteelPact-GunsPack-0.8-Alpha.zip` → place in **`tacz/`**.
