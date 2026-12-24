[🇧🇷 Português (BR)](README.pt-BR.md) | [🇺🇸 English](README.md)

# SteelPact GunsPack (`v0.49-alpha`) & SteelPact Tweaks (`v1.2.0`)

O arsenal oficial de infantaria, medicina tática e proteção balística do modpack **SteelPact** (Minecraft **Forge 1.20.1** / **TaCZ 1.2.0**).

Reúne dezenas de packs de armas curados, deduplicados e balanceados em um único pacote (**`SteelPact-GunsPack-0.8-Alpha.zip`**) acompanhado do mod **`steelpact-tacz-sbw-tweaks-1.2.0.jar`**, que integra diretamente (sem precisar baixar separado):
- **SteelPact Uniforms** (uniformes militares, capacetes e coletes táticos)
- **TaCZ Overhaul** (saúde por membros estilo Tarkov, Free Aim, carregadores unificados)
- **LesRaisins Tactical Equipments** (itens médicos, táticos e granadas)
- **Stims & Cigarros customizados** (imunidade à supressão e estancamento de sangramento)
- **SBW Optimized & MeshLoader**

---

## O que você encontra jogando no SteelPact?

### 🔫 Combate de Infantaria & Balística Realista
- **Centenas de armas em `poly_mesh`:** Modelos leves e detalhados (incluindo o pacote completo do **EFT** — **sem depender do Arcana**).
- **Balística de verdade:** Velocidades de projéteis baseadas nos calibres reais, queda balística realista, dano/penetração padronizados e dano proporcional contra aeronaves.
- **Escopetas realistas (Buckshot):** Chumbo grosso tem **0% de penetração** contra placas balísticas — ideal para acertar membros desprotegidos ou causar trauma contuso.
- **Postura e apoio:** Deitar (`prone`) reduz drasticamente recuo e dispersão em fuzis, LMGs, DMRs e snipers. Apoiar metralhadoras pesadas (DShK, M2, Mk19) em muretas de 1 bloco reduz o recuo — e essas armas pesadas só disparam agachado ou deitado.
- **Free Aim real (`TaCZ Additions`) e menu `F8`:** O Free Aim do `TaCZ Overhaul` foi desativado; o `TaCZ Additions` é o único sistema de Free Aim/fire kick, com alinhamento físico do cano à bala, recuo estilo Squad por postura e interface ao vivo no `F8` (incluindo aba `TACZOP`).
- **Caixa Gratuita de Blueprints, Bancada 3D e Integração HBM:** Navegador gratuito de armas e veículos na `superbwarfare:blueprint_research_table`, montador 3D 360° de presets na `tacz:gun_smith_table` (`steelpact_tweaks:preset_blueprint`) e bloqueio automático das receitas de craft do TaCZ quando **HBM SteelPact Edition** está instalado.
- **Compatibilidade Voxy / LOD e impactos à distância:** Patch opcional de `getQuads` Forge para blocos HBM/Golem-Core no Neo-Voxy e efeitos de impacto de balas do TaCZ visíveis entre `32m` e `1500m`.
- **Arsenal limpo e coerente:** Mais de 138 munições e armas duplicadas removidas, carregadores unificados por família real (STANAG 5.56, AK-74, AKM, SVD, FAL, G3, MP5, Glock, etc.) e SKS clássica alimentada diretamente por munição solta.

### 🩺 Sistema Médico (6 Membros — Estilo Tarkov)
- **HUD corporal e tela completa (`H`):** Cabeça, tórax, braços e pernas com **Sangramento Leve**, **Sangramento Pesado**, **Fratura**, **Concussão** e membros pretos (zerados).
- **Itens médicos com barra de durabilidade:**
  - **AI-2:** `200` de durabilidade (`1:1` por HP curado, até `60 HP` por uso).
  - **CAR Medkit:** `2000` de durabilidade (`1:1` por HP curado).
  - **CMS / Surv12:** Restauram membros pretos e curam fraturas.
  - **Golden Star (`10 min`)**, **Ibuprofeno (`5 min`)** e **Vaselina (`3 min`)** de analgésico.
  - **Cigarros:** `3s` de imunidade à supressão.
  - **Stim Shot:** Cura sangramentos ativos, `1 min` imune a novos sangramentos, `2 min` de regeneração lenta e `2 min` de analgésico.
- **Analgésicos funcionam de verdade:** Permite andar normalmente com pernas quebradas/zeradas — correr ainda causa dano a cada 2 passos.
- **Tela de morte realista** com fade-out preto e **compatibilidade total com supressão**.

### 🦺 Placas Balísticas & Capacetes
- **Placas no slot do Curios (`NIJ I, IIA, II, IIIA, III e IV`):** Exigem colete tático equipado e **protegem apenas o tórax**. Braços e pernas estão sempre expostos!
- **Roupas e coletes com durabilidade infinita:** Só as **placas** e os **capacetes** desgastam.
- **Ricochete em capacetes:** Chances reais de ricochete por calibre (`55%` / `45%` / `35%`), causando apenas concussão e `0` de dano. O **Altyn** aguenta até 3 tiros de pistola ou 1 de fuzil.
- **Primeira pessoa limpa:** Mangas dos uniformes somem automaticamente ao segurar armas, mantendo calças e sapatos visíveis.

### 🚀 MANPADS & ATGMs (`Stinger FIM-92` / `FGM-172`)
- **Alcance de `2.000 metros`** no Stinger, lock-on inclusive em veículos distantes no LOD (Voxy), HUD limpo em texto (`SEEKING` / `LOCKING` / `LOCKED`) e **áudio 3D posicional exclusivo por estágio** (sem sobreposição).

---

## Como Instalar

1. **Minecraft `1.20.1`** com **Forge `47.3.19+`**, **TaCZ `1.2.0-hotfix2`** e **Curios API**.
2. **Dependência obrigatória (cliente):** [**Accelerated Rendering**](https://github.com/Argon4W/AcceleratedRendering) (`1.0.18-1.20.1-alpha` ou compatível — obrigatório para renderizar as armas `poly_mesh` na GPU via *compute shaders* e evitar quedas de ~71 para ~27 FPS na CPU).
3. Baixe **ambos** os arquivos da última release em [Releases](https://github.com/pietromiranda9378/SteelPact-GunsPack/releases):
   - `steelpact-tacz-sbw-tweaks-1.2.0.jar` → coloque na pasta **`mods/`**.
   - `SteelPact-GunsPack-0.8-Alpha.zip` → coloque na pasta **`tacz/`**.
4. *(Recomendado)* Use junto com **SteelPact SuperbWarfare** e **Simple Voice Chat**.
