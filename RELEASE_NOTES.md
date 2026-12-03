# SteelPact GunsPack `v0.4-alpha` + Steel Pact Tacz/SBW Tweaks `v1.1.0`

---

## 🇧🇷 Português (BR)

Atualização `v0.4-alpha` corrigindo o problema de texturas **preto e roxo** nas armas do **Tarkov (`eft:*`)** com a inclusão oficial dos dois JARs obrigatórios do **TacZ: Arcana** diretamente na release, além de correções de sintaxe JSON e reempacotamento limpo do ZIP.

### Novidades da `v0.4-alpha`
- **Correção do Tarkov (`eft:*` preto e roxo / sem textura):** O Tarkov v1.6 criptografa modelos, animações e texturas em `recursion/taczpack.dat` (`21,9 MB`, 100% íntegro no ZIP). Para descriptografar corretamente no cliente, **`Arcana-1.1.4-loader-hybrid.jar`** e **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** precisam estar diretamente em `.minecraft/mods/` *(o Arcana usa `ITransformationService` / `IModLocator` no boot do Forge, portanto não pode ser embutido via Jar-in-Jar no tweaks mod)*. Agora ambos vão anexados nesta release!
- **Correções em arquivos de idioma:** Adicionadas as vírgulas que faltavam em `assets/antiques/lang/en_us.json` e `assets/ww/lang/en_us.json`, eliminando `MalformedJsonException` ao iniciar o jogo.
- **ZIP reconstruído do zero (`SteelPact-GunsPack-0.4-Alpha.zip`):** Reempacotado via Java `ZipOutputStream` (`22.350` entradas, `678` armas) e verificado com `ZipInputStream`.
- Mantém todas as novidades da `v0.3-alpha` e `v0.2-alpha`: **`tacz-mesh-loader` (`0.1.6`) + `Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`) embutidos via Jar-in-Jar** no `steelpact-tacz-sbw-tweaks-1.1.0.jar`, `tacz_tags` reparadas, Vinheta de Gunner do BVP (`F8`), limites de rede 32 MB / 64 MB e ícones 3D do Alex Kim.

### Instalação Rápida
1. Baixe **todos os 4 arquivos** abaixo.
2. Coloque `SteelPact-GunsPack-0.4-Alpha.zip` em `.minecraft/tacz/` *(remova `0.3-Alpha.zip` / `0.2-Alpha.zip` / `0.1-Alpha.zip`)*.
3. Coloque **`steelpact-tacz-sbw-tweaks-1.1.0.jar`**, **`Arcana-1.1.4-loader-hybrid.jar`** e **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** em `.minecraft/mods/` *(remova versões antigas do `steelpact-tacz-sbw-tweaks`, `tacz-mesh-loader` / `Senkos-Mesh-Loader` avulsos e `simplebedrockmodel` não-compat, se existirem)*.

---

## 🇺🇸 English

`v0.4-alpha` release fixing **purple-and-black missing textures** on **Tarkov (`eft:*`)** weapons by shipping both mandatory **TacZ: Arcana** dependency JARs directly in the release assets, alongside lang JSON syntax fixes and a clean ZIP rebuild.

### What's New in `v0.4-alpha`
- **Tarkov (`eft:*`) Missing Texture / Model Fix:** Tarkov v1.6 encrypts its models, animations, and textures inside `recursion/taczpack.dat` (`21.9 MB`, 100% intact inside the ZIP). Decrypting those assets requires **`Arcana-1.1.4-loader-hybrid.jar`** and **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** directly in `.minecraft/mods/` *(Arcana is a Forge ModLauncher `ITransformationService` / `IModLocator` coremod, so it cannot be bundled via Jar-in-Jar inside the tweaks JAR)*. Both required JARs are now attached to this release!
- **Malformed Lang JSON Fixes:** Fixed missing trailing commas in `assets/antiques/lang/en_us.json` and `assets/ww/lang/en_us.json`, eliminating `MalformedJsonException` warnings during resource loading.
- **Clean ZIP Rebuild (`SteelPact-GunsPack-0.4-Alpha.zip`):** Rebuilt cleanly via Java `ZipOutputStream` (`22,350` entries, `678` weapons) and verified with strict `ZipInputStream` checks.
- Includes everything from `v0.3-alpha` & `v0.2-alpha`: **Jar-in-Jar `tacz-mesh-loader` (`0.1.6`) + `Senkos-Mesh-Loader` (`0.8.0-beta.9-scope-pass-fix`)** inside `steelpact-tacz-sbw-tweaks-1.1.0.jar`, repaired `tacz_tags`, BVP Gunner Vignette (`F8`), 32 MB / 64 MB packet limits, and Alex Kim 3D GUI icons.

### Quick Install
1. Download **all 4 assets** below.
2. Put `SteelPact-GunsPack-0.4-Alpha.zip` into `.minecraft/tacz/` *(remove `0.3-Alpha.zip` / `0.2-Alpha.zip` / `0.1-Alpha.zip`)*.
3. Put **`steelpact-tacz-sbw-tweaks-1.1.0.jar`**, **`Arcana-1.1.4-loader-hybrid.jar`**, and **`simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar`** into `.minecraft/mods/` *(remove old `steelpact-tacz-sbw-tweaks`, standalone `tacz-mesh-loader` / `Senkos-Mesh-Loader`, and non-compat `simplebedrockmodel` JARs if present)*.

---

## 🔐 Assets & SHA-256 Checksums

| File | Size | SHA-256 |
| :--- | :---: | :--- |
| `SteelPact-GunsPack-0.4-Alpha.zip` | `476.39 MB` (`499,530,889` bytes) | `1a103bd6f4be84f015846ec62195cc6f59529784edb0469270daa70398a7081a` |
| `steelpact-tacz-sbw-tweaks-1.1.0.jar` | `338.09 KB` (`346,209` bytes) | `2c2541f7bb73ba6f9c49a206937695e8edff0b041ada1d7c5ef1d6562d3dc700` |
| `Arcana-1.1.4-loader-hybrid.jar` | `7.46 MB` (`7,826,332` bytes) | `b0a9ba0cc00de886a0b7162dff5073b9255910e951b5f5a2655c01490eee7dfa` |
| `simplebedrockmodel-2.5.2-forge-mc1.20.1-arcana-compat.jar` | `1.06 MB` (`1,110,357` bytes) | `2137e552f04c8fafe221e6373e4ec27ec971c73c2a3098b598eaf9cf177fd8b1` |
