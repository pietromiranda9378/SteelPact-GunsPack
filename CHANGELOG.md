# Changelog

## `[v0.1-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.0.0` — 2026-11-29

### 🇺🇸 English
- **Unified Gunpack (`SteelPact-GunsPack-0.1-Alpha.zip`):**
  - Merged 16 TaCZ 1.1.8 gunpacks into one `steelpact` pack: **665 weapons** (`227` rifles, `119` pistols, `89` SMGs, `76` snipers, `62` shotguns, `60` MGs, `20` RPGs, `12` DMRs), **278 ammo types**, **367 attachments**, **7,930 `.ogg` sounds**.
  - Removed 163 duplicate/anime/meme/cursed weapons and pruned 929 unused non-sound files.
  - Preserved `recursion/taczpack.dat` for encrypted Tarkov v1.6 (`eft:*`) assets.
  - Applied accuracy-only rebalance across the 8 newly added packs.
  - Fixed `eft:akmn` (`AKM (AKMN)`), `cib:qlu11` (`QLU-131 (35mm)`), `maxstuff:nailgun` (damage `3`), and Cold War AT4/M72 shoot sounds (`rcp:rpg26/shoot`).
- **Companion Mod (`steelpact-tacz-sbw-tweaks-1.0.0.jar`):**
  - Added in-game config screen (`F8` / Mods → Config) with 6 independent toggles to hide Crosshair, Hitmarker, and Killfeed in both TaCZ and Superb Warfare.
  - Added `ClientboundCustomPayloadPacketMixin` (32 MB) and `CompressionDecoderMixin` (64 MB) to prevent `Invalid player data` disconnects.
  - Added `GunItemBuilderMixin` and `onBuildCreativeTabContents` creative-tab filter for clean TaCZ tabs.
  - Added `GunItemRendererWrapperMixin` 3D GUI icon rendering with OpenGL scissor clipping for `newpack:*` (Alex Kim) weapons (`1.05x` pistols, `0.52x` long guns).
  - Added `VehicleCrosshairOverlayMixin` black letterbox borders for `tap_*` 2D vehicle gunsights in Superb Warfare.

### 🇧🇷 Português (BR)
- **Gunpack Unificado (`SteelPact-GunsPack-0.1-Alpha.zip`):**
  - Unificados 16 packs do TaCZ 1.1.8 no namespace `steelpact`: **665 armas** (`227` rifles, `119` pistolas, `89` SMGs, `76` snipers, `62` shotguns, `60` MGs, `20` RPGs, `12` DMRs), **278 munições**, **367 acessórios** e **7.930 sons `.ogg`**.
  - Removidas 163 armas duplicadas/anime/meme/cursed e 929 arquivos não-sonoros não utilizados.
  - Preservado `recursion/taczpack.dat` para os assets criptografados do Tarkov v1.6 (`eft:*`).
  - Aplicado rebalanceamento apenas de precisão nos 8 novos packs integrados.
  - Ajustados `eft:akmn` (`AKM (AKMN)`), `cib:qlu11` (`QLU-131 (35mm)`), dano da `maxstuff:nailgun` (`3`) e som de tiro da AT4/M72 (`rcp:rpg26/shoot`).
- **Mod Complementar (`steelpact-tacz-sbw-tweaks-1.0.0.jar`):**
  - Adicionada tela de configuração in-game (`F8` ou Mods → Config) com 6 toggles independentes para ocultar Crosshair, Hitmarker e Killfeed no TaCZ e no Superb Warfare.
  - Adicionados `ClientboundCustomPayloadPacketMixin` (32 MB) e `CompressionDecoderMixin` (64 MB) para corrigir desconexões de `Invalid player data`.
  - Adicionados `GunItemBuilderMixin` e filtro `onBuildCreativeTabContents` para corrigir ícones das abas criativas do TaCZ.
  - Adicionado `GunItemRendererWrapperMixin` com ícones 3D e scissor clipping OpenGL para armas `newpack:*` do Alex Kim Pack (`1.05x` pistolas, `0.52x` armas longas).
  - Adicionado `VehicleCrosshairOverlayMixin` para bordas pretas (letterbox) em miras 2D `tap_*` de veículos no Superb Warfare.
