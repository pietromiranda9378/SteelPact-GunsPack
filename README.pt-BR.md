[🇧🇷 Português (BR)](README.pt-BR.md) | [🇺🇸 English](README.md)

# SteelPact GunsPack (`v0.5-alpha`) & Steel Pact Tacz/SBW Tweaks (`v1.2.0`)

Pack unificado de armas para **Timeless and Classics Zero (TaCZ 1.1.8)** e mod complementar Forge 1.20.1 do modpack **Steel Pact**.  
19 packs de armas foram curados, deduplicados, balanceados e unificados em um único ZIP (`SteelPact-GunsPack-0.5-Alpha.zip`) junto ao **`steelpact-tacz-sbw-tweaks-1.2.0.jar`**, que **embute `tacz-mesh-loader` (`0.1.6`), `Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`), `TaCZ Overhaul` (`2.1`, customizado) e `LesRaisins Tactical Equipments` (`0.4.4`, customizado e adaptado para o TaCZ 1.1.8) via Forge Jar-in-Jar**, além de corrigir limites de pacote de rede, abas do criativo, ícones 3D, vinheta de gunner do BVP e toggles de HUD.

A partir da **`v0.4-alpha`**, os mods **`Arcana-1.1.4-loader-hybrid.jar`** (**TacZ: Arcana**) e **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** são distribuídos diretamente na release e documentados como **dependências obrigatórias** para que todas as armas do **Tarkov (`eft:*`)** sejam descriptografadas de `recursion/taczpack.dat` sem ficar preto e roxo (sem textura).

---

## 📦 Visão Geral & Estatísticas Verificadas

| Métrica | Valor |
| :--- | :--- |
| **Minecraft / Loader Alvo** | Minecraft `1.20.1` — Forge `47.x` |
| **Versão do TaCZ Alvo** | `tacz-1.20.1-1.1.8-hotfix2` |
| **Namespace do Gunpack** | `steelpact` (`gunpack.meta.json`) |
| **Total de Armas** | **678** |
| **Tipos de Munição** | **287** |
| **Acessórios (Attachments)** | **386** |
| **Arquivos de Som (`.ogg`)** | **8.512** |
| **Entradas no Arquivo ZIP** | **22.350** |
| **Tamanho do ZIP** | **476,39 MB** (`499.530.889` bytes) |

### Armas por Categoria

| Categoria | Quantidade |
| :--- | :---: |
| **Rifle** (`rifle`) | 227 |
| **Pistola** (`pistol`) | 119 |
| **SMG** (`smg`) | 89 |
| **Sniper** (`sniper`) | 76 |
| **Shotgun** (`shotgun`) | 62 |
| **Metralhadora** (`mg`) | 60 |
| **Lançador / RPG** (`rpg`) | 33 |
| **DMR** (`dmr`) | 12 |
| **Total** | **678** |

### Armas por Namespace (19 Packs Unificados)

| Namespace | Armas | Pack de Origem |
| :--- | :---: | :--- |
| `maxstuff` | 93 | Maxstuff Legacy (`maxstuff-legacy-1.8.3_hotfix.jar`) |
| `newpack` | 79 | Alex Kim Pack |
| `suffuse` | 64 | Suffuse Gunpack |
| `cib` | 55 | CIBR |
| `wyyc1991` | 53 | Cold War from 1947–1991 |
| `eft` | 51 | TaCZ from Tarkov v1.6 *(inclui `recursion/taczpack.dat` criptografado)* |
| `ww` | 47 | Enlisted / World War Pack |
| `hamster` | 47 | Hamster / Tactical Pack |
| `daffas_arsenal` | 43 | Daffa's Arsenal (`daffas_arsenal-3.8.0.2.jar`) |
| `qkl` | 27 | ChocolateMan / QKL Pack |
| `arpi` | 22 | ARPI / SXGun Pack |
| `tacz` | 19 | TaCZ Default Gunpack *(armas base selecionadas)* |
| `rainforest` | 17 | Cipacing / Rainforest Pack |
| `rebel` | 14 | Rebel (`Rebel v1.0.8a.zip`) |
| `antiques` | 14 | Relics & Antiques |
| `kpp` | 8 | Gunpowder Revolution / KPP |
| `rfp` | 8 | RFP / Rabasya (`RFP-v1.1.2-release.zip`) |
| `ts` | 6 | Vanguard Armament — Six Chest Launchers *(poly_mesh)* |
| `murasamet` | 6 | KhanPowder *(apenas os 6 launchers AT/RPG, poly_mesh)* |
| `rcp` | 3 | Cold War / RCP Launchers |
| `bhp` | 1 | Browning Hi-Power (`bhp`) |
| `warsaw` | 1 | Warsaw *(apenas o `MK153 SMAW`, poly_mesh)* |

---

## 🛠️ Curadoria, Correções e Balanceamento

- **Deduplicação e Limpeza:** Removidas **163** armas duplicadas, de anime, meme ou cursed entre os packs, e removidos **929** assets não utilizados (sem apagar nenhum dos **8.512** arquivos `.ogg` de som).
- **Novos Launchers AT / RPG / MANPADS (`v0.2-alpha`):** Adicionados 13 lançadores (`ts:fim92` Stinger, `ts:gustavm4` MAAWS, `ts:fgm172` SRAW, `ts:at4_he`, `ts:at4_laser`, `ts:m72law`, `warsaw:mk153_bf4` MK153 SMAW e do KhanPowder `murasamet:at4`, `boys`, `panzerfaust`, `rpg7_og7he`, `rpg7_pg7heat`, `rpg7_pg7vr_tandem_heat`).
- **Correção de Integridade nas `tacz_tags` (`v0.2-alpha`):** Corrigidos 26+ arquivos JSON em `tacz_tags` (incluindo `extended_mag.json`, `light_extended_mag.json`, `sniper_extended_mag.json`, `scope.json`, `grip.json`, `muzzle.json`, `stock.json`, `ar_laser.json` e tags das Thompson do pack `ww`), restaurando 100% da compatibilidade de carregadores estendidos e acessórios nas armas do Tarkov (`eft:*`) e de todo o pack.
- **Assets Criptografados do Tarkov v1.6 (`v0.4-alpha`):** `recursion/taczpack.dat` (`21.920.901` bytes) está preservado intacto na raiz do ZIP unificado. Como o Tarkov v1.6 criptografa todos os modelos, animações e texturas `eft:*` dentro desse arquivo, **`Arcana-1.1.4-loader-hybrid.jar`** + **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** são **obrigatórios em `mods/`** (sem eles, as armas do Tarkov ficam preto e roxo).
- **Correção de JSONs de Idioma (`v0.4-alpha`):** Corrigidas vírgulas faltantes em `assets/antiques/lang/en_us.json` e `assets/ww/lang/en_us.json` que causavam `MalformedJsonException` ao iniciar o jogo, com reempacotamento limpo via `ZipOutputStream`.
- **Rebalanceamento de Precisão:** Aplicado rebalanceamento focado apenas em precisão nos 8 packs adicionados posteriormente para manter consistência com o restante do modpack.
- **Correções Pontuais de Itens e Áudio:**
  - `eft:akmn` renomeada para **`AKM (AKMN)`**.
  - `cib:qlu11` renomeada para **`QLU-131 (35mm)`**.
  - Dano da `maxstuff:nailgun` ajustado para **`3`**.
  - Sons de disparo da **AT4** e **M72** (Cold War) apontados para `rcp:rpg26/shoot`.

---

## ⚙️ Mod Complementar: `Steel Pact Tacz/SBW Tweaks` (`v1.2.0`)

Incluído neste repositório ([`steelpact-tacz-sbw-tweaks/`](steelpact-tacz-sbw-tweaks)) e distribuído junto ao gunpack como `steelpact-tacz-sbw-tweaks-1.2.0.jar`.

### Funcionalidades
1. **Mesh Loaders e Addons Integrados (`Jar-in-Jar`):**
   - Integra **`tacz-mesh-loader` (`0.1.6`)**, **`Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`)**, **`TaCZ Overhaul` (`2.1`)** e **`LesRaisins Tactical Equipments` (`0.4.4`)** diretamente dentro de `META-INF/jarjar/`.
   - **Customizações no `TaCZ Overhaul` (`2.1`):**
     - **PiP:** opcional e **desabilitado por padrão** (`fakePipEnabled = false`).
     - **Physical Item Drops:** **desabilitado por padrão** (`physicalItemDrop = false`).
     - **First-Person Body:** **habilitado por padrão**, desativável no `F8` / `steelpact_tweaks-client.toml` (`enableFirstPersonBody`).
     - **Gun Durability / Desgaste / Travamento:** **desabilitado por padrão**, ativável no `F8` / `steelpact_tweaks-common.toml` (`enableGunDurability`).
     - **Advanced Health System** e **Free Aim:** **habilitados por padrão**.
     - **Experimental Voxel Gore:** **removido completamente** (mixins removidos e toggle bloqueado).
   - **Customizações no `LesRaisins Tactical Equipments` (`0.4.4`, adaptado para o TaCZ `1.1.8-hotfix2`):**
     - **Karambit:** **removida** (arquivos/receita removidos e ícone da aba criativa trocado para `lrtactical:dagger`).
     - **Flash Shield:** deixa o jogador **50% mais lento** (`-0.50` `MULTIPLY_TOTAL` em `MOVEMENT_SPEED`) na mão principal e secundária.
2. **Toggles de HUD & Overhaul In-Game (`F8` ou Mods → Config):**
   - **TaCZ:** Ocultar Crosshair (mira), Hitmarker e Killfeed / Kill Amount.
   - **Superb Warfare (BVP):** Ocultar Crosshair (mira), Hitmarker, Killfeed (`KillMessage`) e ligar/desligar a **Vinheta de Gunner do BVP**.
3. **Correção de Limite de Pacote/Compressão (`ClientboundCustomPayloadPacketMixin`, `CompressionDecoderMixin`):**
   - Expande o limite de custom payload de `1 MB` (`1.048.576`) para **`32 MB`** (`33.554.432`) e o limite do decodificador de compressão de `8 MB` (`8.388.608`) para **`64 MB`** (`67.108.864`).
   - Evita desconexões com `Invalid player data` / `Payload may not be larger than 1048576 bytes` ao entrar em mundos com 678+ armas no TaCZ.
4. **Correções nas Abas do Criativo do TaCZ (`GunItemBuilderMixin` e `onBuildCreativeTabContents`):**
   - Remapeia ícones de abas cujas armas base foram removidas (`tacz:m249` → `rfp:m249_t`, `tacz:hk_mp5a5` → `eft:mp5`, `tacz:ak47` → `daffas_arsenal:ak47`, `tacz:ai_awp` → `maxstuff:ai_awp`, `tacz:glock_17` → `eft:mp443`, `tacz:db_short` → `suffuse:spas12`).
   - Remove itens com `GunId` não registrado nas abas criativas em `EventPriority.LOWEST`, evitando ícones invisíveis/quebrados.
5. **Ícones 3D no Inventário para o Alex Kim Pack (`GunItemRendererWrapperMixin`):**
   - Renderiza armas `newpack:*` como modelos 3D nos slots da GUI (`1.05x` para pistolas e `0.52x` para armas longas) com recorte OpenGL `RenderSystem.enableScissor` para não invadir os slots vizinhos.
6. **Vinheta de Gunner para Veículos do BVP (`VehicleCrosshairOverlayMixin`):**
   - Renderiza `bvp_gunner_vignette.png` por baixo do retículo vetorial e do HUD padrão do BVP/SBW em assentos fechados de veículos terrestres/navais (`isEnclosed` / `HidePassenger == true` e `ExposedToFire == false`), excluindo automaticamente technicals/torretas abertas e aeronaves (`AIRPLANE`, `HELICOPTER`, `DRONE`). Ligável/desligável via `F8`.

### Compilando o Mod Complementar a partir do Código-Fonte
Requer **Java 17** e **Gradle 9.3.1** (ou compatível com NeoForged ModDev `2.0.141`), além das referências locais `compileOnly` para `BVP-SBWv1.0eval-hf5.jar` e `tacz-1.20.1-1.1.8-hotfix2.jar` em `steelpact-tacz-sbw-tweaks/build.gradle`:

```powershell
cd steelpact-tacz-sbw-tweaks
gradle clean build --no-daemon
```

JAR gerado em: `steelpact-tacz-sbw-tweaks/build/libs/steelpact-tacz-sbw-tweaks-1.2.0.jar`.

---

## 🚀 Instalação

### Requisitos
- **Minecraft:** `1.20.1`
- **Forge:** `47.x`
- **Timeless and Classics Zero (TaCZ):** `1.1.8-hotfix2`
- **TacZ: Arcana + SimpleBedrockModel Arcana Compat (OBRIGATÓRIOS para o Tarkov `eft:*`):**
  - `Arcana-1.1.4-loader-hybrid.jar` *(coremod Forge ModLauncher `ITransformationService` / `IModLocator` — não pode ser embutido via Jar-in-Jar, por isso precisa ficar direto em `<minecraft>/mods/`)*
  - `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`
  - Ambos os JARs já vão anexados na Release do GitHub! Sem eles, as armas do Tarkov (`eft:*`) ficam preto e roxo porque suas texturas e modelos ficam criptografados em `recursion/taczpack.dat`.
- **Mesh Loaders, TaCZ Overhaul e LRTactical:** **já embutidos no `steelpact-tacz-sbw-tweaks-1.2.0.jar`** *(remova versões avulsas de `tacz-mesh-loader`, `Senkos-Mesh-Loader`, `TaCZ_Overhaul` e `lrtactical` de `<minecraft>/mods/`, se existirem)*.
- **Superb Warfare (fork BVP)** *(opcional, para tweaks de HUD e vinheta de gunner)*: `BVP-SBW` (`0.8.9-bvp.1`)

### Passo a Passo
1. Baixe os 4 arquivos na [Release do GitHub (`v0.5-alpha`)](https://github.com/pietromiranda9378/SteelPact-GunsPack/releases/tag/v0.5-alpha):
   - `SteelPact-GunsPack-0.5-Alpha.zip`
   - `steelpact-tacz-sbw-tweaks-1.2.0.jar`
   - `Arcana-1.1.4-loader-hybrid.jar`
   - `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`
2. Coloque `SteelPact-GunsPack-0.5-Alpha.zip` dentro de `<minecraft>/tacz/`.
3. Coloque `steelpact-tacz-sbw-tweaks-1.2.0.jar`, `Arcana-1.1.4-loader-hybrid.jar` e `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar` dentro de `<minecraft>/mods/`.
4. **Limpe packs/JARs antigos** para evitar duplicatas ou conflitos de ID:
   - Remova o `SteelPact-GunsPack-0.4-Alpha.zip` / `0.3-Alpha.zip` / `0.2-Alpha.zip` / `0.1-Alpha.zip` e quaisquer ZIPs/pastas antigos individuais de `<minecraft>/tacz/` *(mantenha o placeholder `tacz_default_gun/gunpack.meta.json`, se existir)*.
   - Remova o `steelpact-tacz-sbw-tweaks` (`1.0.0`/`1.1.0`), `tacz-mesh-loader`, `Senkos-Mesh-Loader`, `TaCZ_Overhaul` e `lrtactical` avulsos, versão padrão do `simplebedrockmodel` (se houver duplicata), além de `daffas_arsenal-3.8.0.2.jar` e `maxstuff-legacy-1.8.3_hotfix.jar` de `<minecraft>/mods/`.
5. Inicie o Minecraft `1.20.1` Forge. Pressione **`F8`** dentro do jogo (ou acesse **Mods → Steel Pact Tacz/SBW Tweaks → Config**) para ajustar as opções de HUD e a vinheta de gunner.

---

## 🙏 Créditos

Todos os modelos 3D, animações, sons e designs originais pertencem aos respectivos criadores dos packs unificados:  
**TaCZ Team**, **Tarkov Pack (Recursion / EFT)**, **Cold War 1947–1991**, **Suffuse**, **Daffa's Arsenal**, **Maxstuff**, **RFP / Rabasya**, **Rebel**, **Cipacing**, **Alex Kim (`newpack`)**, **SXGun**, **CIBR**, **Relics & Antiques**, **ChocolateMan (`qkl`)**, **Gunpowder Revolution**, **Enlisted (`ww`)**, **Vanguard Armament (`ts`)**, **Warsaw** e **KhanPowder (`murasamet`)**.
