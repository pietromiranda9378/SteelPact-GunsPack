# Changelog

## `[v0.56-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Curated keybinds + full subfolder configs with versioned one-time migration (`DefaultConfigInstaller` v2):**
  - Bundled all **224** curated `key_*` keybinds from `custom-devtesting` (plus `key_key.steelpact.factions:key.keyboard.p`, with `lastServer:` cleared and `renderDistance:15`).
  - Synced **115** curated mod config files (66 flat + 49 nested in `Mekanism/`, `voicechat/`, `waila/`, `roughlyenoughitems/`, `explosionoverhaul/`, `hbmConfig/`, `mezz_config/`, `QuantifiedAPI/`, `ragdollified/`, `chunky/`), excluding caches/backups/personal files.
  - Added version marker `config/.steelpact_defaults_version` (`2`): on clients, applies updated configs and merges keybinds/options **once** (saving backups in `config/.steelpact_backup_v1/` and `options.txt.pre-steelpact-v2.bak`) while preserving personal settings (`lastServer`, `lang`, audio volumes, `fullscreen`, `gamma`, `mouseSensitivity`, `maxFps`, resource packs). Dedicated servers remain strictly non-forced.

### 🇧🇷 Português (BR)
- **Keybinds curadas + configs em subpastas com migração única versionada (`DefaultConfigInstaller` v2):**
  - Incluídas todas as **224** keybinds curadas do `custom-devtesting` (mais `key_key.steelpact.factions:key.keyboard.p`, com `lastServer:` limpo e `renderDistance:15`).
  - Sincronizados **115** arquivos de configuração (66 na raiz + 49 em subpastas: `Mekanism/`, `voicechat/`, `waila/`, `roughlyenoughitems/`, `explosionoverhaul/`, `hbmConfig/`, `mezz_config/`, `QuantifiedAPI/`, `ragdollified/`, `chunky/`), excluindo caches, backups e arquivos pessoais.
  - Adicionado marcador de versão `config/.steelpact_defaults_version` (`2`): no cliente, aplica os configs e mescla as keybinds/opções **uma única vez** (com backup em `config/.steelpact_backup_v1/` e `options.txt.pre-steelpact-v2.bak`), preservando preferências pessoais (`lastServer`, `lang`, volumes, `fullscreen`, `gamma`, `mouseSensitivity`, `maxFps`, resource packs). No servidor dedicado permanece estritamente não forçado.

---

## `[v0.55-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Dedicated Server log spam fix (`Attempted to load class com/tacz/guns/client/resource/ClientIndexManager for invalid dist DEDICATED_SERVER` every tick):**
  - Guarded `GunDebloatManager.purgeClientMap()` and the `ClientIndexManager` revision check inside `GunDebloatManager.ensureApplied()` with `FMLEnvironment.dist == Dist.CLIENT` (matching `AmmoDebloatManager`), stopping the 20×/sec `RuntimeDistCleaner` error flood on dedicated servers.

### 🇧🇷 Português (BR)
- **Correção de spam de erros no servidor dedicado (`Attempted to load class com/tacz/guns/client/resource/ClientIndexManager for invalid dist DEDICATED_SERVER` a cada tick):**
  - Protegidos `GunDebloatManager.purgeClientMap()` e a verificação de `ClientIndexManager` em `GunDebloatManager.ensureApplied()` com `FMLEnvironment.dist == Dist.CLIENT` (seguindo o mesmo padrão de `AmmoDebloatManager`), eliminando a enxurrada de 20 erros/s no painel do servidor.

---

## `[v0.54-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Critical Dedicated Server crash fix (`Attempted to load class net/minecraft/client/gui/screens/Screen for invalid dist DEDICATED_SERVER`):**
  - Isolated all client-only registrations, keybindings, config screens, HUD/blackout/suppression/sway/missile/tooltip listeners, and GUI openers into **`SteelPactTweaksClient`**, invoked strictly via `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)`.
  - Removed all direct `net.minecraft.client.*`, `net.minecraftforge.client.*`, and `*Client`/`*Screen` references from `SteelPactTweaksMod`, `TarkovHealthNet` (`BlackoutPacket`, `SuppressionImmunityPacket`), `ArmorerWorkbenchHandler`, and `BlueprintCatalogHandler`.
  - Guarded `DefaultConfigInstaller.installDefaultOptions` to client only (`Dist.CLIENT`) and removed the duplicate `OverhaulFreeAimConfigMixin` entry from `"client"` in `steelpact_tweaks.client.mixins.json` (remains active in common `"mixins"`).

### 🇧🇷 Português (BR)
- **Correção crítica de crash em servidor dedicado (`Attempted to load class net/minecraft/client/gui/screens/Screen for invalid dist DEDICATED_SERVER`):**
  - Isolados todos os registros, atalhos, telas, HUDs, tooltips e handlers exclusivos de cliente em **`SteelPactTweaksClient`**, carregado exclusivamente via `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)`.
  - Removidas todas as referências diretas a `net.minecraft.client.*`, `net.minecraftforge.client.*`, `*Client` e `*Screen` de `SteelPactTweaksMod`, `TarkovHealthNet` (`BlackoutPacket`, `SuppressionImmunityPacket`), `ArmorerWorkbenchHandler` e `BlueprintCatalogHandler`.
  - `DefaultConfigInstaller.installDefaultOptions` agora roda apenas no cliente (`Dist.CLIENT`), e removida a entrada duplicada de `OverhaulFreeAimConfigMixin` no bloco `"client"` de `steelpact_tweaks.client.mixins.json`.

---

## `[v0.53-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Fixed server-side TaCZ tracers on ALL guns (incl. `RPK-74M`) + `Full Tracer` mode:**
  - Moved tracer evaluation in `EntityKineticBulletTracerMixin` from `shoot(DDFLorg/joml/Vector2d;)V` (bypassed by ~95% of TaCZ guns firing via `Projectile.shootFromRotation` / `m_37251_`) to **`writeSpawnData` (`@At("HEAD")`)**, guarded to evaluate **once per bullet on the server** so every player sees the exact same tracer flag and vivid glowing RGB color.
  - Added **`Full Tracer`** pattern (`FULL_TRACER`) in the symmetric `4×2` pattern grid inside the refit menu `TRACER` tab (`C` key).
  - Updated `rgbToFloats` to 4-element RGBA (`[r, g, b, 1.0F]`) matching TaCZ's native `getTracerColorOverride()` contract with vivid incandescent colors (`RED=#FF3030` matching `12g_display.json`, `GREEN=#20FF40`, `YELLOW=#FFE620`, `WHITE=#FFFFFF`, `ORANGE=#FF7018`).

### 🇧🇷 Português (BR)
- **Corrigidos traçantes server-side em TODAS as armas (incl. `RPK-74M`) + opção `Full Tracer`:**
  - Movida a avaliação de traçante em `EntityKineticBulletTracerMixin` de `shoot(DDFLorg/joml/Vector2d;)V` (ignorado por ~95% das armas que disparam via `Projectile.shootFromRotation` / `m_37251_`) para **`writeSpawnData` (`@At("HEAD")`)**, executando **uma única vez por bala no servidor** para todos os jogadores verem exatamente a mesma cor brilhante e frequência.
  - Adicionado o modo **`Full Tracer`** (`FULL_TRACER`) no seletor `TRACER` (agora grade simétrica `4×2` no menu `C`).
  - `rgbToFloats` agora retorna RGBA de 4 posições (`[r, g, b, 1.0F]`) no formato nativo do TaCZ, com cores incandescentes vivas (`Vermelho #FF3030` igual à `12ga`, `Verde #20FF40`, `Amarelo #FFE620`, `Branco #FFFFFF`, `Laranja #FF7018`).

---

## `[v0.52-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Critical FPS Fix (`65539: Invalid key -1` spam eliminated):**
  - Added `InputConstantsGuardMixin` guarding `InputConstants.isKeyDown(long window, int key)` to immediately return `false` when `key < 0` (`GLFW_KEY_UNKNOWN`). Fixes `Golem-Core` (`KeyMappings.isHeld` used by HBM) and `SuperbWarfare` (`VehicleControlBindings`) spamming `2,877+` synchronous `GL ERROR 65539: Invalid key -1 @ Pre render` log blocks (`~10 FPS`) whenever keys are unbound.
- **VSS client CPU tuning (bundled default updated):** lowered `predictionDetail` (`"high"` → `"low"`), `predictionExactDistanceBlocks` (`1024` → `256`), `predictionDistanceBlocks` (`2048` → `1024`), `predictionFarDecorations` (`true` → `false`), `farDynamicQuality` (`2` → `1`), `lodDistanceChunks` (`256` → `128`), and `predictionWorkerThreads` (`0` → `2`) while keeping distant terrain prediction enabled.

### 🇧🇷 Português (BR)
- **Correção crítica de FPS (`65539: Invalid key -1` eliminado):**
  - Adicionado `InputConstantsGuardMixin` bloqueando chamadas a `InputConstants.isKeyDown(window, key)` quando `key < 0` (`GLFW_KEY_UNKNOWN`), retornando `false` imediatamente. Elimina o spam de `2.877+` erros síncronos `GL ERROR 65539: Invalid key -1 @ Pre render` causados por `Golem-Core`/`HBM` e `SuperbWarfare` quando teclas estão desbindadas (que derrubavam o jogo para `~10 FPS`).
- **Ajuste de CPU do VSS (e config padrão atualizada):** reduzidos `predictionDetail` (`low`), `predictionExactDistanceBlocks` (`256`), `predictionDistanceBlocks` (`1024`), `predictionFarDecorations` (`false`), `farDynamicQuality` (`1`), `lodDistanceChunks` (`128`) e `predictionWorkerThreads` (`2`), mantendo a predição de horizonte distante ligada.

---

## `[v0.51-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Realistic `12ga`-matched tracers:** reset `EntityKineticBulletTracerMixin` `getTracerSizeOverride` from `1.6F` to exact native `1.0F` (`0.005F` realistic thin streak used by `tacz:12g` / `maxstuff:12g_db`) and matched `TracerColor.RED` to exact `#FF3030` from `12g_display.json`, balancing `YELLOW` (`#FFE030`), `WHITE` (`#FFF4F0`), `GREEN` (`#30FF4A`), and `ORANGE` (`#FF7B24`) to the same realistic intensity.

### 🇧🇷 Português (BR)
- **Traçantes no padrão realista da `12ga`:** ajustado `getTracerSizeOverride` de `1.6F` para **`1.0F`** exato (mesma espessura fina/realista do `tacz:12g` e `maxstuff:12g_db`) e `TracerColor.RED` para `#FF3030` exato do `12g_display.json`, alinhando `Amarelo` (`#FFE030`), `Branco` (`#FFF4F0`), `Verde` (`#30FF4A`) e `Laranja` (`#FF7B24`) na mesma intensidade.

---

## `[v0.50-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-27

### 🇺🇸 English
- **Embedded `TACZOP` (`taczso-forge-1.20.1-1.4.5.jar`) & `Suppression Mod` (`suppressionmod-1.1.1.jar`) via Jar-in-Jar** inside `steelpact-tacz-sbw-tweaks` (no separate download required).
- **TaCZ Tracers + Nationality Defaults + `Z`-menu Selector:**
  - `TracerSettings` + `EntityKineticBulletTracerMixin` (synced atomically via `writeSpawnData`/`readSpawnData`, zero extra packets) — Russia/USSR/China weapons (incl. **PKM** and **SVD**) default to **Green**; USA/NATO/Brazil/Western default to **Red**.
  - Added **`TRACER`** tab inside `GunRefitScreen` (`Z` key, Survival & Creative) with **5 colors** (`Amarelo`, `Branco`, `Verde`, `Vermelho`, `Laranja`) and **7 patterns** (`1 a cada 3`, `1 a cada 5`, `Últimos 5`, `Últimos 10`, `Últimos 15`, `50% abaixo`, `Sem tracer`), server-validated via `SetTracerSettingsPacket` (ID `10`).
- **Vehicle AP/HE Block Penetration & Destruction (`VehicleBallisticsHandler`):**
  - Integrated with `TaCZ Overhaul`'s persistent `BlockHpData`: autocannon/tank **AP** pierces at `2× .50cal` strength, destroying struck blocks and punching through up to `2` (`20–40mm`) or `4` (`100–125mm`) blocks with spalling behind cover; **HE** detonates on impact with **zero penetration**, destroying the core and cracking surrounding blocks in a blast radius.
- **Voxy Distant Explosion VFX & Crater Sync (`FarExplosionHandler` / `FarExplosionClient`):**
  - Broadcasts `FarExplosionPacket` (ID `11`, `32m–2500m`) for distance-scaled fireball, smoke plume, and debris VFX while calling `VoxelIngestService.tryAutoIngestChunk` on affected chunks so craters update immediately in Neo-Voxy LODs.
- **Post-Sprint Sway & Suppression Tremor (`TacticalSwayClient`):**
  - Temporary figure-8 weapon sway penalty after sprinting (weighted by weapon category & stance) and live aim tremor driven by embedded `Suppression Mod` (respecting Cigarette immunity & Painkillers), configurable via `[sway_and_suppression]` in `steelpact_tweaks-client.toml`.
- **Non-Forced First-Run Default Configs (`DefaultConfigInstaller`):**
  - Bundles curated snapshots of all **66** mod config files (Tweaks, TaCZ, TaCZ Additions, TACZOP, Overhaul, SBW, BVP, Voxy/VSS, Suppression, HBM, etc.) and **96** non-keybind `options.txt` settings; installed **only if absent** on first launch (never overwrites player changes or touches keybinds).

### 🇧🇷 Português (BR)
- **Embutidos via Jar-in-Jar:** `TACZOP` (`taczso-forge-1.20.1-1.4.5.jar`) e `Suppression Mod` (`suppressionmod-1.1.1.jar`) agora vêm integrados no `steelpact-tacz-sbw-tweaks`.
- **Traçantes do TaCZ por nacionalidade + Seletor na aba `Z`:**
  - Padrão automático: Rússia/URSS/China (incluindo **PKM** e **SVD**) em **Verde**; EUA/OTAN/Brasil/Ocidente em **Vermelho**.
  - Nova aba **`TRACER`** no menu `Z` (`GunRefitScreen`, Survival e Criativo) com **5 cores** (`Amarelo`, `Branco`, `Verde`, `Vermelho`, `Laranja`) e **7 padrões** (`1 a cada 3`, `1 a cada 5`, `Últimos 5`, `Últimos 10`, `Últimos 15`, `50% abaixo`, `Sem tracer`), sincronizados atomicamente no pacote de spawn da bala (`SetTracerSettingsPacket` ID `10`).
- **Penetração e destruição de blocos por munição de veículos (`VehicleBallisticsHandler`):**
  - Integrado ao `BlockHpData` do `TaCZ Overhaul`: **AP** de autocanhão/tanque perfura com **o dobro da força da `.50`**, destruindo o bloco atingido e atravessando até `2` (`20–40mm`) ou `4` (`100–125mm`) blocos; **HE** explode no impacto **sem penetrar**, destruindo/danificando blocos em raio.
- **Explosões e crateras no LOD do Voxy (`FarExplosionHandler` / `FarExplosionClient`):**
  - Efeitos de bola de fogo, fumaça e destroços visíveis entre `32m` e `2500m` (`FarExplosionPacket` ID `11`) + atualização imediata das crateras no cache LOD via `VoxelIngestService.tryAutoIngestChunk`.
- **Sway pós-sprint e tremor sob supressão (`TacticalSwayClient`):**
  - Penalidade temporária de sway após correr (escalonada por categoria/postura) e tremor de mira ao vivo sob supressão do `Suppression Mod` (respeitando cigarro/analgésico).
- **Configs padrão NÃO forçadas (`DefaultConfigInstaller`):**
  - Inclui **66** arquivos de config padrão e **96** opções não-bind de `options.txt` aplicados **somente na primeira instalação** (nunca sobrescreve edições do jogador nem mexe em keybinds).

---

## `[v0.49-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-24

### 🇺🇸 English
- **Blueprint Box — Embedded `SteelPact Vehicle Pack` vehicles added (`402` visible vehicles):**
  - Updated `BlueprintCatalogIndex.ensureVehicleMap()` to also index the embedded vehicle pack via `BvpCreativeCatalog.categories()`, `BvpDisabledVehicles.isDisabled(...)`, and `BvpVehicleItem.create(EntityType)` (previously it only read `RegisterContainersEvent.CONTAINERS`, which only holds native SuperbWarfare vehicles).
  - Reused the embedded pack's authoritative category metadata (`tanks`, `ifv_apc`, `light_vehicles`, `jets`, `helicopters`, `prop_aircraft`, `stationary`, `watercraft`) with `SPAA / AA` & `Artilharia` refinement, added `ItemStack.getHoverName()` name fallback, and enabled server-side `IssueCatalogBlueprintPacket` validation for all embedded vehicles.

### 🇧🇷 Português (BR)
- **Caixa de Blueprints — Adicionados todos os `402` veículos visíveis do `SteelPact Vehicle Pack` embutido:**
  - Atualizado `BlueprintCatalogIndex.ensureVehicleMap()` para também indexar o pacote de veículos embutido via `BvpCreativeCatalog.categories()`, `BvpDisabledVehicles.isDisabled(...)` e `BvpVehicleItem.create(EntityType)` (antes ele lia somente `RegisterContainersEvent.CONTAINERS`, que contém apenas os veículos nativos do SuperbWarfare).
  - Aproveitadas as categorias oficiais do pacote (`tanks`, `ifv_apc`, `light_vehicles`, `jets`, `helicopters`, `prop_aircraft`, `stationary`, `watercraft`) com sub-classificação de `SPAA / AA` e `Artilharia`, fallback de nome via `ItemStack.getHoverName()` e validação server-side no `IssueCatalogBlueprintPacket`.

---

## `[v0.48-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-23

### 🇺🇸 English
- **Far TaCZ Bullet Impact VFX (`32m–1500m`, Voxy/LOD visibility):**
  - Added `FarBulletImpactHandler` listening to `AmmoHitBlockEvent` and `EntityHurtByGunEvent.Post`, classifying 7 surface types (`DIRT`, `STONE`, `SAND`, `WOOD`, `METAL`, `WATER`, `ENTITY`) and 4 caliber intensity tiers (`0–3`), rate-limited to `12` packets/tick, and broadcasting only to players `32m–1500m` from the impact.
  - Added `FarBulletImpactClient` + `FarBulletImpactPacket` (ID `9` on `TarkovHealthNet`) spawning distance-scaled, always-visible (`overrideLimiter = true`) surface dust plumes, upward smoke puffs, and hot sparks on metal/vehicle or `.50cal+` hits (`28m–1600m`).

### 🇧🇷 Português (BR)
- **Efeitos de impacto de balas do TaCZ à distância (`32m–1500m`, visível no Voxy/LOD):**
  - Adicionado `FarBulletImpactHandler` escutando `AmmoHitBlockEvent` e `EntityHurtByGunEvent.Post`, classificando 7 superfícies (`DIRT`, `STONE`, `SAND`, `WOOD`, `METAL`, `WATER`, `ENTITY`) e 4 faixas de calibre (`0–3`), com limite de `12` pacotes/tick e envio somente para jogadores entre `32m` e `1500m` do impacto.
  - Adicionado `FarBulletImpactClient` + `FarBulletImpactPacket` (ID `9` no `TarkovHealthNet`) renderizando nuvens de poeira escalonadas pela distância (`addAlwaysVisibleParticle` com `overrideLimiter = true`), fumaça ascendente e faíscas em impactos metálicos/veículos ou `.50cal+` (`28m–1600m`).

---

## `[v0.47-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-23

### 🇺🇸 English
- **Neo-Voxy ↔ Forge 1.20.1 / HBM block compatibility patch:**
  - Added optional mixin config `steelpact_tweaks.voxy.mixins.json` gated by `VoxyCompatMixinPlugin` (active only when `voxy` is installed).
  - Added `VoxySoftwareBakeryMixin` redirecting `BakedModel.getQuads(state, side, rand)` inside Neo-Voxy's `SoftwareModelTextureBakery.bakeBlockModel` to Forge's 5-arg overload `getQuads(state, side, rand, ModelData.EMPTY, renderType)` (with fallback to `null` `RenderType`, then vanilla 3-arg). Fixes **HBM / Golem-Core** connected textures, disguised blocks, and multi-layer models turning invisible or artifacting in distant LODs.

### 🇧🇷 Português (BR)
- **Patch de compatibilidade Neo-Voxy ↔ Forge 1.20.1 / HBM:**
  - Adicionado `steelpact_tweaks.voxy.mixins.json` controlado por `VoxyCompatMixinPlugin` (ativado somente quando `voxy` está instalado).
  - Adicionado `VoxySoftwareBakeryMixin` redirecionando `BakedModel.getQuads(state, side, rand)` dentro de `SoftwareModelTextureBakery.bakeBlockModel` do Neo-Voxy para o overload Forge de 5 argumentos `getQuads(state, side, rand, ModelData.EMPTY, renderType)` (com fallback para `RenderType = null` e 3 argumentos vanilla). Corrige blocos do **HBM / Golem-Core** (texturas conectadas, disfarces e modelos multi-layer) sumindo ou gerando artefatos nos LODs distantes.

---

## `[v0.46-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-23

### 🇺🇸 English
- **Free Blueprint Box / Catalog (`superbwarfare:blueprint_research_table` override):**
  - Overrode right-click on `superbwarfare:blueprint_research_table` (`BlueprintCatalogHandler`) with a cheap Day-1 recipe (planks + paper + crafting table) opening the new **`BlueprintCatalogScreen`** — a free military blueprint browser for all ~600 TaCZ weapons and ~400 SBW/VehiclePack vehicles.
  - Live search bar, **`ARMAS` / `VEÍCULOS`** tabs, filters for **Category**, **Geopolitical Bloc**, **Country**, and **Tier (`T1–T4`)**, interactive 360° 3D gun preview (vehicle container icon preview for vehicles), real stats, HBM `Assembly Machine` cost estimate, free **`EMITIR BLUEPRINT`** issuance, and direct **`BANCADA 3D`** jump for weapons.
  - Extended `PresetBlueprintItem` to support **`Kind = "gun" | "vehicle"`** (`VehicleId`, `Tier`) with clean 3-line tooltips, and added server-authoritative **`IssueCatalogBlueprintPacket`** (ID `8` on `TarkovHealthNet`) enforcing blocklists (`cib:error`, removed guns, hidden vehicles).
  - Updated `ArmorerWorkbenchHandler` to guide players when holding a vehicle blueprint.

### 🇧🇷 Português (BR)
- **Caixa / Catálogo Gratuito de Blueprints (`superbwarfare:blueprint_research_table` sobrescrita):**
  - Sobrescrito o clique direito na `superbwarfare:blueprint_research_table` (`BlueprintCatalogHandler`), com receita barata de Dia 1 (tábuas + papel + bancada), abrindo a nova **`BlueprintCatalogScreen`** — um navegador gratuito de plantas para todas as ~600 armas TaCZ e ~400 veículos SBW/VehiclePack.
  - Busca em tempo real, abas **`ARMAS` / `VEÍCULOS`**, filtros de **Categoria**, **Bloco Geopolítico**, **País** e **Tier (`T1–T4`)**, preview 3D 360° para armas (ícone ampliado para veículos), stats reais, custo estimado no HBM, botão **`EMITIR BLUEPRINT`** (grátis/reutilizável) e atalho **`BANCADA 3D`** para armas.
  - Estendido `PresetBlueprintItem` para **`Kind = "gun" | "vehicle"`** (`VehicleId`, `Tier`) com tooltip limpo de 3 linhas, e adicionado **`IssueCatalogBlueprintPacket`** (ID `8` no `TarkovHealthNet`, server-autoritativo, bloqueando `cib:error`, armas removidas e veículos ocultos).
  - Atualizado `ArmorerWorkbenchHandler` com mensagem clara ao segurar planta de veículo.

---

## `[v0.45-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-22

### 🇺🇸 English
- **Stage 6 — Milestone 2B (`TaczRecipeBlocker`):**
  - Added `TaczRecipeBlocker` (`ServerStartedEvent`) removing all TaCZ `gun_smith_table` crafting recipes from the `RecipeManager` whenever **HBM SteelPact Edition** is installed, keeping `tacz:gun_smith_table` exclusively as the **3D Armorer Workbench** while weapons, ammo, and attachments are produced in HBM's `Assembly Machine`.
  - Paired with **`HBM SteelPact Edition v0.1.3`**, which dynamically registers balanced `Assembly Machine` recipes for every active TaCZ weapon, ammo type, and attachment (skipping all debloated/hidden items) with 9 reusable family Blueprint pools (`discover.sp_*` & `secret.sp_*`).

### 🇧🇷 Português (BR)
- **Etapa 6 — Marco 2B (`TaczRecipeBlocker`):**
  - Adicionado `TaczRecipeBlocker` (`ServerStartedEvent`) removendo todas as receitas de craft da `gun_smith_table` do TaCZ quando o **HBM SteelPact Edition** está instalado, mantendo a `tacz:gun_smith_table` exclusivamente como **Bancada de Armeiro 3D** enquanto armas, munições e attachments são fabricados na `Assembly Machine` do HBM.
  - Em conjunto com **`HBM SteelPact Edition v0.1.3`**, que registra dinamicamente receitas balanceadas na `Assembly Machine` para todas as armas, munições e attachments ativos do TaCZ (pulando ocultos/removidos) com 9 pools reutilizáveis de Blueprints (`discover.sp_*` e `secret.sp_*`).

---

## `[v0.44-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-22

### 🇺🇸 English
- **Hotfix — Startup Mixin Crash (`GunTuckBulletAngleOverrideMixin`):**
  - Removed illegal mixin registration targeting `com.raiiiden.taczadditions.mixin.GunTuckBulletAngleMixin` from `steelpact_tweaks.client.mixins.json` (SpongePowered Mixin forbids targeting another `@Mixin` class, exposed after `mods.toml` load ordering updates in `v0.42-alpha`).

### 🇧🇷 Português (BR)
- **Hotfix — Crash ao abrir (`GunTuckBulletAngleOverrideMixin`):**
  - Removido o registro ilegal de mixin mirando `com.raiiiden.taczadditions.mixin.GunTuckBulletAngleMixin` em `steelpact_tweaks.client.mixins.json` (o SpongePowered Mixin proíbe mirar outra classe `@Mixin`, erro exposto pela nova ordem do `mods.toml` da `v0.42-alpha`).

---

## `[v0.43-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-22

### 🇺🇸 English
- **Stage 6 — Milestone 2A: 3D Armorer Workbench (`tacz:gun_smith_table` override) & `preset_blueprint`:**
  - **New item `steelpact_tweaks:preset_blueprint` (`PresetBlueprintItem`):** physical reusable blueprint storing `GunId`, `BaseName`, `Designation`, `Origin`, and all installed `Attachments` in NBT, with `buildGunFromBlueprint(...)` ready for HBM `Assembly Machine` Option B integration.
  - **Overrode `tacz:gun_smith_table` right-click (`ArmorerWorkbenchHandler`):** opens the custom **3D Armorer Workbench** when holding a TaCZ gun or a `preset_blueprint`.
  - **Interactive 3D GUI (`ArmorerWorkbenchScreen`):**
    - 360° draggable 3D weapon preview with scroll zoom, `360° Auto` toggle, live attachments, and polymorphic `HostAttachmentVariantManager` resolution.
    - Real-time stats panel (`Caliber`, `Damage`, `RPM`, `Muzzle Velocity`, `Weight`, `Ergonomics/ADS`, `ADS Dispersion`, `Base Recoil`).
    - Compatible attachment selector filtered by `allow_attachments` & `AttachmentDebloatManager`.
    - Optional **`Designação Nacional`** and **`Origem / Facção`** fields (works with zero attachments).
    - Server-authoritative **`CreatePresetBlueprintPacket`** (ID `7` on `TarkovHealthNet`) generating the preset blueprint without consuming the prototype.

### 🇧🇷 Português (BR)
- **Etapa 6 — Marco 2A: Bancada de Armeiro 3D (`tacz:gun_smith_table` sobrescrita) & `preset_blueprint`:**
  - **Novo item `steelpact_tweaks:preset_blueprint` (`PresetBlueprintItem`):** blueprint físico reusável salvando `GunId`, `BaseName`, `Designation`, `Origin` e `Attachments` no NBT, com `buildGunFromBlueprint(...)` pronto para a `Assembly Machine` do HBM (Opção B).
  - **Clique direito na `tacz:gun_smith_table` sobrescrito (`ArmorerWorkbenchHandler`):** abre a **Bancada de Armeiro 3D** ao segurar uma arma TaCZ ou um `preset_blueprint`.
  - **Interface 3D interativa (`ArmorerWorkbenchScreen`):**
    - Preview 3D giratório 360° com arrasto do mouse, zoom no scroll, botão `360° Auto`, attachments ao vivo e variantes polimórficas.
    - Painel de estatísticas em tempo real (`Calibre`, `Dano`, `RPM`, `Velocidade`, `Peso`, `Ergonomia / ADS`, `Dispersão ADS`, `Recuo Base`).
    - Seletor realista de attachments filtrado por `allow_attachments` e `AttachmentDebloatManager`.
    - Campos **`Designação Nacional`** e **`Origem / Facção`** (funciona mesmo sem attachments).
    - Packet server-autoritativo **`CreatePresetBlueprintPacket`** (ID `7` no `TarkovHealthNet`) gerando o blueprint sem consumir o protótipo.

---

## `[v0.42-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-22

### 🇺🇸 English
- **Stage 6 Industrial Integration — Milestone 1 (HBM `Assembly Machine` + National Weapon Designation):**
  - **51 balanced `hbm:assembly_machine` recipes** (`data/steelpact_tweaks/recipes/assembly_machine/`, guarded by `forge:mod_loaded("hbm")`):
    - **All 22 previously-uncraftable `SteelPact-SuperbWarfare` ammo/missile items:** `small`/`medium`/`large_autocannon_shell`, `small`/`medium`/`large`/`huge_he_shell`, `tier_1`–`tier_4_armor_piercing_shell`, `tier_1`/`tier_2_heat_shell`, `tier_1`–`tier_3_anti_tank_rocket`, `small`/`medium`/`large_air_to_ground_missile`, `small`/`medium`/`large_surface_to_air_missile`.
    - **All embedded vehicle pack ammo & repair items:** `level_1`/`2`/`3_ap_shell`, `3of26_he_shell`, and `spare_parts` (now requires `steel` + `aluminium` + `rubber`).
    - **24 rebalanced SBW shells/rockets/missiles/bombs/mortar rounds** (`small_shell_*`, `large_shell_*`, `small`/`medium_rocket_*`, `missile_engine`, `javelin_missile`, `medium_anti_air`/`ground_missile`, `large_anti_ground_missile`, `small`/`medium_aerial_bomb`, `mortar_shell*`, `rpg_rocket_*`).
  - **27 crafting-table overrides** (`data/superbwarfare/recipes/` + `data/berts_vehicle_pack/recipes/spare_parts.json`) removing trivial crafting-table recipes so vehicle munitions and spare parts go through HBM industry.
  - **Optional `AFTER` ordering** on `superbwarfare`, `berts_vehicle_pack`, and `hbm` in `mods.toml`, plus `#c:` ↔ `#forge:` `aluminum`/`aluminium` tag bridges (`ingots`, `plates`, `dusts`).
  - **National Weapon Designation foundation (`WeaponDesignationHandler`):** preserves `Base: <Platform> • Origem: <Faction>` in tooltips for renamed TaCZ weapons (even with zero attachments) and adds `/steelpact_rename "<designation>" ["<origin>"]`.

### 🇧🇷 Português (BR)
- **Etapa 6 — Integração Industrial HBM (Marco 1) + Designação Nacional:**
  - **51 receitas balanceadas na `Assembly Machine` do HBM** (`data/steelpact_tweaks/recipes/assembly_machine/`, protegidas por `forge:mod_loaded("hbm")`):
    - **Todos os 22 itens do `SteelPact-SuperbWarfare` antes sem receita:** `small`/`medium`/`large_autocannon_shell`, `small`/`medium`/`large`/`huge_he_shell`, `tier_1`–`tier_4_armor_piercing_shell`, `tier_1`/`tier_2_heat_shell`, `tier_1`–`tier_3_anti_tank_rocket`, `small`/`medium`/`large_air_to_ground_missile`, `small`/`medium`/`large_surface_to_air_missile`.
    - **Itens do pacote de veículos embutido:** `level_1`/`2`/`3_ap_shell`, `3of26_he_shell` e `spare_parts` (`aço` + `alumínio` + `borracha`).
    - **24 munições/foguetes/mísseis/bombas/morteiros do SBW** migrados para a indústria HBM (`small_shell_*`, `large_shell_*`, `small`/`medium_rocket_*`, `missile_engine`, `javelin_missile`, `medium_anti_air`/`ground_missile`, `large_anti_ground_missile`, `small`/`medium_aerial_bomb`, `mortar_shell*`, `rpg_rocket_*`).
  - **27 overrides desativando crafts triviais na crafting table** (`data/superbwarfare/recipes/` + `spare_parts.json`).
  - **Ordenação `AFTER` opcional** para `superbwarfare`, `berts_vehicle_pack` e `hbm` no `mods.toml` + ponte de tags `#c:` ↔ `#forge:` (`aluminum`/`aluminium`).
  - **Base da Designação Nacional (`WeaponDesignationHandler`):** preserva no tooltip `Base: <Arma> • Origem: <Facção>` em armas TaCZ renomeadas (mesmo sem attachments) e adiciona o comando `/steelpact_rename "<designação>" ["<origem>"]`.

---

## `[v0.41-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-21

### 🇺🇸 English
- **Suffuse SVD Dust Cover & OKP-7 Fix + RPK-74M Dovetail/Picatinny Optics (`v0.41-alpha`):**
  - **Restored `suffuse:svd` dust cover:** In `v0.40-alpha`, removing the entire `sight_folded` bone tree also removed the dust cover (`sight_folded`, `bone29`, `bone28`, `bone65`). Restored those bones from backup `svd_geo.json` and stripped **only** the top Picatinny rail (`bone64` and `bone27`).
  - **Fixed `suffuse:svd` OKP-7 clearance:** Removed the `eft:okp7dt` → `maxstuff:sight_okp7_ak` override on `suffuse:svd` (`maxstuff:sight_okp7_ak` has `scope_view.y = 0.4688`, sitting below SVD's `iron_view.y = 13.052`) so `suffuse:svd` uses native `eft:okp7dt` (`scope_view.y = 1.836`, clear above iron sights).
  - **Restored `PSO-1` & `OKP-7` on `maxstuff:rpk_74m`:** Added `#steelpact:optics_dovetail_ak` and `tacz:scope_retro_2x` to `data/maxstuff/tacz_tags/attachments/allow_attachments/rpk_74m.json` (keeping `#steelpact:optics_picatinny` so it accepts both dovetail and Picatinny optics), and added `maxstuff:rpk_74m` to `steelpact_host_variants.json` (`guns` and `exclude_guns`) matching `maxstuff:rpk_74`.

### 🇧🇷 Português (BR)
- **Correção do Dust Cover e OKP-7 da `suffuse:svd` + Miras Dovetail/Picatinny na `maxstuff:rpk_74m` (`v0.41-alpha`):**
  - **Dust cover da `suffuse:svd` restaurado:** Na `v0.40-alpha`, remover toda a árvore `sight_folded` também removeu o dust cover (`sight_folded`, `bone29`, `bone28`, `bone65`). Esses ossos foram restaurados do backup de `svd_geo.json`, mantendo removidos **apenas** o trilho Picatinny superior (`bone64` e `bone27`).
  - **OKP-7 na `suffuse:svd` desobstruída:** Removido o override de `eft:okp7dt` → `maxstuff:sight_okp7_ak` na `suffuse:svd` (pois a `maxstuff:sight_okp7_ak` tem `scope_view.y = 0.4688`, abaixo do `iron_view.y = 13.052` da SVD), passando a usar a `eft:okp7dt` nativa (`scope_view.y = 1.836`, livre acima do iron sight).
  - **`PSO-1` e `OKP-7` de volta na `maxstuff:rpk_74m`:** Adicionados `#steelpact:optics_dovetail_ak` e `tacz:scope_retro_2x` em `data/maxstuff/tacz_tags/attachments/allow_attachments/rpk_74m.json` (mantendo `#steelpact:optics_picatinny` para aceitar tanto dovetail quanto Picatinny), e adicionada `maxstuff:rpk_74m` em `steelpact_host_variants.json` (`guns` e `exclude_guns`) com os mesmos mapeamentos da `maxstuff:rpk_74`.

---

## `[v0.40-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-21

### 🇺🇸 English
- **Global Optics, Dovetail Rail & Hidden-Reference Audit (`v0.40-alpha`):**
  - **Hid duplicate `huinuo:pso11` (PSO-1-1):** Added `huinuo:pso11` to `steelpact_hidden_attachments.json`, set `"hidden": true` in `Huinuo's scope v0.0.8_hotfix.zip`, and removed it from `#steelpact:optics_picatinny` (`68` → `67`), preventing it from appearing as a duplicate PSO-1 on `maxstuff:rpk_74m` and other Picatinny rifles.
  - **Fixed `suffuse:svd` auto-spawning Picatinny rail:** Confirmed via global scan across all 22,505 entries that `suffuse:svd` was the **only** dovetail/PU gun in the entire pack with a `sight_folded` side-mounted Picatinny rail (`6` bones: `sight_folded`, `bone29`, `bone28`, `bone65`, `bone64`, `bone27`). Stripped those rail bones from `assets/suffuse/geo_models/gun/svd_geo.json` so `eft:pso1` (`maxstuff:scope_pso1_ak`), `eft:okp7dt`, and `tacz:scope_retro_2x` mount realistically with no conflicting Picatinny rail.
  - **Cleaned remaining legacy/hidden `allow_attachments` references:** Remapped `#hamster:puscope` → `murasamet:scope_mosin_pu` in `ww:as44` (with host-variant mapping to `hamster:puscope` in `steelpact_host_variants.json`), and removed hidden `maxstuff:loudener` from `maxstuff:deagle`.

### 🇧🇷 Português (BR)
- **Auditoria Global de Miras, Trilho Dovetail e Referências Ocultas (`v0.40-alpha`):**
  - **Ocultada a duplicata `huinuo:pso11` (PSO-1-1):** Adicionada ao `steelpact_hidden_attachments.json`, marcada como `"hidden": true` no `Huinuo's scope v0.0.8_hotfix.zip` e removida de `#steelpact:optics_picatinny` (`68` → `67`), impedindo que apareça no lugar da PSO-1 na `maxstuff:rpk_74m` e demais rifles Picatinny.
  - **Removido o trilho Picatinny automático da `suffuse:svd`:** Confirmado por varredura global em todas as 22.505 entradas que a `suffuse:svd` era a **única** arma dovetail/PU de todo o pack com um trilho Picatinny automático em `sight_folded` (`6` ossos: `sight_folded`, `bone29`, `bone28`, `bone65`, `bone64`, `bone27`). Esses ossos foram removidos do `assets/suffuse/geo_models/gun/svd_geo.json` para que a `eft:pso1` (`maxstuff:scope_pso1_ak`), `eft:okp7dt` e `tacz:scope_retro_2x` encaixem diretamente no corpo da SVD sem trilho Picatinny.
  - **Limpeza das últimas referências legadas/ocultas em `allow_attachments`:** Remapeado `#hamster:puscope` → `murasamet:scope_mosin_pu` na `ww:as44` (com mapeamento host-variant para `hamster:puscope`) e removido `maxstuff:loudener` oculto da `maxstuff:deagle`.

---

## `[v0.39-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-21

### 🇺🇸 English
- **Fixed ADS Eye-Position Misalignment on Polymorphic Optics (`FirstPersonRenderGunHostVariantMixin`):**
  - Added host-gun context push/pop around `FirstPersonRenderGunEvent.applyFirstPersonPositioningTransform` so `getScopeViewPath`, view count, and mount offset always resolve from the active host-variant optic instead of the canonical base item.
  - Fixes `eft:m9130s` (Tarkov Mosin) aligning ADS camera to `murasamet:scope_mosin_pu` while rendering `eft:puscope`, and ensures exact ADS alignment across all polymorphic optics (`PSO-1`, `OKP-7`, `Retro 3x`, `PK-06`, `DeltaPoint`, `ACRO`, `FastFire`).

### 🇧🇷 Português (BR)
- **Correção de Desalinhamento em ADS nas Miras Polimórficas (`FirstPersonRenderGunHostVariantMixin`):**
  - Adicionado contexto da arma hospedeira em `FirstPersonRenderGunEvent.applyFirstPersonPositioningTransform` para que `getScopeViewPath`, número de views e offset venham sempre da variante ativa da arma, e não do item canônico base.
  - Corrige a `eft:m9130s` (Mosin do Tarkov) usando o `scope_view` do `murasamet:scope_mosin_pu` em vez do `eft:puscope`, além de garantir alinhamento exato em todas as demais miras polimórficas (`PSO-1`, `OKP-7`, `Retro 3x`, `PK-06`, `DeltaPoint`, `ACRO`, `FastFire`).

---

## `[v0.38-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-21

### 🇺🇸 English
- **Geometry-Aware AK Stock Compatibility (`ar_stock_adapter*`):**
  - Scanned all AK/RPK/Saiga/VPO/SVD `.geo` models for `ar_stock_adapter*` bones (`24` found) and restored `#steelpact:stock_ar_buffer` on the **`22`** active guns that actually render a buffer-tube adapter (`cib:type56`, `eft:ak107`, `aks74um`, `svds`, `vpo209`, `maxstuff:ak107/108/109/12/15/19/22/308/74m/9`, `dragonuv_svds`, `rpk16`, `rpk_74m`, `saiga12`, `suffuse:svd`, `tacz:ak47`, `tacz:rpk`).
  - AKs **without** `ar_stock_adapter` (`eft:ak74m`, `ak74n`, `akmn`, `aks74un`, `ak101`–`ak105`, `maxstuff:ak63e`, `ak_alpha`, `rpk_74`, `dragonuv_svdm`, etc.) remain strictly limited to OEM/standard stocks + `#steelpact:stock_ak_pt` (`eft:stock_pt3`, `eft:stock_zhukov`) so nothing ever floats.

### 🇧🇷 Português (BR)
- **Compatibilidade de Coronhas em AKs Guiada pelo `.geo` (`ar_stock_adapter*`):**
  - Escaneados todos os modelos `.geo` de AK/RPK/Saiga/VPO/SVD procurando ossos `ar_stock_adapter*` (`24` encontrados) e restaurada a tag `#steelpact:stock_ar_buffer` exclusivamente nas **`22`** armas ativas que realmente exibem adaptador de buffer tube (`cib:type56`, `eft:ak107`, `aks74um`, `svds`, `vpo209`, `maxstuff:ak107/108/109/12/15/19/22/308/74m/9`, `dragonuv_svds`, `rpk16`, `rpk_74m`, `saiga12`, `suffuse:svd`, `tacz:ak47`, `tacz:rpk`).
  - As AKs **sem** `ar_stock_adapter` (`eft:ak74m`, `ak74n`, `akmn`, `aks74un`, `ak101`–`ak105`, `maxstuff:ak63e`, `ak_alpha`, `rpk_74`, `dragonuv_svdm`, etc.) continuam travadas em coronhas OEM padrão + `#steelpact:stock_ak_pt` (`eft:stock_pt3`, `eft:stock_zhukov`).

---

## `[v0.37-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-21

### 🇺🇸 English
- **Symmetric Real-World Caliber Muzzle Compatibility (`steelpact:muzzle_*`):**
  - Replaced all remaining `#eft:muzzle_*` and bare `eft:muzzle_762x39` pack-locked tags across EFT rifles (`ak74m`, `ak74n`, `akmn`, `aks74um`, `ak101`–`ak109`, `akm_moe`, `adar`, `g36c`, `g36k`, `m4`, `m4sopmod2`, `vpo209`) with symmetric `#steelpact:muzzle_<caliber>` tags (`remEftMuz=0`).
  - Fixed `eft:aks74um` pack typo (`#eft:muzzle_556` → `#steelpact:muzzle_545`).
  - Added `eft:muzzle_silencer_tgp_a` to both **`#steelpact:muzzle_545`** and **`#steelpact:muzzle_762x39`** (compatible with AK-74/AKS-74U/AK-105/AKMN/AK-103/AK-104/etc.).
  - Expanded real-world multi-caliber suppressors: `eft:muzzle_silencer_hybrid46` (9mm, .45 ACP, 5.56, 5.45, 7.62×39, .308, 7.62×54R, heavy), `eft:rotex2` (9mm/4.6 + 5.56), and added dedicated `#steelpact:muzzle_9x39` and `#steelpact:muzzle_127x55` tags.
- **Migrated All Remaining Legacy/Pack-Locked Tags (`174` `allow_attachments` files, `139` legacy tags, `20` `tacz_default_gun` synced):**
  - Converted `#tacz:pistol_sight`/`#tacz:scope_pistol` → `#steelpact:optics_pistol_micro`, `#cib:lmg_scope` & legacy `#tacz:scope*` → `#steelpact:optics_picatinny` (or `optics_dovetail_ak`), `#tacz:muzzle_shotgun`/`#cib:muzzle_shotgun` → `#steelpact:muzzle_12g`, `#tacz:amr_muzzle_silencer`/`#cib:muzzle_sniper` → `#steelpact:muzzle_heavy` / `#steelpact:muzzle_762_nato`, `#tacz:ar15grip`/`#maxstuff:ar15grip` → `#steelpact:grips_universal`, `#tacz:laser` → `#steelpact:lasers_universal`.
  - Fixed previously unprocessed `eft:ak108`, `eft:ak109`, `eft:akm_moe`, and `maxstuff:ak74m`.
- **Strict AK Stock Rule (`remAkArStock=0`):**
  - Removed `#steelpact:stock_ar_buffer` and `#tacz:stock` from `44` AK/RPK/Saiga/VPO/SVD family guns so AR stocks never float on AK receivers.
  - AKs now accept strictly their own OEM/standard stocks (`#tacz:oem_stock` / `oem_stock_*`) plus `#steelpact:stock_ak_pt` (`eft:stock_pt3` and `eft:stock_zhukov` only).

### 🇧🇷 Português (BR)
- **Compatibilidade Simétrica de Muzzles/Supressores por Calibre Real (`steelpact:muzzle_*`):**
  - Substituídas todas as tags travadas `#eft:muzzle_*` (incluindo o typo `"eft:muzzle_762x39"` sem `#` em `ak103`/`ak104`) por `#steelpact:muzzle_<calibre>` em todas as armas do EFT (`remEftMuz=0`).
  - Corrigida a `eft:aks74um` (`#eft:muzzle_556` → `#steelpact:muzzle_545`).
  - **`eft:muzzle_silencer_tgp_a`** liberado para **ambos `#steelpact:muzzle_545` e `#steelpact:muzzle_762x39`** (AK-74, AKS-74U, AKMN, AK-103, AK-104, etc.).
  - Supressores multi-calibre reais atualizados (`eft:muzzle_silencer_hybrid46`, `eft:rotex2`) + novas tags `#steelpact:muzzle_9x39` e `#steelpact:muzzle_127x55`.
- **Migração das Tags Legadas Restantes (`174` arquivos `allow_attachments`, `139` tags migradas, `20` sincronizadas em `tacz_default_gun`):**
  - Eliminados `#tacz:pistol_sight`, `#cib:lmg_scope`, `#tacz:muzzle_shotgun`, `#cib:muzzle_shotgun`, `#tacz:amr_muzzle_silencer`, `#cib:muzzle_sniper`, `#tacz:ar15grip`, `#tacz:stock_ak`, `#eft:stock_ak_1`, etc., e atualizadas `eft:ak108`, `eft:ak109`, `eft:akm_moe` e `maxstuff:ak74m`.
- **Regra Estrita de Coronhas em AKs (`remAkArStock=0`):**
  - Removidas coronhas de AR (`#steelpact:stock_ar_buffer` / `#tacz:stock`) de `44` armas da família AK/RPK/Saiga/VPO/SVD para nada flutuar.
  - Agora AKs aceitam **somente** suas coronhas padrão OEM + `#steelpact:stock_ak_pt` (`eft:stock_pt3` e `eft:stock_zhukov`).

---

## `[v0.36-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Polymorphic Single-Item Attachments (`HostAttachmentVariantManager` + `steelpact_host_variants.json`):**
  - Eliminated incompatible duplicate clutter by collapsing cross-pack optics that require different `scope_pos`/riser geometry into **single canonical items** that automatically switch `.geo` model, texture, LOD, `scope_view`, `zoom`, `fov`, `show_mount`, ADS sensitivity, thermal flag, and `TACZOP` PiP ocular geometry per host gun via 6 synchronized client Mixins (`TimelessApiHostVariantMixin`, `AttachmentRenderHostVariantMixin`, `BedrockGunModelHostVariantMixin`, `CameraSetupHostVariantMixin`, `MouseHandlerHostVariantMixin`, `ScopeThermalHostVariantMixin`). Also supports optional per-rule `offset: [x, y, z]`.
  - Canonical mappings: `eft:pso1` (`maxstuff:scope_pso1_ak` on `ak63e`/`rpk_74`/`suffuse:svd`), `eft:okp7dt` (`tacz:sight_okp7` on Picatinny, `maxstuff:sight_okp7_ak` on `maxstuff`/`suffuse:svd`), `murasamet:scope_mosin_pu` (`eft:puscope`, `hamster:puscope`, `ww:pyu`), `tacz:scope_retro_2x` (`maxstuff:retro_2x_ak`), plus pistol↔rifle micro-dots (`huinuo:pk06`, `deltapoint`, `acro`, `fastfire`).
- **Complete Attachment Debloat & Real-World Compatibility (`AttachmentDebloatManager` + `steelpact:*` Tags):**
  - Removed `[tacz1.1.6]yishu_att_pack_v1.0.1.zip` (56/57 exact clones + broken `viewpoint_3x` + polluted all 43 `#tacz:*` tags) and cleaned `Huinuo's scope v0.0.8_hotfix.zip` (stripped 6 polluted `#tacz:scope*` tags, 21 `allow_attachments` overrides, and 11 junk/duplicate entries while keeping unique Russian/Western optics).
  - Hidden `65` junk/meme/WIP/broken/duplicate/backing attachment IDs (`steelpact_hidden_attachments.json`) in Creative tabs and Creative Refit (`Z`), keeping backing models registered so `HostAttachmentVariantManager` and legacy saves never break. All aesthetic color variants preserved.
  - Strict pack tie-breaker applied after physical fit & accuracy/zoom/LOD gates: `eft > murasamet > suffuse > huinuo > rfp > maxstuff > cib > tacz`.
  - Rebuilt 20 clean `data/steelpact/tacz_tags/attachments/*.json` pools and updated `622` gun `allow_attachments` files (`379` muzzle caliber fixes, `538` grip/laser rail checks, `402` optic geometry upgrades). Grips and lasers remain universal on any gun with `grip_pos`/`laser_pos`.
- **Structural Dust-Cover & `mount` Bone Fixes + Unrealistic Gun Cleanup:**
  - Detached plain dust covers from `mount` on `eft:ak74m`, `ak101`–`ak105`, and `tacz:fn_fal` (`railcover`), renamed `eft:ak74n` `mount` → `cover_base`, and fixed misnamed `eft:aks74un` selector/hammer group (`mount` → `selector_mount_fixed`) so rifles never spawn open-top or lose their fire selector.
  - Stripped `"scope"` from `6` guns with no `scope_pos` (`hamster:type99`, `newpack:m1918`, `qkl:colt1860`, `qkl:m1851navy`, `suffuse:saddam_golden_ak`, `ts:m72law`).
  - Hidden `10` unrealistic/fictional/meme guns in `GunDebloatManager` (`maxstuff:z80`, `maxstuff:nailgun`, `maxstuff:potassium_power`, `wyyc1991:emak`, `wyyc1991:emak_burst`, `wyyc1991:m41a`, `wyyc1991:m41s`, `wyyc1991:dc56`, `wyyc1991:p50`, `tacz:lonetrail`), keeping `cib:error` (uncraftable admin/debug gun) and `newpack:hl2_9mm`.

### 🇧🇷 Português (BR)
- **Attachments Polimórficos — 1 Único Item, Modelo Adaptativo por Arma (`HostAttachmentVariantManager` + `steelpact_host_variants.json`):**
  - Duplicatas que não podiam ficar em um único modelo foram unificadas em **1 único item canônico** que troca automaticamente `.geo`, textura, LOD, `scope_view`, `zoom`, `fov`, `show_mount`, sensibilidade ADS, thermal e ocular PiP do `TACZOP` conforme a arma hospedeira (via 6 Mixins sincronizados + suporte opcional a `offset: [x, y, z]`).
  - Exemplos: `eft:pso1` (vira `maxstuff:scope_pso1_ak` em `ak63e`/`rpk_74`/`suffuse:svd`), `eft:okp7dt` (vira `tacz:sight_okp7` em Picatinny e `maxstuff:sight_okp7_ak` em `maxstuff`/`suffuse:svd`), `murasamet:scope_mosin_pu` (`eft`/`hamster`/`ww`), `tacz:scope_retro_2x` (`maxstuff:retro_2x_ak`) e micro-dots pistola↔rifle (`huinuo:pk06`, `deltapoint`, `acro`, `fastfire`).
- **Debloat Completo & Compatibilidade Realista (`AttachmentDebloatManager` + Tags `steelpact:*`):**
  - Desativado `[tacz1.1.6]yishu_att_pack_v1.0.1.zip` (56/57 clones + `viewpoint_3x` quebrada + poluição das 43 tags `#tacz:*`) e limpo `Huinuo's scope v0.0.8_hotfix.zip` (removidas 6 tags poluídas, 21 overrides de `allow_attachments` e 11 itens lixo/duplicados, mantendo as miras exclusivas).
  - Ocultados `65` attachments lixo/meme/WIP/quebrados/duplicados (`steelpact_hidden_attachments.json`) no criativo e no menu `Z` (mantendo modelos base registrados para `host_variants` e saves antigos). **Todas as variantes de cor estéticas foram preservadas.**
  - Ordem de prioridade por pack no empate técnico (após encaixe físico → precisão/zoom/LOD): `eft > murasamet > suffuse > huinuo > rfp > maxstuff > cib > tacz`.
  - Geradas 20 tags `steelpact:*` limpas e atualizados `622` arquivos `allow_attachments` (`379` muzzles por calibre, `538` checagens de grip/laser livre com trilho, `402` miras por geometria real).
- **Correção Estrutural de Dust Covers & `mount` + Remoção de Armas Irrealistas:**
  - Separado o dust cover de `mount` em `eft:ak74m`, `ak101`–`ak105` e `tacz:fn_fal` (`railcover`), renomeado `mount` → `cover_base` em `eft:ak74n` e corrigido `eft:aks74un` (`mount` → `selector_mount_fixed` para o seletor/martelo não sumir).
  - Removido slot `"scope"` das `6` armas sem `scope_pos` (`hamster:type99`, `newpack:m1918`, `qkl:colt1860`, `qkl:m1851navy`, `suffuse:saddam_golden_ak`, `ts:m72law`).
  - Ocultadas `10` armas irrealistas/ficcionais/meme no `GunDebloatManager` (`maxstuff:z80`, `maxstuff:nailgun`, `maxstuff:potassium_power`, `wyyc1991:emak`, `wyyc1991:emak_burst`, `wyyc1991:m41a`, `wyyc1991:m41s`, `wyyc1991:dc56`, `wyyc1991:p50`, `tacz:lonetrail`), mantendo `cib:error` (admin/debug sem receita) e `newpack:hl2_9mm`.

---

## `[v0.35-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Fixed Scopes Clipping Into Eye When Firing (1P78 Kashtan, 1P76, etc.):** Lowered `recoilVisualZ` from `6.5` to `2.0` in `Preset: Squad ICO` (and live `taczadditions-client.toml`), and lowered `taczso` `gunPullback` from `0.35` to `0.18` in `taczso-client.toml` so firing kickback never pushes close-eye optics past the camera near-clip plane.
- **Rifle `fireKick` Reduced by 20% (`FreeAimFireKickMixin`):** Applied `0.80×` to `"rifle"` hipfire/ADS `fireKick` (AK-74M: `3.40° → 2.72°` hip, `2.55° → 2.04°` standing ADS, `2.21° → 1.77°` crouched ADS, `~0.85°–0.90°` prone ADS).
- **Full `TACZOP` (`taczso`) Config Tab in `F8` (`TweaksConfigScreen`):** Added a 4th top tab **`TACZOP`** with 3 sub-tabs (**`PiP / Blur`**, **`Vidro / Lente`**, **`Retículo`**) exposing all live `TaczSoConfig.CLIENT` options via reflection (mode cycler `OFF/INLINE/FAKE/REAL`, `gunPullback` with clipping warning, blurs, lens tint/edge/shadow/reflection/distortion/aberration/imperfections, reticle glow/blur/ghost/parallax/distortion/aberration) with instant Portuguese hover tooltip cards.

### 🇧🇷 Português (BR)
- **Correção das Miras Entrando no Olho ao Atirar (1P78 Kashtan, 1P76, etc.):** Reduzido `recoilVisualZ` de `6.5` para `2.0` no `Preset: Squad ICO` (e em `taczadditions-client.toml`) e reduzido `gunPullback` de `0.35` para `0.18` em `taczso-client.toml`, impedindo que o coice empurre a ocular para dentro do near-clip da câmera.
- **`Fire Kick` de Fuzis Reduzido em 20% (`FreeAimFireKickMixin`):** Multiplicador `0.80×` aplicado em rifles (ex: AK-74M: `3.40° → 2.72°` hipfire, `2.55° → 2.04°` ADS em pé, `2.21° → 1.77°` ADS agachado, `~0.85°–0.90°` ADS deitado).
- **Aba Completa do `TACZOP` (`taczso`) no `F8` (`TweaksConfigScreen`):** Adicionada a 4ª aba **`TACZOP`** com 3 sub-abas (**`PiP / Blur`**, **`Vidro / Lente`**, **`Retículo`**), expondo ao vivo todas as opções de `TaczSoConfig.CLIENT` via reflexão (modo `OFF/INLINE/FAKE/REAL`, `gunPullback` com aviso de clipping, blurs, vidro/eyebox/reflexos/distorção e retículo/glow/paralaxe) com cards de tooltip instantâneos em português.

---

## `[v0.34-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Dynamic Recoil-Driven `fireKick` (`FreeAimFireKickMixin` + `GunRecoilMixin`):**
  - Replaced `TaCZ Additions`'s flat global `fireKick` with a per-weapon dynamic kick driven directly by each gun's configured `GunRecoil` curve (`TarkovRecoilStandardizer` EFT patterns, `FAL 0.62×`, `MG 1.55×`, legacy/bolt preserved) plus `TacZAdditionsConfig.COMMON` recoil multipliers.
  - Uses the `F8` `Fire Kick` slider as the global multiplier (`2.5 = 1.0×`).
  - Stance curve calibrated per spec:
    - **Standing / Crouching Hipfire:** high kick (e.g., SMG `~1.60°`, FAL `~2.12°`, Rifle `~3.40°`, Pistol `~4.00°`, LMG `~5.28°`, Shotgun/Sniper `~9.50°`).
    - **Prone Hipfire:** identical to standing hipfire (stays high).
    - **Standing ADS:** slightly lower (`0.75×`, e.g., Rifle `~2.55°`).
    - **Crouched ADS:** steadier (`0.65×`, e.g., Rifle `~2.21°`).
    - **Prone ADS / Supported HMG Low-Wall Rest:** drops close to `~1.0°` (`0.65°–1.75°`, Rifle `1.00°`, LMG `1.17°`).
  - Eliminated double camera+barrel recoil in `GunRecoilMixin`: when Free Aim is enabled, hipfire camera climb is zeroed (`0.0×`) so 100% of recoil drives the physical barrel `fireKick`, while ADS blends in a light `22%` tactile shoulder punch (scaled by pose/cover).
- **Squad ICO Handling Preset (`F8 → TaCZ Additions → Inércia/Zoom → Preset: Squad ICO`):** One-click button applying grounded Squad ICO handling (`cameraAbsorb=0.22`, `lag=0.30`, `deadzoneYaw=3.5°`, `deadzonePitch=2.5°`, `maxYaw=14°`, `maxPitch=12°`, `deadzoneReturn=1.8`, `edgeReturn=5.5`, `smoothing=16.0`, `translate=0.0`, `fireKick=2.5`, `fireKickSpread=0.8`, `moveInfluence=28.0`, `fallInfluence=22.0`).
- **Live `TACZOP` (`taczso`) PiP Scopes Toggle (`F8 → Geral / HUD`):** Reflection-based `TACZOP: PiP Scopes` toggle switching `TaczSoConfig.CLIENT.mode` between `INLINE` (ON, single-render true PiP compatible with Embeddium/shaders) and `OFF` (full-screen stock zoom for higher FPS) immediately without restarting. Safely shows `N/A` if `taczso` is not installed.

### 🇧🇷 Português (BR)
- **`Fire Kick` Dinâmico Movido pelo Recuo Real de Cada Arma (`FreeAimFireKickMixin` + `GunRecoilMixin`):**
  - Substituído o `fireKick` fixo global do `TaCZ Additions` por kick dinâmico lido diretamente das curvas de `GunRecoil` configuradas (`TarkovRecoilStandardizer`: padrão EFT por categoria, `FAL 0.62×`, `MG 1.55×`, legadas/bolt preservadas) mais os multiplicadores do `taczadditions-common.toml`.
  - O slider `Fire Kick` no `F8` agora funciona como escala global (`2.5 = 1.0×`).
  - Curva por postura:
    - **Sem mirar (em pé ou agachado):** kick mais alto (ex: SMG `~1.60°`, FAL `~2.12°`, Rifle `~3.40°`, Pistola `~4.00°`, LMG `~5.28°`, Shotgun/Sniper `~9.50°`).
    - **Deitado sem mirar:** mantém o **mesmo** kick alto de pé sem mirar.
    - **Mirando (ADS) em pé:** ligeiramente menor (`0.75×`, ex: Rifle `~2.55°`).
    - **Mirando agachado:** mais firme (`0.65×`, ex: Rifle `~2.21°`).
    - **Mirando deitado / apoiado em mureta (HMG):** cai para perto de `~1.0°` (`0.65°–1.75°`, Rifle `1.00°`, LMG `1.17°`).
  - Removido o recuo duplo câmera+cano no `GunRecoilMixin`: com Free Aim ativo, o recuo de câmera no hipfire é `0.0×` (100% no cano via `fireKick`), e no ADS aplica apenas `22%` de impacto tátil escalado pela postura.
- **Preset `Squad ICO` no `F8` (`TaCZ Additions → Inércia/Zoom → Preset: Squad ICO`):** Botão de um clique aplicando manuseio calibrado estilo Squad (deadzone firme, inércia equilibrada, retorno suave, sem deslize cosmético e `fireKick = 2.5`).
- **Botão `TACZOP: PiP Scopes` no `F8` (`Geral / HUD`):** Alterna ao vivo (sem reiniciar) o `taczso` entre `INLINE` (ON, PiP real compatível com Embeddium/shaders) e `OFF` (zoom tela inteira, maior FPS). Mostra `N/A` com segurança caso o `taczso` não esteja instalado.

---

## `[v0.33-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **True Physical Barrel-to-Bullet Alignment (`PhysicalBarrelAim` + `GunMuzzleCaptureMixin` + `ClientFreeAimSyncMixin` + `GunTuckBulletAngleOverrideMixin`):**
  - Replaced `FreeAimHandler`-only sync with the **final rendered viewmodel barrel vector** (`MuzzleCache.muzzleForwardDirection`, stamped at `TAIL` of `GunItemRendererWrapper.cacheMuzzlePosition`), so **every** visual rotation physically steers bullet trajectory: Free Aim, `GunMovement` sway/inertia, `Strafe` tilt, `Recoil Kick`, `Gun Tuck`, Minecraft hand bobbing, and `BedrockGunModel` weapon animations.
  - Projected barrel slopes cleanly from `ITEM_MODEL_FOV_DYNAMICS` into `WORLD_FOV_DYNAMICS` (`tan(itemFov/2) / tan(worldFov/2)`), fixing severe bullet-vs-reticle divergence inside magnified scopes (2×, 4×, 8×, 12×...) when `affectAiming = true` or during gun sway.
  - Runs whenever server-side `freeAimAffectsBulletAngle` is enabled (even if Free Aim itself is toggled off) and bypasses `GunTuckBulletAngleMixin` when `ServerFreeAimTracker.isEnforced()` to avoid double-counting Gun Tuck upward pitch.
  - Gracefully falls back to FOV-projected `FreeAimHandler` when a gun lacks a `muzzle_flash` bone, and resets to `(0, 0)` in third-person (`F5`).
- **Creative-Only All-Attachments Refit Menu (`GunRefitScreenCreativeMixin` + `TarkovHealthNet.CreativeRefitAttachmentPacket`):**
  - In **Creative mode only**, opening TaCZ's refit menu (`Z`) and selecting any attachment slot lists **all registered compatible attachments** for that slot (deduplicated, sorted alphabetically, full pagination & tooltips) without needing to grab them one by one into the inventory.
  - Clicking an attachment installs it straight onto the gun via a server-authoritative packet (`sender.isCreative()` + `IGun.allowAttachment` validation). Survival and Adventure modes remain 100% vanilla TaCZ.

### 🇧🇷 Português (BR)
- **Alinhamento Físico Real pelo Cano do Viewmodel (`PhysicalBarrelAim` + `GunMuzzleCaptureMixin` + `ClientFreeAimSyncMixin` + `GunTuckBulletAngleOverrideMixin`):**
  - Substituído o sync baseado apenas em `FreeAimHandler` pelo **vetor final real da ponta do cano** (`MuzzleCache.muzzleForwardDirection`, capturado no `TAIL` de `GunItemRendererWrapper.cacheMuzzlePosition`): agora **tudo que é visual** influencia fisicamente a trajetória da bala — Free Aim, `GunMovement` (balanço/inércia), `Strafe`, `Recoil Kick`, `Gun Tuck`, bobbing de mão e animações do `BedrockGunModel`.
  - Corrigida a projeção entre `ITEM_MODEL_FOV_DYNAMICS` e `WORLD_FOV_DYNAMICS` (`tan(itemFov/2) / tan(worldFov/2)`), eliminando o desvio absurdo dentro de scopes/lunetas (2×, 4×, 8×, 12×...) mesmo com `affectAiming = true`.
  - Ativo sempre que `freeAimAffectsBulletAngle` estiver ligado no servidor (mesmo com o Free Aim desligado), e impede dupla contagem do `Gun Tuck` via `GunTuckBulletAngleOverrideMixin`.
  - Fallback automático com projeção de FOV caso a arma não tenha osso `muzzle_flash`, e retorno para `(0, 0)` em 3ª pessoa (`F5`).
- **Todos os Attachments no Menu `Z` Apenas no Criativo (`GunRefitScreenCreativeMixin` + `TarkovHealthNet.CreativeRefitAttachmentPacket`):**
  - **Somente no modo Criativo**, ao abrir o menu de refit do TaCZ (`Z`) e selecionar um slot (mira, boca, coronha, empunhadura, laser, pente), **todos os attachments compatíveis** registrados no modpack aparecem paginados e com tooltips completos, equipando direto na arma sem precisar pegar um por um no inventário.
  - Validado no servidor (`sender.isCreative()` + `allowAttachment`). Sobrevivência e Aventura continuam 100% normais.

---

## `[v0.32-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Fixed `TaCZ Additions` Free Aim Shot Deviation (`ClientFreeAimSyncMixin` + `LocalPlayerShootFreeAimSyncMixin`):**
  1. Removed the erroneous double `ItemFovScale` multiplication from `ClientFreeAimSyncMixin` (`v0.30`–`v0.31`): `GunMovementMixin.applyFreeAim()` already scales the viewmodel inside the item pass by `tan(ITEM_MODEL_FOV/2) / tan(WORLD_FOV/2)` so raw `(yawOffset, pitchOffset)` match the visual barrel NDC directly. Scaling them a second time made bullets undershoot the barrel whenever `WORLD_FOV != ITEM_MODEL_FOV` (e.g., high FOV, sprint FOV, or ADS transitions).
  2. Added `LocalPlayerShootFreeAimSyncMixin` hooking `LocalPlayerShoot.lambda$doShoot$3` right before `SimpleChannel.sendToServer(Object)` — `TaCZ Additions`'s built-in `FreeAimShotSyncMixin` targets `lambda$doShoot$2`, which no longer sends shoot packets in TaCZ `1.2.0-hotfix2`, causing rapid fire and flick shots to fire with stale previous-tick offsets.
  3. Added a 2-tick keepalive heartbeat in `ClientFreeAimSyncMixin.onClientTick` while holding a gun with a non-zero offset so `ServerFreeAimTracker`'s 5-tick staleness timeout never snaps bullets back to crosshair `(0, 0)` when the player pauses their mouse inside the deadzone.
- **Instant Hover Tooltip Cards in `TweaksConfigScreen` (`F8`):** Added descriptive Portuguese hover tooltip cards (`Tooltip.create(...)`, zero hover delay) to every slider and toggle across all tabs (especially all 5 `TaCZ Additions` sub-tabs), explaining what each option does, whether it affects bullet trajectory or is cosmetic-only, and what changes visually in-game.

### 🇧🇷 Português (BR)
- **Correção Definitiva do Desvio de Tiro no Free Aim do `TaCZ Additions` (`ClientFreeAimSyncMixin` + `LocalPlayerShootFreeAimSyncMixin`):**
  1. Removida a multiplicação duplicada por `ItemFovScale` no `ClientFreeAimSyncMixin` (`v0.30`–`v0.31`): o `GunMovementMixin.applyFreeAim()` já aplica a escala `tan(ITEM_MODEL_FOV/2) / tan(WORLD_FOV/2)` no passe do item para que o cano na tela coincida diretamente com `(yawOffset, pitchOffset)` puros no mundo. Multiplicar de novo fazia o tiro sair curto (abaixo/para trás do cano) sempre que `WORLD_FOV != ITEM_MODEL_FOV`.
  2. Adicionado `LocalPlayerShootFreeAimSyncMixin` em `LocalPlayerShoot.lambda$doShoot$3` imediatamente antes de `SimpleChannel.sendToServer(Object)`: o `FreeAimShotSyncMixin` nativo do `TaCZ Additions` apontava para `lambda$doShoot$2`, que não envia mais o pacote de disparo no TaCZ `1.2.0-hotfix2`, fazendo rajadas e flicks saírem com ângulo atrasado do tick anterior.
  3. Adicionado heartbeat a cada 2 ticks no `ClientFreeAimSyncMixin.onClientTick` enquanto houver offset ativo na arma, evitando que o timeout de 5 ticks do `ServerFreeAimTracker` zere o tiro de volta pro centro `(0, 0)` ao parar o mouse dentro da deadzone.
- **Cards de Explicação ao Passar o Mouse no `F8` (`TweaksConfigScreen`):** Adicionados tooltips instantâneos (sem atraso) em todos os sliders e botões de todas as abas (incluindo todas as 5 sub-abas do `TaCZ Additions`), explicando em português para que serve cada ajuste, se afeta o tiro ou é apenas visual, e o efeito visual dentro do jogo.

---

## `[v0.31-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Hotfix — Forge JPMS Crash (`NoClassDefFoundError: org/spongepowered/asm/synthetic/args/Args$1`):** Replaced `@ModifyArgs` in `ClientFreeAimSyncMixin` with a direct `@Redirect` on `ModNetworking.sendFreeAim(FF)V`, avoiding Mixin's synthetic `Args$1` class on Forge 1.20.1.

### 🇧🇷 Português (BR)
- **Hotfix — Crash no carregamento (`NoClassDefFoundError: org/spongepowered/asm/synthetic/args/Args$1`):** Trocado `@ModifyArgs` por `@Redirect` direto em `ModNetworking.sendFreeAim(FF)V` no `ClientFreeAimSyncMixin`, eliminando a classe sintética `Args$1` incompatível com o classloader JPMS do Forge 1.20.1.

---

## `[v0.30-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Removed `TaCZ Overhaul` Free Aim Completely (`OverhaulFreeAimConfigMixin` + `OverhaulAimRecoilMixin` + `OverhaulFreeAimShotRev18Mixin`):** Permanently disabled Overhaul's `FreeAimConfig.enabled()`, `AimRecoilRev13` (`step`/`advance`/`begin`/`capture`/`rotate`), and `FreeAimShotRev18.shoot` deflection. **`TaCZ Additions`** is now the sole Free Aim / recoil-kick system (keeping the camera steady during hipfire recoil).
- **Fixed `TaCZ Additions` Free Aim Bullet Deviation (`ClientFreeAimSyncMixin`):** Projected the client-reported `(yawOffset, pitchOffset)` using `ItemFovScale.forAiming(aimingProgress)` — matching the exact visual rotation computed by `GunMovementMixin.applyFreeAim()` so shots leave strictly along the rendered barrel/sight line at any FOV or zoom level. Updated `TaczAdditionsFreeAimMixin` / `TaczAdditionsServerFreeAimMixin` to follow `TaCZ Additions` config directly (no longer gated by the removed Overhaul toggle).
- **Full In-Game `TaCZ Additions` Config UI with Sliders (`TweaksConfigScreen` `F8`):** Rebuilt the `TaCZ Additions` tab into **5 organized sub-pages** (`Free Aim`, `Kick/Física`, `Hip/ADS`, `Strafe/Recuo`, `Inércia/Zoom`) exposing **every client setting** from `taczadditions-client.toml` as live sliders and toggles (including **`Limite Horiz.` / `Limite Vert.`** `0°–60°`, deadzones, camera absorb, lag, smoothing, return speeds, roll, translate, fire kick, strafe, recoil visual, inertia, and variable zoom). Removed the obsolete `Weapon Immersion System` toggle from `Geral / HUD`.

### 🇧🇷 Português (BR)
- **Remoção Completa do Free Aim do `TaCZ Overhaul` (`OverhaulFreeAimConfigMixin` + `OverhaulAimRecoilMixin` + `OverhaulFreeAimShotRev18Mixin`):** Desativados permanentemente `FreeAimConfig.enabled()`, `AimRecoilRev13` e o desvio de tiro `FreeAimShotRev18.shoot`. O **`TaCZ Additions`** agora é o único sistema de Free Aim / kick (mantendo a tela parada no recuo).
- **Correção do Desvio de Tiro no Free Aim do `Additions` (`ClientFreeAimSyncMixin`):** Projetados `(yawOffset, pitchOffset)` usando o mesmo `ItemFovScale.forAiming(aimingProgress)` aplicado visualmente pelo `GunMovementMixin.applyFreeAim()`, alinhando o disparo exatamente ao cano/alça de mira em qualquer FOV ou zoom.
- **Interface Completa do `TaCZ Additions` no `F8` com Sliders (`TweaksConfigScreen`):** Aba **`TaCZ Additions`** reorganizada em **5 sub-abas** (`Free Aim`, `Kick/Física`, `Hip/ADS`, `Strafe/Recuo`, `Inércia/Zoom`) com barras deslizantes e botões em tempo real para **todas** as opções do `taczadditions-client.toml` (incluindo **`Limite Horiz.` / `Limite Vert.`** `0°–60°`). Removido o seletor obsoleto `Weapon Immersion System` da aba `Geral / HUD`.

---

## `[v0.29-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Runtime Default Gun Deduplication Patch (`GunDebloatManager` + `CommonDataManagerMixin` + `ClientIndexManagerMixin`):** Hidden 29 exact duplicates reintroduced by `tacz_default_gun` 1.2.0 (`aa12`, `ai_awp`, `ak47`, `ak74m`, `cz75`, `db_long`, `db_short`, `fn_fal`, `g36k`, `glock_17`, `hk_mk23`, `hk_mp5a5`, `hk_mp7a1`, `kar98`, `m16a1`, `m1897`, `m249`, `m4a1`, `minigun`, `mk18`, `p90`, `qbz_191`, `qbz_95`, `spas_12`, `svd`, `tec_9`, `ump45`, `uzi`, `vector45`) alongside the 6 previously removed IDs (`tacz:rpg7`, `tacz:ak12`, `rainforest:at4`, `daffas_arsenal:m79sohrt`, `cib:nova`, `newpack:m1903` — **35** total). Works entirely in code before `CommonDataManager` populates `dataMap`/`networkCache` and on every client reload (`ClientIndexManager.loadGunIndex`), without modifying any player's `tacz/tacz_default_gun` folder.
- **Fixed `CommonAssetsManager.gunIndex` Purge Bug:** Previously `GunDebloatManager` attempted to cast `CommonAssetsManager.gunIndex` (`CommonDataManager`) directly to `Map`, leaving removed guns present in `TimelessAPI.getAllCommonGunIndex()` and Gun Smith Table results. Filtering now happens directly in `CommonDataManagerMixin` and via `CommonAssetsManager.get().getAllGuns()`.
- **Creative Tab & Gun Smith Table Icons Updated (`ModCreativeTabsMixin` + `BLOCK_DATA` rewrite):** Replaced removed default gun icons across both TaCZ Creative Tabs and `gun_smith_table.json` (`GUN_MG_TAB`: `rfp:m249_t`, `GUN_RPG_TAB`: `murasamet:rpg7_pg7heat`, `GUN_SMG_TAB`: `eft:mp5`, `GUN_SHOTGUN_TAB`: `suffuse:spas12`, `GUN_RIFLE_TAB`: `daffas_arsenal:ak47`, `GUN_DMR_TAB`: `tacz:mk14`, `GUN_SNIPER_TAB`: `maxstuff:ai_awp`, `GUN_PISTOL_TAB`: `eft:mp443`), and removed the global `GunItemBuilderMixin` ID hijack.
- **Unique TaCZ 1.2.0 Weapons & Variants Preserved:** Kept `tacz:aug`, `tacz:hcar`, `tacz:hm50b`, `tacz:lonetrail`, `tacz:m1866`, `tacz:p320`, `tacz:pkm`, `tacz:qr_24`, `tacz:scar_mk20`, `tacz:urgi`, `tacz:m16a4` (`newpack:m16a4` lacks `_data.json`), `tacz:m870`, `tacz:m320`, `tacz:mrad` (`.338` vs `.416`), `tacz:deagle`, `tacz:hk416d` (`HK-416A5`), `tacz:m1911`, `tacz:mcx_spear_lt`, `tacz:scar_h`, `tacz:scar_l`, and `tacz:taurus500`.

### 🇧🇷 Português (BR)
- **Remoção de Duplicatas do Default via Patch em Código (`GunDebloatManager` + `CommonDataManagerMixin` + `ClientIndexManagerMixin`):** Ocultadas 29 duplicatas exatas trazidas pelo `tacz_default_gun` 1.2.0 (`aa12`, `ai_awp`, `ak47`, `ak74m`, `cz75`, `db_long`, `db_short`, `fn_fal`, `g36k`, `glock_17`, `hk_mk23`, `hk_mp5a5`, `hk_mp7a1`, `kar98`, `m16a1`, `m1897`, `m249`, `m4a1`, `minigun`, `mk18`, `p90`, `qbz_191`, `qbz_95`, `spas_12`, `svd`, `tec_9`, `ump45`, `uzi`, `vector45`) junto dos 6 IDs já removidos (`tacz:rpg7`, `tacz:ak12`, `rainforest:at4`, `daffas_arsenal:m79sohrt`, `cib:nova`, `newpack:m1903` — **35** no total). Funciona 100% via código antes de o `CommonDataManager` popular o `dataMap`/`networkCache` e a cada reload do cliente (`ClientIndexManager.loadGunIndex`), sem depender de editar a pasta `tacz/tacz_default_gun`.
- **Bug de Limpeza no `CommonAssetsManager.gunIndex` Corrigido:** Antes o `GunDebloatManager` tentava converter `CommonAssetsManager.gunIndex` (`CommonDataManager`) direto para `Map`, deixando armas removidas vivas em `TimelessAPI.getAllCommonGunIndex()` e na Gun Smith Table. Agora a filtragem ocorre direto no `CommonDataManagerMixin` e via `CommonAssetsManager.get().getAllGuns()`.
- **Ícones das Abas Criativas e da Gun Smith Table Atualizados (`ModCreativeTabsMixin` + rewrite de `BLOCK_DATA`):** Trocados os ícones das abas que apontavam para armas default removidas tanto no Criativo quanto no `gun_smith_table.json` (`MG`: `rfp:m249_t`, `RPG`: `murasamet:rpg7_pg7heat`, `SMG`: `eft:mp5`, `Shotgun`: `suffuse:spas12`, `Rifle`: `daffas_arsenal:ak47`, `DMR`: `tacz:mk14`, `Sniper`: `maxstuff:ai_awp`, `Pistol`: `eft:mp443`), removendo o antigo `GunItemBuilderMixin` global.
- **Armas Únicas do TaCZ 1.2.0 e Variantes Preservadas:** Mantidas `tacz:aug`, `tacz:hcar`, `tacz:hm50b`, `tacz:lonetrail`, `tacz:m1866`, `tacz:p320`, `tacz:pkm`, `tacz:qr_24`, `tacz:scar_mk20`, `tacz:urgi`, `tacz:m16a4` (`newpack:m16a4` está sem `_data.json`), `tacz:m870`, `tacz:m320`, `tacz:mrad` (`.338` vs `.416`), `tacz:deagle`, `tacz:hk416d` (`HK-416A5`), `tacz:m1911`, `tacz:mcx_spear_lt`, `tacz:scar_h`, `tacz:scar_l` e `tacz:taurus500`.

---

## `[v0.28-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-20

### 🇺🇸 English
- **Blockbench Template Texture Cleanup (65+ `maxstuff`/`arpi` PNGs):** Removed unpainted Blockbench UV template colors (`#43E88D`, `#5BBCF4`, `#F48686`, `#F8DD72`, `#3DFF99`, `#3CFFA1`, `#5CD4FF`, `#5DE0FF`, `#CAF1FF`, `#FF9191`, `#FFFD77`, etc.) across `RPK-16`, `RPK-74M` (dovetail rail), `SAR-21`, `NGSAR-21`, `G11`, `SR-25` (`ar10`/`ar10b`), `AK-12`, `AK-15`, `AK-74M`, `AK-Alpha`, and other affected weapons, replacing them with nearby neutral gunmetal tones while sparing wood, brass, and camo.
- **`G11` & `SR-25` (`ar10`/`ar10b`) `poly_mesh` Restored:** Rebuilt from original geometry using the exact `v0.16` `poly_mesh` winding and Bedrock rotation signs (`-rx, -ry, +rz`) with placeholder bones stripped.
- **Immersion System Live Sync & Hipfire Recoil Fix:** Changing `Weapon Immersion System` in `TweaksConfigScreen` now immediately updates `serverWeaponImmersionOverride`, broadcasts to clients (singleplayer/OP), and resets `AimRecoilRev13`/`FreeAimHandler` state. Prevented `AimRecoilRev13.rotate()` from pulling the camera during hipfire so only the weapon climbs outside ADS, and gated `begin`/`advance`/`capture`/`step` properly.
- **LMG Standing Recoil (`TarkovRecoilStandardizer`):** Assigned `"mg"` weapons (`RPK-16`, `RPK-74`, `M249`, `PKM`, etc.) a `1.55×` standing recoil scale relative to `ak74m`, while prone/crouch/cover reductions remain intact.
- **Flamethrower & 12ga Shell Ejection Fixes:** Removed `"shell"` ejection from `rcp:t74_display.json` (no more ejecting gas backpacks) and added `tacz:shell/12g_shell` to `maxstuff:12g_db_display.json` and `maxstuff:12g_fl_display.json` (no more ejecting buckshot boxes).
- **FPP Uniform Sleeves & Body View (`SteelPact Uniforms v1.0.5-steelpact`):** Disabled `ENABLE_FIRST_PERSON_BODY` by default to eliminate clipping/oversize body issues in FPP, and added `TaczFirstPersonArmSleeveMixin` + `TapFirstPersonArmRenderer.renderSleeveForArm` so equipped uniform sleeves render directly on TaCZ viewmodel arms (and vanilla/SBW arms).
- **Caliber-Only Damage + Tooltips & `tacz:ak12` Removal:** Removed the `"sniper"` damage bump on shared rifle calibers in `BallisticsStandardizer`, added `GunCaliberTooltipHandler` to display standardized caliber damage/penetration/velocity on TaCZ guns, and purged default `tacz:ak12` via `GunDebloatManager`.
- **Clean Java 17 ZIP Repack:** Repacked `SteelPact-GunsPack-0.8-Alpha.zip` using Java 17 `ZipOutputStream` (zero EXT descriptors) and verified with `JarInputStream`.

### 🇧🇷 Português (BR)
- **Limpeza de Texturas de Template Blockbench (65+ PNGs `maxstuff`/`arpi`):** Removidos os pixels não pintados da paleta de template do Blockbench (`#43E88D`, `#5BBCF4`, `#F48686`, `#F8DD72`, `#3DFF99`, `#3CFFA1`, `#5CD4FF`, `#5DE0FF`, `#CAF1FF`, `#FF9191`, `#FFFD77`, etc.) em `RPK-16`, `RPK-74M` (trilho dovetail), `SAR-21`, `NGSAR-21`, `G11`, `SR-25` (`ar10`/`ar10b`), `AK-12`, `AK-15`, `AK-74M`, `AK-Alpha` e demais armas afetadas, substituindo-os pelos tons neutros vizinhos de metal/polímero sem afetar madeira, latão ou camuflagem.
- **`poly_mesh` da `G11` e `SR-25` (`ar10`/`ar10b`) Restaurado:** Reconstruídos com o winding e sinais de rotação exatos do `v0.16` (`-rx, -ry, +rz`), mantendo ossos placeholder removidos.
- **Sync Imediato do `Weapon Immersion System` e Recuo em Hipfire:** Trocar entre Overhaul e Additions na `TweaksConfigScreen` agora aplica e sincroniza na hora (singleplayer/OP) e reseta o estado de `AimRecoilRev13`/`FreeAimHandler`. O `AimRecoilRev13.rotate()` não move mais a câmera fora do ADS (apenas a arma sobe no hipfire), e todos os pontos de entrada (`begin`/`advance`/`capture`/`step`) respeitam o modo ativo.
- **Recuo de LMGs em Pé:** Atribuído multiplicador `1.55×` para armas `"mg"` (`RPK-16`, `RPK-74`, `M249`, `PKM`, etc.) em relação à `ak74m`, mantendo as reduções ao agachar/deitar/apoiar.
- **Correção de Cápsulas (Lança-Chamas e 12ga):** Removida a ejeção de `"shell"` em `rcp:t74_display.json` (fim das mochilas de gás voando) e adicionada cápsula `tacz:shell/12g_shell` em `maxstuff:12g_db` e `maxstuff:12g_fl` (fim das latas de buckshot voando).
- **Mangas no Viewmodel TaCZ e Corpo FPP Desativado (`SteelPact Uniforms v1.0.5-steelpact`):** `ENABLE_FIRST_PERSON_BODY` agora vem `false` por padrão (eliminando clipping ao olhar para baixo) e `TaczFirstPersonArmSleeveMixin` renderiza as mangas diretamente nos braços do viewmodel das armas TaCZ (e mãos/SBW).
- **Dano Puro por Calibre + Tooltips e Remoção da `tacz:ak12`:** Removido o bônus arbitrário de `"sniper"` no mesmo calibre em `BallisticsStandardizer`, adicionado `GunCaliberTooltipHandler` mostrando dano/penetração/velocidade padronizados reais nos tooltips e removida a `tacz:ak12` padrão via `GunDebloatManager`.
- **Reempacotamento Limpo em Java 17:** `SteelPact-GunsPack-0.8-Alpha.zip` reempacotado com `ZipOutputStream` (sem descritores `EXT`) e verificado com `JarInputStream`.

---

## `[v0.24-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-17

### 🇺🇸 English
- **Damage, `armorIgnore`, Buckshot & Prone Standardization (`BallisticsStandardizer`):** Normalized TaCZ bullet `damageAmount` and `armorIgnore` (`<= 0.95`) by real-world caliber and weapon class across all packs (fixing extreme outliers), set `armorIgnore = 0.0` on all buckshot (`bulletAmount > 1`), populated all `InaccuracyType` keys, and applied `0.45×` prone inaccuracy on `mg`, `rifle`, and `sniper`.
- **Double-Hurt & ADS Stray-Bullet Fixes:** Added `EntityKineticBulletDoubleHurtMixin` to prevent a single bullet from hurting the same entity twice, and `FreeAimShotRev18Mixin` to zero `FreeAimShotRev18` ballistic deviation while aiming down sights (ADS).
- **Extended Vehicle Penetration Bridge (`BvpTaczCalibersMixin`):** Added RHA penetration mappings for `cib`, `murasamet`, `ts`, `suffuse`, `rfp`, `eft`, `hamster`, `kpp`, and `rcp` calibers plus HEAT AT launchers.
- **Embedded `lrtactical-stims-stuffs` (`steelpact_stims_pack.zip`) & `SuppressionMod` Compat:** Embedded the cleaned stims pack (removed `hopium`, `big_cheese`, `fists`), configured `Cigarettes` (3s suppression immunity), `Stim Shot` (2min slow regen + 2min painkiller + cures active bleeds & grants 1min bleed immunity), `Golden Star Balm` (10min painkiller), updated tooltips/descriptions, and integrated `suppressionmod-1.1.1.jar` with painkillers and vehicle blackout.

### 🇧🇷 Português (BR)
- **Padronização de Dano, `armorIgnore`, Buckshot e Precisão ao Deitar (`BallisticsStandardizer`):** Normalizados `damageAmount` e `armorIgnore` (`<= 0.95`) por calibre real e classe em todo o GunPack (corrigindo outliers), zerado `armorIgnore` (`0.0`) em munições *buckshot*, preenchidas todas as chaves de `InaccuracyType` e aplicada redução `0.45×` de dispersão ao deitar em `mg`, `rifle` e `sniper`.
- **Correção de *Double-Hurt* e Tiros Perdidos em ADS:** Adicionados `EntityKineticBulletDoubleHurtMixin` (impede dano duplo do mesmo projétil) e `FreeAimShotRev18Mixin` (zera desvio balístico do *FreeAim* em ADS).
- **Ponte de Penetração em Veículos (`BvpTaczCalibersMixin`):** Cobertura de penetração RHA para calibres de `cib`, `murasamet`, `ts`, `suffuse`, `rfp`, `eft`, `hamster`, `kpp`, `rcp` e lançadores AT HEAT.
- **`lrtactical-stims-stuffs` Embutido + Compatibilidade `SuppressionMod`:** Pack limpo embutido (removidos `hopium`, `big_cheese` e `fists`), `Cigarettes` com 3s de imunidade à supressão, `Stim Shot` com regeneração lenta (2min) + painkiller (2min) + cura de sangramentos ativos e imunidade a sangramento (1min), `Golden Star Balm` com 10min de painkiller, descrições atualizadas e integração com `suppressionmod-1.1.1.jar`.

---

## `[v0.23-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-16

### 🇺🇸 English
- **Stinger (`ts:fim92`) 2000m Range:** Increased `ts:fim92` maximum lock-on range to `2000` blocks (`2 km`), `maxSpeed` to `4.5`, and `fuelTicks` to `550` ticks so missiles can engage and intercept distant LOD aircraft up to `2000m`.

### 🇧🇷 Português (BR)
- **Alcance de 2000m no Stinger (`ts:fim92`):** Aumentado o alcance máximo de travamento do `ts:fim92` para `2000` blocos (`2 km`), `maxSpeed` para `4.5` e `fuelTicks` para `550` ticks para interceptar aeronaves no LOD a até `2000m`.

---

## `[v0.22-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-16

### 🇺🇸 English
- **TaCZ MANPADS & ATGM Guidance (`ts:fim92` Stinger & `ts:fgm172` FGM-172):** Implemented lock-on targeting (supporting both loaded entities and SBW `FarVehicleClient` LOD vehicles up to `1280` blocks), HUD lock-on reticle/progress indicator, server-side proportional navigation (`ts:fim92`, `4.0`m proximity fuze) and top-attack (`ts:fgm172`) missile steering.
- **3D Positional MANPADS Audio:** Added mono 44.1kHz Vorbis `.ogg` sounds (`manpads_active`, `manpads_locking_in`, `manpads_ready_to_fire`) broadcast via server 3D positional audio so nearby players hear the Stinger power-on hum loop while held, lock acquisition tone, and locked-on ready tone.

### 🇧🇷 Português (BR)
- **Sistema de Travamento e Guiagem MANPADS/ATGM (`ts:fim92` Stinger e `ts:fgm172` FGM-172):** Implementado sistema de lock-on compatível tanto com alvos carregados quanto com veículos em LOD (`FarVehicleClient` do SBW até `1280` blocos), indicador HUD de travamento/distância e guiagem de mísseis no servidor (navegação proporcional + espoleta de proximidade `4.0m` no Stinger e perfil `top_attack` no FGM-172).
- **Áudio 3D Posicional para MANPADS:** Adicionados sons mono 44.1kHz Vorbis `.ogg` (`manpads_active`, `manpads_locking_in`, `manpads_ready_to_fire`) emitidos em 3D pelo servidor para que jogadores próximos ouçam o zumbido contínuo do Stinger ligado na mão, o som de travamento e o som de alvo travado pronto para disparo.

---

## `[v0.21-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-15

### 🇺🇸 English
- **AI-2 (`lrtactical:ai2`) 200-Point Durability Pool:** Configured `lrtactical:ai2` to have `200` max durability (mirroring `CAR`'s `2000` pool), always displaying its durability bar and numeric counter while deducting `1` durability per `1 HP` healed (up to `60 HP` per use).

### 🇧🇷 Português (BR)
- **AI-2 (`lrtactical:ai2`) com 200 de Durabilidade:** Configurado `lrtactical:ai2` com `200` de durabilidade máxima (no mesmo padrão do `CAR` com `2000`), exibindo barra de durabilidade + contador numérico e consumindo `1` ponto de durabilidade por `1 HP` curado (até `60 HP` por uso).

---

## `[v0.20-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-15

### 🇺🇸 English
- **FPP Uniform Sleeves Fixed (`SteelPact Uniforms` v1.0.3-steelpact):** Updated the embedded `tap-ganesha-armors-1.0.0.jar` so `TapArmorModel.renderPart` honors `part.visible` (allowing `HumanoidArmorLayerMixin` to hide sleeves cleanly during `TaCZ Overhaul` first-person body rendering) and `TapFirstPersonArmRenderer` skips drawing uniform sleeves on `RenderArmEvent` whenever a TaCZ or SuperbWarfare firearm is held.

### 🇧🇷 Português (BR)
- **Mangas dos Uniformes em 1ª Pessoa Corrigidas (`SteelPact Uniforms` v1.0.3-steelpact):** Atualizado o `tap-ganesha-armors-1.0.0.jar` embutido para que `TapArmorModel.renderPart` respeite `part.visible` (permitindo que o `HumanoidArmorLayerMixin` oculte apenas as mangas durante a renderização de corpo em 1ª pessoa do `TaCZ Overhaul`) e para que `TapFirstPersonArmRenderer` não desenhe mangas no `RenderArmEvent` quando uma arma TaCZ ou SuperbWarfare estiver empunhada.

---

## `[v0.19-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-15

### 🇺🇸 English
- **Viewmodel Arm Texture Fix (`poly_mesh`):** Stripped `poly_mesh` geometry from TaCZ functional placeholder bones (`lefthand_pos`, `righthand_pos`, `muzzle_flash`) across **780** gun models (`1,560` bones cleaned) in `SteelPact-GunsPack-0.8-Alpha.zip`, preventing `tacz-mesh-loader` from rendering gun-textured placeholder cubes over first-person player arms while preserving `poly_mesh` VBO acceleration on all firearm geometry.

### 🇧🇷 Português (BR)
- **Correção de Textura dos Braços em 1ª Pessoa (`poly_mesh`):** Removida a geometria `poly_mesh` dos ossos placeholder funcionais do TaCZ (`lefthand_pos`, `righthand_pos`, `muzzle_flash`) em **780** modelos de armas (`1.560` ossos limpos) no `SteelPact-GunsPack-0.8-Alpha.zip`, evitando que o `tacz-mesh-loader` renderize cubos com textura da arma por cima do braço do jogador e mantendo toda a aceleração `poly_mesh` nas peças das armas.

---

## `[v0.18-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-15

### 🇺🇸 English
- **Co-Bundled `sbwmeshloader-0.1.1.jar` & `sbw-optimized-1.0.0.jar` (Jar-in-Jar):** `BVP-CORE` targets internal mixins/signatures specific to `com.example.sbwmeshloader.core.*`, while `SBW Optimized` (`com.velleagle.sbwoptimized.*`) optimizes SuperbWarfare's cube/mesh vehicle rendering. Both `sbwmeshloader-0.1.1.jar` and `sbw-optimized-1.0.0.jar` are now bundled side-by-side via Jar-in-Jar inside `steelpact-tacz-sbw-tweaks-1.2.0.jar`, removing the temporary `SbwMeshLoaderCompatShim` and leaving `BVP-CORE` untouched.

### 🇧🇷 Português (BR)
- **`sbwmeshloader-0.1.1.jar` + `sbw-optimized-1.0.0.jar` Embutidos Lado a Lado (Jar-in-Jar):** Como o `BVP-CORE` aplica mixins específicos em `com.example.sbwmeshloader.core.*` e o `SBW Optimized` (`com.velleagle.sbwoptimized.*`) otimiza a renderização VBO do SuperbWarfare sem conflitar em pacote, modId ou mixins, ambos passaram a vir embutidos juntos via Jar-in-Jar no `steelpact-tacz-sbw-tweaks-1.2.0.jar`, removendo o `SbwMeshLoaderCompatShim` temporário.

---

## `[v0.17-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-15

### 🇺🇸 English
- **`sbwmeshloader` Compat Alias for `BVP-CORE`:** Added `SbwMeshLoaderCompatShim` (`@Mod("sbwmeshloader")`, version `1.0.0`) inside `steelpact-tacz-sbw-tweaks-1.2.0.jar` so `BVP-CORE`'s `sbwmeshloader >= 0.1.1` dependency is satisfied automatically when using the bundled `SBW Optimized` (`sbwoptimized` `1.0.0`).

### 🇧🇷 Português (BR)
- **Alias de Compatibilidade `sbwmeshloader` para o `BVP-CORE`:** Adicionado `SbwMeshLoaderCompatShim` (`@Mod("sbwmeshloader")`, versão `1.0.0`) no `steelpact-tacz-sbw-tweaks-1.2.0.jar` para satisfazer automaticamente a dependência `sbwmeshloader >= 0.1.1` do `BVP-CORE` ao usar o `SBW Optimized` (`sbwoptimized` `1.0.0`) embutido.

---

## `[v0.16-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-15

### 🇺🇸 English
- **Decrypted Tarkov (`eft`) Integration:** Integrated the author-authorized decrypted `eft` pack (`491` animations, `geo_models`, `scripts`, and `textures`) directly into `SteelPact-GunsPack-0.8-Alpha.zip` and removed the encrypted `recursion/taczpack.dat` archive (eliminating the hard dependency on `TacZ: Arcana`), while preserving all curated `data/eft/` ammo/gun edits.
- **Mass `poly_mesh` Weapon Conversion:** Converted **801** Bedrock weapon `geo_models/gun/*.json` models across all packs into VBO-accelerated `poly_mesh` geometry (with exact cube rotation, `inflate`, `mirror`, box UV, and per-face UV preservation) alongside the `12` existing `poly_mesh` weapons (`813` total `poly_mesh` gun models).

### 🇧🇷 Português (BR)
- **Integração do Tarkov (`eft`) Descriptografado:** Integrados os assets descriptografados do pack `eft` (autorizados pelo autor: `491` arquivos entre `animations`, `geo_models`, `scripts` e `textures`) diretamente no `SteelPact-GunsPack-0.8-Alpha.zip`, removendo o arquivo criptografado `recursion/taczpack.dat` (eliminando a dependência obrigatória do `TacZ: Arcana`) e preservando toda a curadoria de `data/eft/`.
- **Conversão em Massa para `poly_mesh`:** Convertidos **801** modelos de armas (`geo_models/gun/*.json`) de todos os packs para geometria `poly_mesh` acelerada por VBO (preservando rotações de cubos, `inflate`, `mirror`, Box UV e Per-Face UV), somando-se aos `12` modelos já existentes (`813` modelos de armas em `poly_mesh`).

---

## `[v0.15-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-14

### 🇺🇸 English
- **Bundled `SBW Optimized` (`1.0.0`, Jar-in-Jar):** Replaced legacy standalone `sbwmeshloader-0.1.1` with VellEagle's `sbw-optimized-1.0.0.jar` (`sbwoptimized`) embedded via Forge Jar-in-Jar inside `steelpact-tacz-sbw-tweaks-1.2.0.jar` (VBO cube/mesh vehicle rendering optimization + `poly_mesh` loader).

### 🇧🇷 Português (BR)
- **`SBW Optimized` (`1.0.0`) Embutido via Jar-in-Jar:** Substituído o antigo `sbwmeshloader-0.1.1` avulso pelo `sbw-optimized-1.0.0.jar` (`sbwoptimized`, do VellEagle) embutido via Jar-in-Jar no `steelpact-tacz-sbw-tweaks-1.2.0.jar` (otimização VBO de veículos e loader `poly_mesh`).

---

## `[v0.14-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-13

### 🇺🇸 English
- **`hamster:sks` Magazine Exception:** Disabled TaCZ Overhaul magazines specifically for `hamster:sks` (internal box / loose ammo), keeping all other SKS models on magazines.
- **`hamster` Real Caliber Remap:** Remapped 40 `hamster` guns from generic `compact_ammo` / `medium_ammo` / `long_ammo` to real calibers (`tacz:762x39`, `tacz:762x54`, `tacz:792x57`, `tacz:30_06`, `ww:303`, `tacz:9mm`, `wyyc1991:9x18`, `tacz:45acp`, `tacz:357mag`, `tacz:762x25`) in both the content pack and `AmmoDebloatManager`, purging the generic ammo IDs.
- **Buckshot Spread Fix:** Enforced minimum pellet dispersion (`AIM >= 1.85`, `STAND >= 2.60`) in `BallisticsStandardizer` for multi-pellet buckshot shotguns while keeping slug shotguns accurate.
- **FPP Uniform Sleeves & `SteelPact Uniforms` Jar-in-Jar:** Fixed `TapArmorClientHelper` resetting arm visibility after `setPartVisibility` and expanded `HumanoidArmorLayerMixin` (`CHEST` + `LEGS`) so uniform sleeves stay invisible in first-person when holding TaCZ/SBW firearms; renamed Ganesha Uniforms to **SteelPact Uniforms** and embedded `tap-ganesha-armors-1.0.0.jar` Jar-in-Jar inside `steelpact-tacz-sbw-tweaks-1.2.0.jar`.

### 🇧🇷 Português (BR)
- **Exceção de Magazine na `hamster:sks`:** Desativado o uso de magazines do TaCZ Overhaul apenas para a `hamster:sks` (alimentação direta por munição), mantendo as demais SKS com carregador.
- **Remapeamento Real do Pack `hamster`:** Remapeadas 40 armas do pack `hamster` de `compact_ammo` / `medium_ammo` / `long_ammo` para calibres reais (`tacz:762x39`, `tacz:762x54`, `tacz:792x57`, `tacz:30_06`, `ww:303`, `tacz:9mm`, `wyyc1991:9x18`, `tacz:45acp`, `tacz:357mag`, `tacz:762x25`) no ZIP e no `AmmoDebloatManager`, removendo as munições genéricas.
- **Dispersão de Buckshot nas Shotguns:** Garantida dispersão mínima (`AIM >= 1.85`, `STAND >= 2.60`) no `BallisticsStandardizer` para shotguns de múltiplos projéteis (*buckshot*), preservando precisão em *slugs*.
- **Mangas FPP Invisíveis & `SteelPact Uniforms` Embutido:** Corrigido `TapArmorClientHelper` (que reativava os braços após `setPartVisibility`) e expandido `HumanoidArmorLayerMixin` (`CHEST` + `LEGS`) para ocultar as mangas dos uniformes em 1ª pessoa ao segurar armas TaCZ/SBW; renomeado para **SteelPact Uniforms** e embutido via Jar-in-Jar dentro do `steelpact-tacz-sbw-tweaks-1.2.0.jar`.

---

## `[v0.13-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-13

### 🇺🇸 English
- **Startup Crash Fix:** Replaced `OverhaulExtraOptionsMixin` with safe reflection sync (`syncExtraOptionsOnce`) so `vn.taczdof.extras.ExtraOptions` no longer triggers `MixinTargetAlreadyLoadedException`.
- **TaCZ Overhaul Scope & Magazine System:**
  - Disabled scope DOF blur (`OverhaulDofSettingsMixin`).
  - Unified TaCZ Overhaul magazines by shared real-world platform (`MagazineFamilyRegistry`, `OverhaulMagazinesMixin`, `OverhaulMagDataMixin`): `STANAG 5.56x45mm`, `AK-74 5.45x39mm`, `AKM 7.62x39mm`, `SVD 7.62x54mmR`, `SR-25 / AR-10`, `FN FAL`, `HK G3`, `Glock 9x19mm`, `HK MP5`, `AS VAL / VSS`, `P90`, and `MP7`.
- **Weapon Deduplication & Ballistic Combat:**
  - Removed 5 exact duplicate guns (`tacz:rpg7`, `rainforest:at4`, `daffas_arsenal:m79sohrt`, `cib:nova`, `newpack:m1903`) and renamed `daffas_arsenal:nova` to **`BENELLI N4 NOVA`**.
  - Implemented `BallisticArmorHandler` (Curios thorax-only plates, exposed arms/legs, helmet ricochet `55%/45%/35%`, Altyn absorption `3` pistol / `1` rifle), `BallisticsStandardizer` (real muzzle velocities + `gravity=0.0245`, excluding `rpg`), `HeavyWeaponAndPoseHandler` (Rabasya HMGs/Mk19/M2/DShK slowness, crouch/prone gate, 1-block low-wall rest, prone AR/LMG/Sniper/DMR recoil bonus), `OverpressureHandler` + `VehicleBlackoutClient` (HE/AP vehicle overpressure & blackout), `FppArmHider`, and `RealDeathHandler`.

### 🇧🇷 Português (BR)
- **Correção de Crash na Inicialização:** Substituído `OverhaulExtraOptionsMixin` por sincronização direta via reflexão (`syncExtraOptionsOnce`), eliminando `MixinTargetAlreadyLoadedException` em `ExtraOptions`.
- **Scopes & Magazines (`TaCZ Overhaul`):**
  - Removido o blur de scopes (`OverhaulDofSettingsMixin`).
  - Unificação/deduplicação de magazines por família real (`MagazineFamilyRegistry`, `OverhaulMagazinesMixin`, `OverhaulMagDataMixin`), permitindo compartilhamento entre modelos de SVD, STANAG 5,56 (`M4A1`/`HK416`/`SCAR-L`/`M16`), AK-74, AKM, Glock, MP5, etc.
- **Deduplicação de Armas & Combate Balístico:**
  - Removidas 5 duplicatas exatas (`tacz:rpg7`, `rainforest:at4`, `daffas_arsenal:m79sohrt`, `cib:nova`, `newpack:m1903`) e renomeada `daffas_arsenal:nova` para **`BENELLI N4 NOVA`**.
  - Implementados `BallisticArmorHandler` (placas Curios só no tórax, membros expostos, ricochete de capacetes e Altyn), `BallisticsStandardizer` (velocidade real + `gravity=0.0245`, sem mexer em RPGs), `HeavyWeaponAndPoseHandler` (armas pesadas Rabasya, apoio em mureta, bônus deitado), `OverpressureHandler` + `VehicleBlackoutClient` (overpressure + desmaio em veículos), `FppArmHider` e `RealDeathHandler`.

---

## `[v0.8-alpha]` & `SteelPact-SuperbWarfare` Gun Rule — 2026-12-12

### 🇺🇸 English
- **Global Ammo Deduplication & EFT Debloat (`SteelPact-GunsPack-0.8-Alpha.zip`):**
  - Applied the dedicated **Ammo Priority List**: `suffuse` (1) → `tacz` (2) → `cib` (3) → `arpi` (4) → `daffas_arsenal` (5) → `rfp` (6) → `qkl` (7) → `wyyc1991` (8) → `newpack` (9) → `ww` (10) → `hamster` (11) → `rebel` (12) → `rainforest` (13) → `maxstuff` (14) → `antiques` (15) → `kpp` (16) → `bhp` (17) → `eft` (18 - last).
  - **EFT Ammo Debloat (`119` → `6` ammo IDs, `113` removed):** Removed 109 EFT ammo IDs covered by higher-priority packs (including `eft:127x54_sts130*` unified into `suffuse:12.7x55`) and 4 extra `9x21` variants; kept **`eft:9x21_sp10`** (`9x21mm Gyurza SP-10 (AP)`), **`eft:9x21_sp11`** (`9x21mm Gyurza SP-11 (FMJ)`), and all 4 **`.366 TKM`** rounds (`eft:366_ap` → `.366 TKM AP-M (AP)`, `eft:366_tkm_fmj` → `.366 TKM (FMJ)`, `eft:366_tkm_eko`, `eft:366_tkm_shotshell`).
  - **Cross-Pack Deduplication:** Removed 24 duplicate ammo IDs from `newpack`, `tacz`, `arpi`, `cib`, `rfp`, `wyyc1991`, `daffas_arsenal`, `ww`, and `hamster`, plus unused `daffas_arsenal:water`, while preserving all other `0`-gun reserved IDs and all launcher/AT ammo (`rcp:at4msl`, `rcp:rpg26msl`, etc.).
  - **106 Weapons Remapped:** Rebound 49 `eft`, 17 `newpack`, 7 `maxstuff`, 6 `cib`, 6 `hamster`, 6 `wyyc1991`, 5 `ww` (including `t100`/`t100l`/`t14` → `cib:8x22` 8x22mm Nambu), 4 `daffas_arsenal`, 4 `rfp`, 1 `arpi`, and 1 `tacz` (`taurus943` → `suffuse:.22wmr`) weapons (`375` redundant ammo index/data/recipe files removed).
- **TaCZ `1.2.0` `ak12` & Launcher Priority:**
  - Kept `tacz:ak12` alongside `maxstuff:ak12` and renamed `tacz:ak12` to **`AK-12 (MOD. 2012)`**.
  - Formalized absolute top priority for `ts` (Vanguard), `murasamet` (KhanPowder), `rcp`, and `warsaw` on AT/RPG launchers.
- **Superb Warfare (`SteelPact-SuperbWarfare`) Gun & Recipe Rule:**
  - Hid 39 SBW guns from creative tabs/REI (keeping only `igla_9k38` and `javelin` visible) and removed all 41 SBW gun smithing & blueprint crafting recipes (`123` recipe files removed) ahead of future HBM Assembly Machine integration.

### 🇧🇷 Português (BR)
- **Deduplicação Global de Munições & Debloat do EFT (`SteelPact-GunsPack-0.8-Alpha.zip`):**
  - Aplicada a **Lista de Prioridade de Munições**: `suffuse` (1) → `tacz` (2) → `cib` (3) → `arpi` (4) → `daffas_arsenal` (5) → `rfp` (6) → `qkl` (7) → `wyyc1991` (8) → `newpack` (9) → `ww` (10) → `hamster` (11) → `rebel` (12) → `rainforest` (13) → `maxstuff` (14) → `antiques` (15) → `kpp` (16) → `bhp` (17) → `eft` (18 - último).
  - **Debloat do EFT (`119` → `6` munições, `113` removidas):** Removidas 109 munições cobertas por packs acima na prioridade (incluindo `eft:127x54_sts130*` unificada em `suffuse:12.7x55`) e 4 variantes extras de `9x21`; mantidas **`eft:9x21_sp10`** (`9x21mm Gyurza SP-10 (AP)`), **`eft:9x21_sp11`** (`9x21mm Gyurza SP-11 (FMJ)`) e todas as 4 de **`.366 TKM`** (`eft:366_ap` → `.366 TKM AP-M (AP)`, `eft:366_tkm_fmj` → `.366 TKM (FMJ)`, `eft:366_tkm_eko`, `eft:366_tkm_shotshell`).
  - **Deduplicação entre todos os packs:** Removidos 24 IDs duplicados (`newpack`, `tacz`, `arpi`, `cib`, `rfp`, `wyyc1991`, `daffas_arsenal`, `ww`, `hamster`) e `daffas_arsenal:water`, preservando todas as demais munições mortas (`0 guns`) e todas as munições de launchers/ATs (`rcp:at4msl`, `rcp:rpg26msl`, etc.).
  - **106 armas remapeadas:** `eft` (49), `newpack` (17), `maxstuff` (7), `cib` (6), `hamster` (6), `wyyc1991` (6), `ww` (5 — incluindo `t100`/`t100l`/`t14` → `cib:8x22`), `daffas_arsenal` (4), `rfp` (4), `arpi` (1) e `tacz` (1 — `taurus943` → `suffuse:.22wmr`), removendo `375` arquivos redundantes de index/data/recipe de munição.
- **`tacz:ak12` (TaCZ 1.2.0) & Prioridade de Launchers:**
  - Mantida `tacz:ak12` ao lado de `maxstuff:ak12`, renomeada para **`AK-12 (MOD. 2012)`**.
  - Formalizada prioridade absoluta de `ts` (Vanguard), `murasamet` (KhanPowder), `rcp` e `warsaw` para lançadores/ATs.
- **Regra do Superb Warfare (`SteelPact-SuperbWarfare`):**
  - Ocultadas 39 armas do SBW das abas criativas/REI (mantendo apenas `igla_9k38` e `javelin` visíveis) e removidas todas as 41 receitas/blueprints de armas do SBW (`123` arquivos de receita removidos) para futura integração na Assembly Machine do HBM.

---

## `[v0.7-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-08

### 🇺🇸 English
- **Ballistics & Bullet Drop Fix:**
  - Disabled `TaCZ Overhaul`'s `GameplayProfileMixin`, `GameSpeedRev7Mixin`, `AbsoluteSpeedStatRev12Mixin`, and `AbsoluteSpeedShotRev12Mixin` in `taczoverhaul.mixins.json` so weapons preserve vanilla TaCZ `1.2.0` + gunpack bullet gravity and velocity (fixing excessive bullet drop).
- **Complete `TaCZ 1.2.0-hotfix2` + `Arcana 1.4.2-loader-hybrid-hotfix` Stack (Summary from v0.6 -> v0.7):**
  - Migrated companion mod & bundled dependencies to `tacz-forge-1.20.1-1.2.0-hotfix2.jar` (which bundles `simplebedrockmodel-2.6.3`), `Arcana-1.4.2-loader-hybrid-hotfix.jar`, and `tacz-mesh-loader-forge-1.20.1-0.3.0.jar`.
  - Bundled `TaCZ_Overhaul_2.1.jar` (Voxel Gore stripped, `InspectRunnerAudio199` & `HeavyBlastRev99Mixin` conflicts resolved, `strongerRecoil` off by default), `lrtactical-forge-1.20.1-0.4.4.jar` (Karambit removed, Flash Shield `-50%` speed), and `taczadditions-forge-1.20.1-1.3.7-hotfix2.jar` via Forge Jar-in-Jar inside `steelpact-tacz-sbw-tweaks-1.2.0.jar`.
  - Added **Weapon Immersion System** selector (`1 = TaCZ Additions`, `2 = TaCZ Overhaul` default), unified 3-tab `F8` configuration (`Geral / HUD`, `TaCZ Overhaul`, `TaCZ Additions`), `HoldToCrawl = false` prone toggle, and `ScopeClientConfig` redirect.

### 🇧🇷 Português (BR)
- **Correção de Balística e Bullet Drop:**
  - Desativados `GameplayProfileMixin`, `GameSpeedRev7Mixin`, `AbsoluteSpeedStatRev12Mixin` e `AbsoluteSpeedShotRev12Mixin` em `taczoverhaul.mixins.json`, restaurando a gravidade e a velocidade originais das armas no TaCZ `1.2.0` + gunpack (eliminando a queda exagerada dos projéteis).
- **Resumo consolidado da stack `TaCZ 1.2.0-hotfix2` + `Arcana 1.4.2-loader-hybrid-hotfix` (v0.6 -> v0.7):**
  - Migração completa para `tacz-forge-1.20.1-1.2.0-hotfix2.jar` (com `simplebedrockmodel-2.6.3` embutido), `Arcana-1.4.2-loader-hybrid-hotfix.jar` e `tacz-mesh-loader-forge-1.20.1-0.3.0.jar`.
  - Embutidos via Forge Jar-in-Jar dentro do `steelpact-tacz-sbw-tweaks-1.2.0.jar`: `TaCZ_Overhaul_2.1.jar` (sem Voxel Gore, sem conflitos em `InspectRunnerAudio199` e `HeavyBlastRev99Mixin` ao disparar RPG, e `strongerRecoil` desligado por padrão), `lrtactical-forge-1.20.1-0.4.4.jar` (sem Karambit + Flash Shield `-50%` velocidade) e `taczadditions-forge-1.20.1-1.3.7-hotfix2.jar`.
  - Adicionado seletor **Weapon Immersion System** (`1 = TaCZ Additions`, `2 = TaCZ Overhaul` padrão), tela `F8` unificada em 3 abas (`Geral / HUD`, `TaCZ Overhaul`, `TaCZ Additions`), `HoldToCrawl = false` (prone sem precisar segurar `C`) e redirecionamento do `ScopeClientConfig` para o `TweaksConfigScreen`.

---

## `[v0.6-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-08

### 🇺🇸 English
- **EFT Recoil Standardization (`TarkovRecoilStandardizer`):**
  - Standardized modern TaCZ weapon recoil curves to the EFT (Tarkov) pattern by category (`rifle`, `mg`, `smg`, `pistol`, `shotgun`, `sniper`, `rpg`), preserving bolt-action rifles and WWII-or-earlier firearms.
- **Launcher & HUD Cleanups:**
  - Disabled sideways sneak/crouch tilt (pointside-aiming) on launcher (`rpg`) weapons.
  - Removed legacy 2D BVP gunner vignette (now handled in 3D inside `SteelPact-SuperbWarfare`).
- **RPG Crash, Prone Toggle, Recoil & Unified `F8` Config (`steelpact-tacz-sbw-tweaks-1.2.0.jar`):**
  - Stripped `HeavyBlastRev99Mixin` from `TaCZ_Overhaul_2.1.jar` to fix the `@Redirect` crash with Arcana's `MixinProjectileExplosion` when firing RPGs.
  - Set `HoldToCrawl = false` in `tacz-client.toml` and added a `TaCZ: Segurar C p/ Deitar` toggle in `F8`.
  - Gated `TaCZ Overhaul` `strongerRecoil` off by default (`enableStrongerRecoil = false`) alongside `health`, `stamina`, `magazine`, `enablePipScopes`, and `enablePhysicalItemDrops` inside `TweaksConfigScreen` (`F8` tabs: `Geral / HUD`, `TaCZ Overhaul`, `TaCZ Additions`), and redirected `ScopeClientConfig` to `TweaksConfigScreen`.
- **Weapon Immersion System Toggle (`F8` & `steelpact_tweaks-common.toml`):**
  - Added **Weapon Immersion System** (`weaponImmersionSystem`, `1 = TaCZ Additions`, `2 = TaCZ Overhaul`, default `2`) so players and servers can choose between `TaCZ Additions 1.3.7-hotfix2` (Free Aim / Recoil Kick / Sway) and `TaCZ Overhaul 2.1` (default).
  - Embedded `taczadditions-forge-1.20.1-1.3.7-hotfix2.jar` via Forge Jar-in-Jar inside `steelpact-tacz-sbw-tweaks-1.2.0.jar` for `TaCZ 1.2.0-hotfix2` with gated `GunMovementMixin` and `FreeAimHandler` hooks.
- **Migrated Companion & Bundled Stack to `TaCZ 1.2.0-hotfix2` + `Arcana 1.4.2-loader-hybrid-hotfix`:**
  - Updated `build.gradle` to compile against `tacz-forge-1.20.1-1.2.0-hotfix2.jar` and paired with official `Arcana-1.4.2-loader-hybrid-hotfix.jar` (TaCZ 1.2.0 already bundles `simplebedrockmodel-2.6.3-forge-mc1.20.1.jar`).
  - Upgraded bundled `tacz-mesh-loader` to `0.3.0` (`tacz-mesh-loader-forge-1.20.1-0.3.0.jar`).
  - `TaCZ Overhaul 2.1` (Voxel Gore stripped, Java 17 bytecode) and `LRTactical 0.4.4` (Karambit removed, Flash Shield `-50%` speed) now run natively on TaCZ 1.2.0 without 1.1.8 compatibility shims.

### 🇧🇷 Português (BR)
- **Padronização de Recoil EFT (`TarkovRecoilStandardizer`):**
  - Curvas de recoil de armas modernas do TaCZ padronizadas no estilo EFT (Tarkov) por categoria (`rifle`, `mg`, `smg`, `pistol`, `shotgun`, `sniper`, `rpg`), preservando rifles de ferrolho e armas da 2ª Guerra Mundial ou anteriores.
- **Ajustes em Launchers e HUD:**
  - Desabilitada a inclinação lateral ao agachar (pointside-aiming) em armas `rpg` / launchers.
  - Removida a vinheta 2D legada de artilheiro do BVP (agora tratada em 3D dentro do `SteelPact-SuperbWarfare`).
- **Correção do RPG, Prone (`C`), Recoil e Config Unificada no `F8` (`steelpact-tacz-sbw-tweaks-1.2.0.jar`):**
  - Removido `HeavyBlastRev99Mixin` do `TaCZ_Overhaul_2.1.jar` para eliminar o conflito de `@Redirect` com `MixinProjectileExplosion` (Arcana) ao disparar RPGs.
  - Alterado `HoldToCrawl = false` em `tacz-client.toml` (para não precisar segurar `C`) e adicionado o botão `TaCZ: Segurar C p/ Deitar` no `F8`.
  - Desligado `strongerRecoil` do `TaCZ Overhaul` por padrão (`enableStrongerRecoil = false`), unificadas as opções do `TaCZ Overhaul` e `TaCZ Additions` em 3 abas no menu `F8` (`Geral / HUD`, `TaCZ Overhaul` e `TaCZ Additions`) e redirecionada a tela de config do `TaCZ Overhaul` (`ScopeClientConfig`) para o `TweaksConfigScreen`.
- **Seletor Weapon Immersion System (`F8` e `steelpact_tweaks-common.toml`):**
  - Adicionada a opção **Weapon Immersion System** (`weaponImmersionSystem`, `1 = TaCZ Additions`, `2 = TaCZ Overhaul`, padrão `2`) para jogadores/servidores escolherem entre o sistema de Free Aim / Recoil Kick / Sway do `TaCZ Additions 1.3.7-hotfix2` ou do `TaCZ Overhaul 2.1` (padrão).
  - Embutido o `taczadditions-forge-1.20.1-1.3.7-hotfix2.jar` via Forge Jar-in-Jar dentro do `steelpact-tacz-sbw-tweaks-1.2.0.jar` para o `TaCZ 1.2.0-hotfix2` com controle via `GunMovementMixin` e `FreeAimHandler`.
- **Migração completa para `TaCZ 1.2.0-hotfix2` + `Arcana 1.4.2-loader-hybrid-hotfix`:**
  - `build.gradle` atualizado para compilar contra `tacz-forge-1.20.1-1.2.0-hotfix2.jar`, em conjunto com o `Arcana-1.4.2-loader-hybrid-hotfix.jar` oficial (o TaCZ 1.2.0 já embute o `simplebedrockmodel-2.6.3-forge-mc1.20.1.jar`).
  - `tacz-mesh-loader` integrado atualizado para a versão `0.3.0` (`tacz-mesh-loader-forge-1.20.1-0.3.0.jar`).
  - `TaCZ Overhaul 2.1` (sem Voxel Gore, bytecode Java 17) e `LRTactical 0.4.4` (sem Karambit, Flash Shield `-50%` velocidade) agora rodam nativamente no TaCZ 1.2.0, sem shims de 1.1.8.

---

## `[v0.5-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.2.0` — 2026-12-07

### 🇺🇸 English
- **Integrated `TaCZ Overhaul 2.1` inside `steelpact-tacz-sbw-tweaks-1.2.0.jar` (Forge Jar-in-Jar):**
  - **PiP Scopes:** optional and **disabled by default** (`fakePipEnabled = false`).
  - **Physical Item Drops:** **disabled by default** (`physicalItemDrop = false`).
  - **First-Person Body:** **enabled by default** and configurable via `F8` / `steelpact_tweaks-client.toml` (`enableFirstPersonBody`).
  - **Gun Durability / Wear / Jamming:** **disabled by default** and configurable via `F8` / `steelpact_tweaks-common.toml` (`enableGunDurability`).
  - **Advanced Health System** & **Free Aim:** **enabled by default**.
  - **Experimental Voxel Gore:** **completely removed** (6 voxel gore mixins stripped from `taczoverhaul.mixins.json`, `ExtrasRev104.gore()` locked off).
- **Integrated `LesRaisins Tactical Equipments 0.4.4` (backported for TaCZ `1.1.8-hotfix2`) inside `steelpact-tacz-sbw-tweaks-1.2.0.jar` (Forge Jar-in-Jar):**
  - **TaCZ 1.1.8 compatibility layer:** patched `mods.toml` (`[1.1.5,)`), stripped TaCZ 1.2.0-only `CreativePackFiltersMixin`, bridged `GunTime` (`TaczGunTimeCompat`) & `AnimationRenderContext` (`TaczAnimationRenderContextCompat`) without JPMS split packages, and added `BedrockAnimatedModel.render(...)` 6-arg overload (`TaczBedrockAnimatedModelCompatMixin`).
  - **Karambit removed:** stripped Karambit index, recipe, model, animation, and textures; replaced creative tab & `smith_table.json` icons with `lrtactical:dagger`.
  - **Flash Shield:** applies **50% movement speed reduction** (`-0.50` `MULTIPLY_TOTAL`) when held in main hand or offhand.
- **Gunpack (`SteelPact-GunsPack-0.5-Alpha.zip`):**
  - Version bump to `0.5-Alpha` paired with `steelpact-tacz-sbw-tweaks-1.2.0.jar`.

### 🇧🇷 Português (BR)
- **Integração do `TaCZ Overhaul 2.1` dentro do `steelpact-tacz-sbw-tweaks-1.2.0.jar` (Forge Jar-in-Jar):**
  - **PiP:** opcional e **desabilitado por padrão** (`fakePipEnabled = false`).
  - **Physical Item Drops:** **desabilitado por padrão** (`physicalItemDrop = false`).
  - **First-Person Body:** **habilitado por padrão**, com opção para desabilitar no `F8` / `steelpact_tweaks-client.toml` (`enableFirstPersonBody`).
  - **Gun Durability / Desgaste / Travamento:** **desabilitado por padrão**, com opção no `F8` / `steelpact_tweaks-common.toml` (`enableGunDurability`).
  - **Advanced Health System** e **Free Aim:** **habilitados por padrão**.
  - **Experimental Voxel Gore:** **removido completamente** (6 mixins de voxel gore removidos do `taczoverhaul.mixins.json` e `ExtrasRev104.gore()` bloqueado).
- **Integração do `LesRaisins Tactical Equipments 0.4.4` (adaptado para o TaCZ `1.1.8-hotfix2`) dentro do `steelpact-tacz-sbw-tweaks-1.2.0.jar` (Forge Jar-in-Jar):**
  - **Camada de compatibilidade TaCZ 1.1.8:** ajustado `mods.toml` (`[1.1.5,)`), removido `CreativePackFiltersMixin` (exclusivo do 1.2.0), redirecionados `GunTime` (`TaczGunTimeCompat`) e `AnimationRenderContext` (`TaczAnimationRenderContextCompat`) sem split packages JPMS, e adicionada a sobrecarga de 6 argumentos de `BedrockAnimatedModel.render(...)` (`TaczBedrockAnimatedModelCompatMixin`).
  - **Karambit removida:** removidos index, receita, modelo, animação e texturas; ícones da aba criativa e `smith_table.json` trocados para `lrtactical:dagger`.
  - **Flash Shield:** deixa o jogador **50% mais lento** (`-0.50` `MULTIPLY_TOTAL` em `MOVEMENT_SPEED`) tanto na mão principal quanto na secundária.
- **Gunpack (`SteelPact-GunsPack-0.5-Alpha.zip`):**
  - Atualizado para `0.5-Alpha` em conjunto com o `steelpact-tacz-sbw-tweaks-1.2.0.jar`.

---

## `[v0.4-alpha]` — 2026-12-03

### 🇺🇸 English
- **Tarkov (`eft:*`) Missing Texture / Model Root-Cause Fix (Arcana Dependency Bundle):**
  - Verified that all `1,221` Tarkov v1.6 entries and `recursion/taczpack.dat` (`21,920,901` bytes) in the unified ZIP are bit-for-bit intact; purple-and-black missing textures occurred when launching without **TacZ: Arcana** (`Arcana-1.1.4-loader-hybrid.jar`) and **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`**.
  - Because `Arcana-1.1.4-loader-hybrid.jar` is a Forge ModLauncher `ITransformationService` / `IModLocator` coremod, it cannot be loaded via Jar-in-Jar inside `steelpact-tacz-sbw-tweaks-1.1.0.jar`. Both mandatory JARs are now bundled directly in the `v0.4-alpha` GitHub Release assets and documented in Requirements & Installation.
- **Gunpack Clean Rebuild & Lang JSON Fixes (`SteelPact-GunsPack-0.4-Alpha.zip`):**
  - Fixed missing trailing commas in `assets/antiques/lang/en_us.json` and `assets/ww/lang/en_us.json` (which caused `MalformedJsonException` warnings on startup).
  - Rebuilt the entire `22,350`-entry archive cleanly via Java `ZipOutputStream` (`499,530,889` bytes) and verified with strict `ZipFile` + `ZipInputStream` validation.

### 🇧🇷 Português (BR)
- **Correção das Armas Preto e Roxo do Tarkov (`eft:*`) — Dependências do Arcana na Release:**
  - Confirmado que todos os `1.221` arquivos do Tarkov v1.6 e o `recursion/taczpack.dat` (`21.920.901` bytes) já estão 100% íntegros no ZIP unificado; as armas ficavam preto e roxo (sem textura/modelo) quando o jogo rodava sem o **TacZ: Arcana** (`Arcana-1.1.4-loader-hybrid.jar`) e o **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`**.
  - Como o `Arcana-1.1.4-loader-hybrid.jar` é um coremod ModLauncher (`ITransformationService` / `IModLocator`), ele não pode ser embutido via Jar-in-Jar dentro do `steelpact-tacz-sbw-tweaks-1.1.0.jar`. Os dois JARs obrigatórios agora acompanham diretamente os assets da release `v0.4-alpha` e estão documentados nos requisitos/instalação.
- **Reempacotamento Limpo & Correção de JSONs de Idioma (`SteelPact-GunsPack-0.4-Alpha.zip`):**
  - Corrigidas vírgulas faltantes em `assets/antiques/lang/en_us.json` e `assets/ww/lang/en_us.json` (que geravam erros de `MalformedJsonException` no log ao iniciar).
  - Arquivo ZIP (`22.350` entradas, `499.530.889` bytes) reconstruído de forma limpa via Java `ZipOutputStream` e validado com `ZipFile` + `ZipInputStream`.

---

## `[v0.3-alpha]` & `Steel Pact Tacz/SBW Tweaks v1.1.0` — 2026-12-01

### 🇺🇸 English
- **Integrated Mesh Loaders inside `steelpact-tacz-sbw-tweaks-1.1.0.jar` (Forge Jar-in-Jar):**
  - Bundled `tacz-mesh-loader` (`0.1.6`) and `Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`) directly inside `META-INF/jarjar/`.
  - No separate mesh loader JARs needed in `mods/` — supports **hybrid rendering** for both `poly_mesh` packs (`ts`, `warsaw`, `murasamet`, etc.) and standard Bedrock `cubes` packs (including Tarkov v1.6 and all other 665 weapons).
- **Gunpack (`SteelPact-GunsPack-0.3-Alpha.zip`):**
  - Version bump to `0.3-Alpha` (`678` weapons, `287` ammo types, `386` attachments, `8,512` `.ogg` sounds) paired with `steelpact-tacz-sbw-tweaks-1.1.0.jar`.

### 🇧🇷 Português (BR)
- **Mesh Loaders integrados dentro de `steelpact-tacz-sbw-tweaks-1.1.0.jar` (Forge Jar-in-Jar):**
  - Embutidos `tacz-mesh-loader` (`0.1.6`) e `Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`) diretamente em `META-INF/jarjar/`.
  - Não exige mais baixar os mesh loaders separados em `mods/` — suporta **renderização híbrida**, rodando tanto packs em `poly_mesh` (`ts`, `warsaw`, `murasamet`, etc.) quanto packs normais em Bedrock `cubes` (incluindo Tarkov v1.6 e as outras 665 armas).
- **Gunpack (`SteelPact-GunsPack-0.3-Alpha.zip`):**
  - Atualizado para `0.3-Alpha` (`678` armas, `287` munições, `386` acessórios, `8.512` sons `.ogg`) em conjunto com o `steelpact-tacz-sbw-tweaks-1.1.0.jar`.

---

## `[v0.2-alpha]` — 2026-11-30

### 🇺🇸 English
- **Added 13 AT / RPG / MANPADS Launchers (`SteelPact-GunsPack-0.2-Alpha.zip` — now `678` weapons total):**
  - **Vanguard Armament (`ts`):** `ts:fim92` (FIM-92 Stinger), `ts:gustavm4` (Carl Gustaf M4 / MAAWS), `ts:fgm172` (FGM-172A SRAW), `ts:at4_he`, `ts:at4_laser`, `ts:m72law`.
  - **Warsaw (`warsaw`):** `warsaw:mk153_bf4` (MK153 SMAW — `rorsch_mk1` intentionally excluded).
  - **KhanPowder (`murasamet`):** `murasamet:at4` (AT-4 HEAT), `murasamet:boys` (Boys Anti-Tank Rifle), `murasamet:panzerfaust` (Panzerfaust HEAT), `murasamet:rpg7_og7he`, `murasamet:rpg7_pg7heat`, `murasamet:rpg7_pg7vr_tandem_heat` (only the 6 AT/RPG launchers kept; 63 non-launcher guns pruned).
- **Fixed `tacz_tags` JSONs (Restored Extended Mags & Attachments):**
  - Fixed 26 `tacz_tags/*.json` files that had `{"value": [...], "Count": N}` wrappers (`extended_mag.json`, `light_extended_mag.json`, `sniper_extended_mag.json`, etc.).
  - Fixed 6 space-concatenated/blank tag entries (`ar_laser.json`, `grip.json`, `muzzle.json`, `scope.json`, `scope_sight.json`, `stock.json`) and 2 missing commas in `ww` (`m1928a1.json`, `m28s.json`) that caused `ResourceLocationException` on world load/creation.
- **Companion Mod (`steelpact-tacz-sbw-tweaks-1.0.0.jar`):**
  - Added **BVP Gunner Vignette** overlay (`bvp_gunner_vignette.png`) + `F8` toggle (`BVP: Vinheta de Gunner`) rendered underneath SBW's default vector reticle and HUD for enclosed ground/naval gunners (automatically excludes open-top technicals/external turrets and aircraft).
  - Removed legacy `tap_*` 2D black letterbox border code from `VehicleCrosshairOverlayMixin` and updated compile target to `BVP-SBW`.

### 🇧🇷 Português (BR)
- **Adicionados 13 Launchers AT / RPG / MANPADS (`SteelPact-GunsPack-0.2-Alpha.zip` — agora `678` armas no total):**
  - **Vanguard Armament (`ts`):** `ts:fim92` (FIM-92 Stinger), `ts:gustavm4` (Carl Gustaf M4 / MAAWS), `ts:fgm172` (FGM-172A SRAW), `ts:at4_he`, `ts:at4_laser`, `ts:m72law`.
  - **Warsaw (`warsaw`):** `warsaw:mk153_bf4` (MK153 SMAW — `rorsch_mk1` excluído intencionalmente).
  - **KhanPowder (`murasamet`):** `murasamet:at4` (AT-4 HEAT), `murasamet:boys` (Boys Anti-Tank Rifle), `murasamet:panzerfaust` (Panzerfaust HEAT), `murasamet:rpg7_og7he`, `murasamet:rpg7_pg7heat`, `murasamet:rpg7_pg7vr_tandem_heat` (mantidos apenas os 6 launchers; 63 armas não-launcher removidas).
- **Correção das `tacz_tags` (Carregadores Estendidos & Acessórios):**
  - Corrigidos 26 arquivos `tacz_tags/*.json` que estavam com wrapper `{"value": [...], "Count": N}` (`extended_mag.json`, `light_extended_mag.json`, `sniper_extended_mag.json`, etc.).
  - Corrigidos 6 arquivos com IDs colados por espaço/vazios (`ar_laser.json`, `grip.json`, `muzzle.json`, `scope.json`, `scope_sight.json`, `stock.json`) e 2 arquivos sem vírgula no pack `ww` (`m1928a1.json`, `m28s.json`) que causavam `ResourceLocationException` ao criar/abrir mundos.
- **Mod Complementar (`steelpact-tacz-sbw-tweaks-1.0.0.jar`):**
  - Adicionada a **Vinheta de Gunner do BVP** (`bvp_gunner_vignette.png`) + toggle no menu `F8` (`BVP: Vinheta de Gunner`), renderizada por baixo do retículo vetorial e HUD padrão do BVP/SBW em assentos fechados de veículos terrestres/navais (excluindo technicals/torretas abertas e aeronaves).
  - Removido o código antigo de borda preta `tap_*` do `VehicleCrosshairOverlayMixin` e atualizado o mod para compilar contra `BVP-SBW`.

---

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
