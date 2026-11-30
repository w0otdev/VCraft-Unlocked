# Third-party notices

Nexora is proprietary software (see `LICENSE`). It contains or uses the third-party components listed below, each under its own licence.

## Code and assets included in Nexora

The following components are used under the MIT License. Each copyright notice below applies to the files listed with it, together with the permission notice in [MIT License](#mit-license).

### Visuality

- Author: PinkGoosik
- Source: https://github.com/PinkGoosik/visuality
- Licence: MIT
- Copyright (c) 2021 Alexey Belyaev
- Used in Nexora: Ambient particle effects in `vcraft.client.visuality`. Modified; all textures are Nexora's own.

### Fancy World Animations

- Author: maDU59
- Source: https://github.com/maDU59/FancyWorldAnimations
- Licence: MIT
- Copyright (c) maDU59
- Used in Nexora: Mod-compatibility mixin plugin logic (`ModCompatPlugin`). Modified.

### Interactive Hotbar (Immersive Hotbar)

- Author: DerpDerpling
- Source: https://github.com/DerpDerpling/Interactive-Hotbar
- Licence: MIT
- Copyright 2025 DerpDerpling
- Used in Nexora: Tooltip animation state (`TooltipAnimationState`, `TooltipAnimationsMixin`). Modified.

### WalksyLib

- Author: Walksy
- Source: https://github.com/Walksy/WalksyLib
- Licence: MIT
- Copyright (c) 2026 Walksy
- Used in Nexora: Shield-disable detection (`ShieldDisableSparkTracker` and its two mixins). Modified.

### Advancements Reloaded / AdvancementInfo

- Author: 42atomys; Gbl
- Source: https://github.com/42atomys/fabric-advancementinfo-reloaded
- Licence: MIT
- Copyright (c) 2024 42atomys (the upstream file reads "20024"); AdvancementInfo by Gbl
- Used in Nexora: Advancement screen in `vcraft.client.advancements`. Modified; all textures are Nexora's own.

### Fancy Glint

- Author: archon_andromeda
- Source: Modrinth project `fancy-glint`
- Licence: Creative Commons Attribution 4.0 International (CC BY 4.0), https://creativecommons.org/licenses/by/4.0/
- Used in Nexora: enchantment glint shaders `assets/minecraft/shaders/core/glint.vsh`, `glint.fsh` and `shaders/include/vcraft_glint.glsl`. Modified (renamed include, adapted to the Nexora render pipeline).

## Bundled libraries

### MixinExtras 0.5.0

- Source: https://github.com/LlamaLad7/MixinExtras
- Licence: MIT
- Copyright (c) 2022-present LlamaLad7
- Bundled (jar-in-jar); its own `LICENSE_MixinExtras` is kept inside the nested jar.

### JNA and JNA Platform 5.17.0

- Source: https://github.com/java-native-access/jna
- Licence: Apache-2.0 (JNA is dual-licensed Apache-2.0 OR LGPL-2.1-or-later; Nexora uses it under Apache-2.0)
- Copyright (c) 2007-present JNA contributors
- Bundled (jar-in-jar); `META-INF/LICENSE`, `AL2.0` and `LGPL2.1` are kept inside the nested jars. No changes were made.

## Runtime dependencies (not bundled)

- **Fabric Loader** — https://github.com/FabricMC/fabric-loader — Apache-2.0
- **Fabric API** — https://github.com/FabricMC/fabric — Apache-2.0
- **Sodium, Iris (optional compatibility only)** — https://github.com/CaffeineMC/sodium — PolyForm Shield / LGPL-3.0 — Nexora only targets their classes through optional mixins and contains none of their code

Minecraft is a trademark of Mojang Synergies AB. Nexora is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.

## MIT License

```
Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
