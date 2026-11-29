[🇧🇷 Português (BR)](README.pt-BR.md) | [🇺🇸 English](README.md)

# SteelPact GunsPack (`v0.1-alpha`) & Steel Pact Tacz/SBW Tweaks (`v1.0.0`)

Pack unificado de armas para **Timeless and Classics Zero (TaCZ 1.1.8)** e mod complementar Forge 1.20.1 do modpack **Steel Pact**.  
16 packs de armas foram curados, deduplicados, balanceados e unificados em um único ZIP (`SteelPact-GunsPack-0.1-Alpha.zip`) junto ao **`steelpact-tacz-sbw-tweaks-1.0.0.jar`**, que corrige limites de pacote de rede, ícones nas abas do criativo, renderização 3D no inventário e adiciona toggles in-game de HUD para TaCZ e Superb Warfare.

---

## 📦 Visão Geral & Estatísticas Verificadas

| Métrica | Valor |
| :--- | :--- |
| **Minecraft / Loader Alvo** | Minecraft `1.20.1` — Forge `47.x` |
| **Versão do TaCZ Alvo** | `tacz-1.20.1-1.1.8-hotfix2` |
| **Namespace do Gunpack** | `steelpact` (`gunpack.meta.json`) |
| **Total de Armas** | **665** |
| **Tipos de Munição** | **278** |
| **Acessórios (Attachments)** | **367** |
| **Arquivos de Som (`.ogg`)** | **7.930** |
| **Entradas no Arquivo ZIP** | **20.887** |
| **Tamanho do ZIP** | **438,81 MB** (`460.128.169` bytes) |

### Armas por Categoria

| Categoria | Quantidade |
| :--- | :---: |
| **Rifle** (`rifle`) | 227 |
| **Pistola** (`pistol`) | 119 |
| **SMG** (`smg`) | 89 |
| **Sniper** (`sniper`) | 76 |
| **Shotgun** (`shotgun`) | 62 |
| **Metralhadora** (`mg`) | 60 |
| **Lançador / RPG** (`rpg`) | 20 |
| **DMR** (`dmr`) | 12 |
| **Total** | **665** |

### Armas por Namespace (16 Packs Unificados)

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
| `rcp` | 3 | Cold War / RCP Launchers |
| `bhp` | 1 | Browning Hi-Power (`bhp`) |

---

## 🛠️ Curadoria, Correções e Balanceamento

- **Deduplicação e Limpeza:** Removidas **163** armas duplicadas, de anime, meme ou cursed entre os packs, e removidos **929** assets não utilizados (sem apagar nenhum dos **7.930** arquivos `.ogg` de som).
- **Assets Criptografados do Tarkov v1.6:** Preservado `recursion/taczpack.dat` na raiz do ZIP unificado para que todos os modelos e texturas `eft:*` carreguem corretamente (sem textura roxa/preta).
- **Rebalanceamento de Precisão:** Aplicado rebalanceamento focado apenas em precisão nos 8 packs adicionados posteriormente para manter consistência com o restante do modpack.
- **Correções Pontuais de Itens e Áudio:**
  - `eft:akmn` renomeada para **`AKM (AKMN)`**.
  - `cib:qlu11` renomeada para **`QLU-131 (35mm)`**.
  - Dano da `maxstuff:nailgun` ajustado para **`3`**.
  - Sons de disparo da **AT4** e **M72** (Cold War) apontados para `rcp:rpg26/shoot`.

---

## ⚙️ Mod Complementar: `Steel Pact Tacz/SBW Tweaks` (`v1.0.0`)

Incluído neste repositório ([`steelpact-tacz-sbw-tweaks/`](steelpact-tacz-sbw-tweaks)) e distribuído junto ao gunpack como `steelpact-tacz-sbw-tweaks-1.0.0.jar`.

### Funcionalidades
1. **Toggles de HUD In-Game (`F8` ou Mods → Config → `steelpact_tweaks-client.toml`):**
   - **TaCZ:** Ocultar Crosshair (mira), Hitmarker e Killfeed / Kill Amount.
   - **Superb Warfare:** Ocultar Crosshair (mira), Hitmarker e Killfeed (`KillMessage`).
2. **Correção de Limite de Pacote/Compressão (`ClientboundCustomPayloadPacketMixin`, `CompressionDecoderMixin`):**
   - Expande o limite de custom payload de `1 MB` (`1.048.576`) para **`32 MB`** (`33.554.432`) e o limite do decodificador de compressão de `8 MB` (`8.388.608`) para **`64 MB`** (`67.108.864`).
   - Evita desconexões com `Invalid player data` / `Payload may not be larger than 1048576 bytes` ao entrar em mundos com 665+ armas no TaCZ.
3. **Correções nas Abas do Criativo do TaCZ (`GunItemBuilderMixin` e `onBuildCreativeTabContents`):**
   - Remapeia ícones de abas cujas armas base foram removidas (`tacz:m249` → `rfp:m249_t`, `tacz:hk_mp5a5` → `eft:mp5`, `tacz:ak47` → `daffas_arsenal:ak47`, `tacz:ai_awp` → `maxstuff:ai_awp`, `tacz:glock_17` → `eft:mp443`, `tacz:db_short` → `suffuse:spas12`).
   - Remove itens com `GunId` não registrado nas abas criativas em `EventPriority.LOWEST`, evitando ícones invisíveis/quebrados.
4. **Ícones 3D no Inventário para o Alex Kim Pack (`GunItemRendererWrapperMixin`):**
   - Renderiza armas `newpack:*` como modelos 3D nos slots da GUI (`1.05x` para pistolas e `0.52x` para armas longas) com recorte OpenGL `RenderSystem.enableScissor` para não invadir os slots vizinhos.
5. **Bordas Pretas (Letterbox) em Miras 2D do Superb Warfare (`VehicleCrosshairOverlayMixin`):**
   - Preenche bordas pretas (`0xFF000000`) ao redor das miras 2D de veículos `tap_*` (exceto `tap_jetcas`).

### Compilando o Mod Complementar a partir do Código-Fonte
Requer **Java 17** e **Gradle 9.3.1** (ou compatível com NeoForged ModDev `2.0.141`), além das referências locais `compileOnly` para `superbwarfare-0.8.9.2-mc1.20.1-65d985a64-all.jar` e `tacz-1.20.1-1.1.8-hotfix2.jar` em `steelpact-tacz-sbw-tweaks/build.gradle`:

```powershell
cd steelpact-tacz-sbw-tweaks
gradle clean build --no-daemon
```

JAR gerado em: `steelpact-tacz-sbw-tweaks/build/libs/steelpact-tacz-sbw-tweaks-1.0.0.jar`.

---

## 🚀 Instalação

### Requisitos
- **Minecraft:** `1.20.1`
- **Forge:** `47.x`
- **Timeless and Classics Zero (TaCZ):** `1.1.8-hotfix2`
- **Superb Warfare** *(opcional, para tweaks de HUD e miras de veículos SBW)*: `0.8.9.2`

### Passo a Passo
1. Baixe os dois arquivos na [Release do GitHub (`v0.1-alpha`)](https://github.com/pietromiranda9378/SteelPact-GunsPack/releases/tag/v0.1-alpha):
   - `SteelPact-GunsPack-0.1-Alpha.zip`
   - `steelpact-tacz-sbw-tweaks-1.0.0.jar`
2. Coloque `SteelPact-GunsPack-0.1-Alpha.zip` dentro de `<minecraft>/tacz/`.
3. Coloque `steelpact-tacz-sbw-tweaks-1.0.0.jar` dentro de `<minecraft>/mods/`.
4. **Limpe packs/JARs antigos** para evitar duplicatas ou conflitos de ID:
   - Remova os 16 ZIPs/pastas antigos individuais de `<minecraft>/tacz/` *(mantenha o placeholder `tacz_default_gun/gunpack.meta.json`, se existir)*.
   - Remova os mods avulsos `daffas_arsenal-3.8.0.2.jar` e `maxstuff-legacy-1.8.3_hotfix.jar` de `<minecraft>/mods/` (ambos já estão integrados no `SteelPact-GunsPack-0.1-Alpha.zip`).
5. Inicie o Minecraft `1.20.1` Forge. Pressione **`F8`** dentro do jogo (ou acesse **Mods → Steel Pact Tacz/SBW Tweaks → Config**) para ajustar as opções de HUD.

---

## 🙏 Créditos

Todos os modelos 3D, animações, sons e designs originais pertencem aos respectivos criadores dos 16 packs unificados:  
**TaCZ Team**, **Tarkov Pack (Recursion / EFT)**, **Cold War 1947–1991**, **Suffuse**, **Daffa's Arsenal**, **Maxstuff**, **RFP / Rabasya**, **Rebel**, **Cipacing**, **Alex Kim (`newpack`)**, **SXGun**, **CIBR**, **Relics & Antiques**, **ChocolateMan (`qkl`)**, **Gunpowder Revolution** e **Enlisted (`ww`)**.
