# SteelPact GunsPack `v0.2-alpha` + Steel Pact Tacz/SBW Tweaks `v1.0.0`

---

## 🇧🇷 Português (BR)

Atualização `v0.2-alpha` do **SteelPact GunsPack** para **TaCZ 1.1.8 (Minecraft 1.20.1 Forge)** com novos lançadores antitanque/antiaéreos, correção completa das tags de acessórios/carregadores e vinheta de gunner para o BVP no **`steelpact-tacz-sbw-tweaks-1.0.0.jar`**.

### Novidades da `v0.2-alpha`
- **+13 Launchers AT / RPG / MANPADS (`678` armas no total, `287` munições, `386` acessórios, `8.512` sons `.ogg`):**
  - **Vanguard Armament (`ts`):** `FIM-92 Stinger`, `M3E1 MAAWS (Carl Gustaf M4)`, `FGM-172A SRAW`, `AT4 HE`, `AT4 Laser`, `M72 LAW`.
  - **Warsaw (`warsaw`):** `MK153 SMAW` *(RORSCH Mk-1 excluído)*.
  - **KhanPowder (`murasamet`):** `AT-4 HEAT`, `Boys Anti-Tank Rifle`, `Panzerfaust HEAT`, `RPG-7 OG-7 HE`, `RPG-7 PG-7V HEAT`, `RPG-7 PG-7VR Tandem HEAT`.
- **Correção das `tacz_tags`:** corrigidos todos os arquivos de tags de carregadores estendidos (`extended_mag`, `light_extended_mag`, `sniper_extended_mag`), miras, grips, bocais, coronhas e lasers — agora os carregadores estendidos equipam normalmente no Tarkov (`eft:*`) e demais packs, sem erro ao criar mundos.
- **`steelpact-tacz-sbw-tweaks-1.0.0.jar` atualizado:**
  - Adicionada **Vinheta de Gunner do BVP** (aparece por baixo do retículo e HUD padrão em veículos fechados, ignorando technicals/torretas abertas e aeronaves; toggle no `F8`).
  - Removido o código antigo de borda preta `tap_*`.

### Instalação Rápida
1. Baixe os 2 arquivos abaixo.
2. Substitua o `SteelPact-GunsPack-0.1-Alpha.zip` pelo `SteelPact-GunsPack-0.2-Alpha.zip` em `.minecraft/tacz/`.
3. Atualize o `steelpact-tacz-sbw-tweaks-1.0.0.jar` em `.minecraft/mods/` *(certifique-se de ter `tacz-mesh-loader` + `Senkos-Mesh-Loader` para os novos launchers em `poly_mesh`)*.

---

## 🇺🇸 English

`v0.2-alpha` update for **SteelPact GunsPack** on **TaCZ 1.1.8 (Minecraft 1.20.1 Forge)** adding 13 AT/RPG/MANPADS launchers, full attachment/magazine tag fixes, and BVP gunner vignette support in **`steelpact-tacz-sbw-tweaks-1.0.0.jar`**.

### What's New in `v0.2-alpha`
- **+13 AT / RPG / MANPADS Launchers (`678` weapons total, `287` ammo types, `386` attachments, `8,512` `.ogg` sounds):**
  - **Vanguard Armament (`ts`):** `FIM-92 Stinger`, `M3E1 MAAWS (Carl Gustaf M4)`, `FGM-172A SRAW`, `AT4 HE`, `AT4 Laser`, `M72 LAW`.
  - **Warsaw (`warsaw`):** `MK153 SMAW` *(RORSCH Mk-1 excluded)*.
  - **KhanPowder (`murasamet`):** `AT-4 HEAT`, `Boys Anti-Tank Rifle`, `Panzerfaust HEAT`, `RPG-7 OG-7 HE`, `RPG-7 PG-7V HEAT`, `RPG-7 PG-7VR Tandem HEAT`.
- **`tacz_tags` Integrity Fix:** repaired all extended-mag (`extended_mag`, `light_extended_mag`, `sniper_extended_mag`), scope, grip, muzzle, stock, and laser tags — extended magazines now equip properly on Tarkov (`eft:*`) and all packs with zero `ResourceLocationException` on world creation.
- **Updated `steelpact-tacz-sbw-tweaks-1.0.0.jar`:**
  - Added **BVP Gunner Vignette** overlay rendered beneath SBW's default vector reticle and HUD for enclosed ground/naval vehicle gunners (auto-excludes open-top technicals/external turrets and aircraft; toggle via `F8`).
  - Removed legacy `tap_*` black letterbox border code.

### Quick Install
1. Download both assets below.
2. Replace `SteelPact-GunsPack-0.1-Alpha.zip` with `SteelPact-GunsPack-0.2-Alpha.zip` in `.minecraft/tacz/`.
3. Update `steelpact-tacz-sbw-tweaks-1.0.0.jar` in `.minecraft/mods/` *(requires `tacz-mesh-loader` + `Senkos-Mesh-Loader` for the new `poly_mesh` launchers)*.

---

## 🔐 Assets & SHA-256 Checksums

| File | Size | SHA-256 |
| :--- | :---: | :--- |
| `SteelPact-GunsPack-0.2-Alpha.zip` | `476.05 MB` (`499,173,296` bytes) | `45f6d5a4014500f7759c598bd6aeed06f2b4e0dd10457c6bb53e8d7cc3e428d9` |
| `steelpact-tacz-sbw-tweaks-1.0.0.jar` | `84.18 KB` (`86,205` bytes) | `a3468af0be4eda667eec827678eeb421fb28d658c69d25cbad59660de9b3d0b3` |
