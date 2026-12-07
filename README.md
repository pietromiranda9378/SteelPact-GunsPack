[🇺🇸 English](README.md) | [🇧🇷 Português (BR)](README.pt-BR.md)

# SteelPact GunsPack (`v0.5-alpha`) & Steel Pact Tacz/SBW Tweaks (`v1.2.0`)

Unified **Timeless and Classics Zero (TaCZ 1.1.8)** weapon pack and companion Forge 1.20.1 mod for the **Steel Pact** modpack.  
19 weapon packs curated, deduplicated, balanced, and merged into a single ZIP (`SteelPact-GunsPack-0.5-Alpha.zip`) alongside **`steelpact-tacz-sbw-tweaks-1.2.0.jar`**, which **bundles `tacz-mesh-loader` (`0.1.6`), `Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`), `TaCZ Overhaul` (`2.1`, customized), and `LesRaisins Tactical Equipments` (`0.4.4`, customized & backported for TaCZ 1.1.8) via Forge Jar-in-Jar**, plus network fixes, creative-tab fixes, 3D GUI icons, BVP gunner vignette, and in-game HUD toggles.

Starting in **`v0.4-alpha`**, **TacZ: Arcana** (`Arcana-1.1.4-loader-hybrid.jar`) and **SimpleBedrockModel Arcana Compat** (`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`) are distributed directly in the release and documented as **mandatory dependencies** so all **Tarkov (`eft:*`)** weapons decrypt cleanly from `recursion/taczpack.dat` without purple-and-black missing textures.

---

## 📦 Pack Overview & Verified Statistics

| Metric | Value |
| :--- | :--- |
| **Target Minecraft / Loader** | Minecraft `1.20.1` — Forge `47.x` |
| **Target TaCZ Version** | `tacz-1.20.1-1.1.8-hotfix2` |
| **Gunpack Namespace** | `steelpact` (`gunpack.meta.json`) |
| **Total Weapons** | **678** |
| **Ammo Types** | **287** |
| **Attachments** | **386** |
| **Sound Files (`.ogg`)** | **8,512** |
| **Archive Entries** | **22,350** |
| **Archive Size** | **476.39 MB** (`499,530,889` bytes) |

### Weapons by Category

| Category | Count |
| :--- | :---: |
| **Rifle** (`rifle`) | 227 |
| **Pistol** (`pistol`) | 119 |
| **SMG** (`smg`) | 89 |
| **Sniper** (`sniper`) | 76 |
| **Shotgun** (`shotgun`) | 62 |
| **Machine Gun** (`mg`) | 60 |
| **Launcher / RPG** (`rpg`) | 33 |
| **DMR** (`dmr`) | 12 |
| **Total** | **678** |

### Weapons by Namespace (19 Merged Source Packs)

| Namespace | Weapons | Source Pack |
| :--- | :---: | :--- |
| `maxstuff` | 93 | Maxstuff Legacy (`maxstuff-legacy-1.8.3_hotfix.jar`) |
| `newpack` | 79 | Alex Kim Pack |
| `suffuse` | 64 | Suffuse Gunpack |
| `cib` | 55 | CIBR |
| `wyyc1991` | 53 | Cold War from 1947–1991 |
| `eft` | 51 | TaCZ from Tarkov v1.6 *(includes encrypted `recursion/taczpack.dat`)* |
| `ww` | 47 | Enlisted / World War Pack |
| `hamster` | 47 | Hamster / Tactical Pack |
| `daffas_arsenal` | 43 | Daffa's Arsenal (`daffas_arsenal-3.8.0.2.jar`) |
| `qkl` | 27 | ChocolateMan / QKL Pack |
| `arpi` | 22 | ARPI / SXGun Pack |
| `tacz` | 19 | TaCZ Default Gunpack *(curated base weapons)* |
| `rainforest` | 17 | Cipacing / Rainforest Pack |
| `rebel` | 14 | Rebel (`Rebel v1.0.8a.zip`) |
| `antiques` | 14 | Relics & Antiques |
| `kpp` | 8 | Gunpowder Revolution / KPP |
| `rfp` | 8 | RFP / Rabasya (`RFP-v1.1.2-release.zip`) |
| `ts` | 6 | Vanguard Armament — Six Chest Launchers *(poly_mesh)* |
| `murasamet` | 6 | KhanPowder *(6 AT/RPG launchers only, poly_mesh)* |
| `rcp` | 3 | Cold War / RCP Launchers |
| `bhp` | 1 | Browning Hi-Power (`bhp`) |
| `warsaw` | 1 | Warsaw (`MK153 SMAW` only, poly_mesh) |

---

## 🛠️ Curation, Fixes & Balance Changes

- **Deduplication & Cleanup:** Removed **163** duplicate, anime, meme, and cursed weapons across overlapping packs, and pruned **929** unused non-sound assets while keeping all **8,512** `.ogg` sound files intact.
- **New AT / RPG / MANPADS Launchers (`v0.2-alpha`):** Added 13 launchers (`ts:fim92` Stinger, `ts:gustavm4` MAAWS, `ts:fgm172` SRAW, `ts:at4_he`, `ts:at4_laser`, `ts:m72law`, `warsaw:mk153_bf4` MK153 SMAW, and KhanPowder `murasamet:at4`, `boys`, `panzerfaust`, `rpg7_og7he`, `rpg7_pg7heat`, `rpg7_pg7vr_tandem_heat`).
- **`tacz_tags` Integrity Fix (`v0.2-alpha`):** Fixed 26+ malformed `tacz_tags/*.json` files (including `extended_mag.json`, `light_extended_mag.json`, `sniper_extended_mag.json`, `scope.json`, `grip.json`, `muzzle.json`, `stock.json`, `ar_laser.json`, and `ww` Thompson tags), restoring full attachment and extended-magazine compatibility across Tarkov (`eft:*`) and all other packs.
- **Tarkov v1.6 Encrypted Assets (`v0.4-alpha`):** `recursion/taczpack.dat` (`21,920,901` bytes) is preserved intact inside the unified ZIP. Because Tarkov v1.6 encrypts all `eft:*` models, animations, and textures inside `recursion/taczpack.dat`, **TacZ: Arcana** (`Arcana-1.1.4-loader-hybrid.jar`) + **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** are **required in `mods/`** (without them, Tarkov guns render with purple-and-black missing textures).
- **Malformed Lang JSON Fixes (`v0.4-alpha`):** Fixed missing trailing commas in `assets/antiques/lang/en_us.json` and `assets/ww/lang/en_us.json` that caused `MalformedJsonException` warnings on startup, and rebuilt the archive cleanly via Java `ZipOutputStream`.
- **Accuracy-Only Rebalance:** Applied an accuracy-only rebalance pass across the 8 newly integrated packs so recoil/dispersion stays consistent with the core packs.
- **Specific Item & Audio Fixes:**
  - `eft:akmn` renamed to **`AKM (AKMN)`**.
  - `cib:qlu11` renamed to **`QLU-131 (35mm)`**.
  - `maxstuff:nailgun` base damage tuned to **`3`**.
  - Cold War **AT4** and **M72** shoot sounds remapped to `rcp:rpg26/shoot`.

---

## ⚙️ Companion Mod: `Steel Pact Tacz/SBW Tweaks` (`v1.2.0`)

Included in this repository ([`steelpact-tacz-sbw-tweaks/`](steelpact-tacz-sbw-tweaks)) and distributed alongside the gunpack as `steelpact-tacz-sbw-tweaks-1.2.0.jar`.

### Features
1. **Bundled Hybrid Mesh Loaders & Gameplay Addons (`Jar-in-Jar`):**
   - Integrates **`tacz-mesh-loader` (`0.1.6`)**, **`Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`)**, **`TaCZ Overhaul` (`2.1`)**, and **`LesRaisins Tactical Equipments` (`0.4.4`)** directly inside `META-INF/jarjar/`.
   - **TaCZ Overhaul (`2.1`) customizations:**
     - **PiP Scopes:** optional and **disabled by default** (`fakePipEnabled = false`).
     - **Physical Item Drops:** **disabled by default** (`physicalItemDrop = false`).
     - **First-Person Body:** **enabled by default**, toggleable in `F8` / `steelpact_tweaks-client.toml` (`enableFirstPersonBody`).
     - **Gun Durability / Wear / Jamming:** **disabled by default**, toggleable in `F8` / `steelpact_tweaks-common.toml` (`enableGunDurability`).
     - **Advanced Health System** & **Free Aim:** **enabled by default**.
     - **Experimental Voxel Gore:** **completely removed** (mixins stripped and toggle disabled).
   - **LesRaisins Tactical Equipments (`0.4.3`) customizations:**
     - **Karambit:** **removed** (assets, index, recipe, and creative tab icon replaced with `lrtactical:dagger`).
     - **Flash Shield:** applies **50% movement speed reduction** (`-0.50` `MULTIPLY_TOTAL`) when held in main hand or offhand.
2. **In-Game HUD & Overhaul Toggles (`F8` or Mods → Config):**
   - **TaCZ:** Hide Crosshair, Hide Hitmarker, Hide Killfeed / Kill Amount.
   - **Superb Warfare (BVP):** Hide Crosshair, Hide Hitmarker, Hide Killfeed (`KillMessage`), and toggle **BVP Gunner Vignette**.
3. **Large Gunpack Network Limit Fix (`ClientboundCustomPayloadPacketMixin`, `CompressionDecoderMixin`):**
   - Expands custom payload packet limit from `1 MB` (`1,048,576`) to **`32 MB`** (`33,554,432`) and compression decoder limit from `8 MB` (`8,388,608`) to **`64 MB`** (`67,108,864`).
   - Prevents `Invalid player data` / `Payload may not be larger than 1048576 bytes` disconnects when joining worlds with 678+ TaCZ weapons.
4. **TaCZ Creative Tab Fixes (`GunItemBuilderMixin` & `onBuildCreativeTabContents`):**
   - Remaps removed base TaCZ creative tab icons (`tacz:m249` → `rfp:m249_t`, `tacz:hk_mp5a5` → `eft:mp5`, `tacz:ak47` → `daffas_arsenal:ak47`, `tacz:ai_awp` → `maxstuff:ai_awp`, `tacz:glock_17` → `eft:mp443`, `tacz:db_short` → `suffuse:spas12`).
   - Strips any unregistered `GunId` stacks from creative tabs at `EventPriority.LOWEST` to prevent invisible/broken icons.
5. **3D GUI Icons for Alex Kim Pack (`GunItemRendererWrapperMixin`):**
   - Renders `newpack:*` weapons as 3D models inside inventory/creative slots (`1.05x` scale for pistols, `0.52x` for long guns) with OpenGL `RenderSystem.enableScissor` clipping so models never overlap neighboring slots.
6. **BVP Vehicle Gunner Vignette Overlay (`VehicleCrosshairOverlayMixin`):**
   - Renders `bvp_gunner_vignette.png` beneath BVP/SBW's default vector reticle and HUD when seated as an enclosed ground/naval vehicle gunner (`isEnclosed` / `HidePassenger == true` and `ExposedToFire == false`), automatically excluding open-top technicals/external roof turrets and aircraft (`AIRPLANE`, `HELICOPTER`, `DRONE`). Toggleable via `F8`.

### Building the Companion Mod from Source
Requires **Java 17** and **Gradle 9.3.1** (or compatible Gradle with NeoForged ModDev `2.0.141`), plus local `compileOnly` references to `BVP-SBWv1.0eval-hf5.jar` and `tacz-1.20.1-1.1.8-hotfix2.jar` in `steelpact-tacz-sbw-tweaks/build.gradle`:

```powershell
cd steelpact-tacz-sbw-tweaks
gradle clean build --no-daemon
```

Output JAR: `steelpact-tacz-sbw-tweaks/build/libs/steelpact-tacz-sbw-tweaks-1.2.0.jar`.

---

## 🚀 Installation

### Requirements
- **Minecraft:** `1.20.1`
- **Forge:** `47.x`
- **Timeless and Classics Zero (TaCZ):** `1.1.8-hotfix2`
- **TacZ: Arcana + SimpleBedrockModel Arcana Compat (REQUIRED for Tarkov `eft:*`):**
  - `Arcana-1.1.4-loader-hybrid.jar` *(Forge ModLauncher `ITransformationService` / `IModLocator` coremod — cannot be bundled inside Jar-in-Jar, so it must stay directly in `<minecraft>/mods/`)*
  - `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`
  - Both JARs are included in the GitHub Release assets! Without them, Tarkov (`eft:*`) weapons render with purple-and-black missing textures because their assets are encrypted in `recursion/taczpack.dat`.
- **TaCZ Mesh Loaders, TaCZ Overhaul & LRTactical:** **already bundled inside `steelpact-tacz-sbw-tweaks-1.2.0.jar`** *(remove any standalone `tacz-mesh-loader`, `Senkos-Mesh-Loader`, `TaCZ_Overhaul`, or `lrtactical` JARs from `<minecraft>/mods/` to avoid duplicates)*.
- **Superb Warfare (BVP fork)** *(optional, for SBW HUD & BVP gunner vignette tweaks)*: `BVP-SBW` (`0.8.9-bvp.1`)

### Steps
1. Download all 4 assets from the [GitHub Release (`v0.5-alpha`)](https://github.com/pietromiranda9378/SteelPact-GunsPack/releases/tag/v0.5-alpha):
   - `SteelPact-GunsPack-0.5-Alpha.zip`
   - `steelpact-tacz-sbw-tweaks-1.2.0.jar`
   - `Arcana-1.1.4-loader-hybrid.jar`
   - `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`
2. Place `SteelPact-GunsPack-0.5-Alpha.zip` inside `<minecraft>/tacz/`.
3. Place `steelpact-tacz-sbw-tweaks-1.2.0.jar`, `Arcana-1.1.4-loader-hybrid.jar`, and `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar` inside `<minecraft>/mods/`.
4. **Clean up old packs/JARs** to avoid duplicates or ID conflicts:
   - Remove `SteelPact-GunsPack-0.4-Alpha.zip` / `0.3-Alpha.zip` / `0.2-Alpha.zip` / `0.1-Alpha.zip` or any old individual weapon pack ZIPs/folders from `<minecraft>/tacz/` *(keep the `tacz_default_gun/gunpack.meta.json` placeholder if present)*.
   - Remove old `steelpact-tacz-sbw-tweaks` (`1.0.0`/`1.1.0`), standalone `tacz-mesh-loader`, `Senkos-Mesh-Loader`, `TaCZ_Overhaul`, `lrtactical`, standard non-compat `simplebedrockmodel` (if replaced), `daffas_arsenal-3.8.0.2.jar`, and `maxstuff-legacy-1.8.3_hotfix.jar` from `<minecraft>/mods/`.
5. Launch Minecraft `1.20.1` Forge. Press **`F8`** in-game (or go to **Mods → Steel Pact Tacz/SBW Tweaks → Config**) to customize HUD toggles and the BVP Gunner Vignette.

---

## 🙏 Credits

All original 3D models, animations, sounds, and weapon designs belong to the respective authors of the merged TaCZ packs:  
**TaCZ Team**, **Tarkov Pack (Recursion / EFT)**, **Cold War 1947–1991**, **Suffuse**, **Daffa's Arsenal**, **Maxstuff**, **RFP / Rabasya**, **Rebel**, **Cipacing**, **Alex Kim (`newpack`)**, **SXGun**, **CIBR**, **Relics & Antiques**, **ChocolateMan (`qkl`)**, **Gunpowder Revolution**, **Enlisted (`ww`)**, **Vanguard Armament (`ts`)**, **Warsaw**, and **KhanPowder (`murasamet`)**.
