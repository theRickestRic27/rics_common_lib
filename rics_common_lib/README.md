<img src="src/main/resources/assets/rics_common_lib/icon.png" width="128">

# Ric's Common Lib

> **Vibe coded.** This mod was written with AI coding assistants under the direction of theRickestRic27. It is tested as described in the test notes of this README and comes with no warranty (MIT License). Read the code before you trust it.

Shared Fabric **library** for Ric's Minecraft 26.3 mods. No gameplay items or blocks. Version **0.1.1**.

Jar: `releases/rics-common-lib-0.1.1-fabric-26.3.jar`  
Source: `releases/sources/rics-common-lib-0.1.1-source.zip`

## Install

Requires Fabric Loader 0.20.1+, Fabric API, Java 25, Minecraft 26.3. Put this jar in `mods/` together with any mod that lists `depends.rics_common_lib`.

Players who only use Ric's gameplay mods get this jar as a **required dependency** (Modrinth / CurseForge will pull it when those mods declare it).

Mod Menu is optional; when present, config screens registered through this lib appear automatically.

## How to use

For **mod authors**. Players do not open a settings screen for this library.

### Depend (Fabric)

In `fabric.mod.json`:

```json
"depends": {
  "rics_common_lib": ">=0.1.1"
}
```

At build time, either put the jar on the compile classpath (local `releases/` or Modrinth Maven once published) or compile against the same sources. Runtime only needs the remapped jar in `mods/`.

### ConfigKeybinds (client)

```java
ConfigKeybinds.registerOpenConfig(
    "rics_example",
    ConfigKeybinds.KP_1,           // SDL 89; KP_2=90 … KP_9=97
    parent -> new ExampleConfigScreen(parent));
```

Registers `key.<modId>.config` under category `<modId>:main`, opens the screen on key press, and publishes the factory to Mod Menu (`getProvidedConfigScreenFactories`). Add lang: `"key.<modId>.config": "Open Ric's <Name> config"`.

### ConfigPanelLayout (client UI)

`dev.rics.common_lib.ui.ConfigPanelLayout` — dark bevelled panel metrics, `drawBevelledPanel`, `fitContentWidth`, `buttonWidth`, `wrap`, `noteHeight`, `rowWidth`.

### WorldConfigSync (common + client)

Each mod keeps its own `CustomPacketPayload` + `StreamCodec`. Call from the common `ModInitializer`:

```java
WorldConfigSync.register(MyConfigPacket.TYPE, MyConfigPacket.CODEC, new WorldConfigSync.Handler<>() {
    public boolean valid(MyConfigPacket p) { return p.valid(); }
    public void applyOnWorld(MyConfigPacket p) { MyConfig.set(...); MyConfig.save(); }
    public MyConfigPacket current() { return MyConfigPacket.current(); }
    public void applyOnClient(MyConfigPacket p) { MyConfig.set(...); /* memory only */ }
    public void reloadLocal() { MyConfig.load(); }
    public String deniedMessage() { return "Ric's Example: only operators can change the settings."; }
    public String savedMessage() { return "Ric's Example: settings saved."; }
});
```

Operator-only Save, JOIN push (not singleplayer), client apply + reload local file on disconnect. Not for client-only configs.

### Not in 0.1.x

Digit EditBox helpers, Save/Defaults/Cancel row factory, and `JsonConfigFile` are planned for a later 0.x (board N-common-plan-0.2, deferred until after this public 0.1.x ship).

## Test notes

Gradle build; jar contains MIT license file, icon, and the three API trees. Idle: no per-tick work until a consumer registers a keybind. Consumer in-game tests live with those mods.

## Build

```text
set JAVA_HOME=...\rics_litematica_cannon\rics_litematica_cannon\build\jdk\jdk-25.0.5.1+2
gradlew.bat build
```

## License

MIT, see LICENSE. Copyright (c) 2026 theRickestRic27.

Third-party: the Mod Menu / project **icon** is an original composite (dark panel, outline text, skin head). The book silhouette was painted from the look of Minecraft's knowledge book for recognition only; Mojang textures are not redistributed as a separate item texture in this jar. Minecraft itself remains Mojang's. Mod Menu is an optional soft dependency (compileOnly) and is not bundled.
