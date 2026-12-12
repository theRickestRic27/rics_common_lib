<img src="src/main/resources/assets/rics_common_lib/icon.png" width="128">

# Ric's Common Lib

> **DISCLAIMER!: VIBE-CODED.** This mod was written with AI coding assistants under the direction of theRickestRic27. It is tested as described in the test notes of this README and comes with no warranty (MIT License). Read the code before you trust it.

Small shared library for **Ric's other mods**. No gameplay. Version **1.0.0**.

You only need this jar if another Ric mod asks for it.

## Install

Fabric Loader, Fabric API, Java 25, Minecraft 26.3. Put `rics-common-lib-1.0.0-fabric-26.3.jar` in `mods/`.

## How to use

**Players:** install it when a Ric mod lists it as a dependency. There is nothing to configure here.

**Mod authors:** depend on `rics_common_lib` `>=1.0.0`. Helpers:

`ConfigKeybinds` — open a config screen from a numpad key and Mod Menu  
`ConfigPanelLayout` — dark config panel layout  
`WorldConfigSync` — sync world settings from an operator's config screen  

## Test notes / MSPT

Library only. Idle: no tick work until a consumer registers a keybind (then one `consumeClick` pass). No dedicated-server job of its own. MSPT attributable to this jar alone is negligible / not measurable as a separate system.

## License

MIT, see LICENSE. Copyright (c) 2026 theRickestRic27.

Icon is an original composite for this mod. Mod Menu is optional and not bundled.
