<img src="src/main/resources/assets/rics_common_lib/icon.png" width="128">

# Ric's Common Lib

> **Vibe coded.** This mod was written with AI coding assistants under the direction of theRickestRic27. It is tested as described in the test notes of this README and comes with no warranty (MIT License). Read the code before you trust it.

Shared Fabric **library** for Ric's Minecraft 26.3 mods. No gameplay items or blocks. Version **0.1.0**.

Jar: `releases/rics-common-lib-0.1.0-fabric-26.3.jar`  
Source: `releases/sources/rics-common-lib-0.1.0-source.zip`

## Install

Requires Fabric Loader 0.20.1+, Fabric API, Java 25, Minecraft 26.3. Put the jar in `mods/` together with any Ric mod that lists `depends.rics_common_lib`.

Mod Menu is optional; when it is present, config screens registered through this lib appear automatically.

## How to use

For **mod authors** (players only need the jar as a dependency of another mod).

### ConfigKeybinds (client)

Register once from your client initializer:

```java
ConfigKeybinds.registerOpenConfig(
    "rics_example",
    ConfigKeybinds.KP_1,           // SDL 89; KP_2=90 … KP_9=97
    parent -> new ExampleConfigScreen(parent));
```

This registers `key.<modId>.config` under category `<modId>:main`, opens the screen on key press, and publishes the same factory to Mod Menu (`getProvidedConfigScreenFactories`). You can drop your own `ModMenuApi` class and `modmenu` entrypoint when you migrate.

Add a lang line: `"key.<modId>.config": "Open Ric's <Name> config"`.

### ConfigPanelLayout (client UI)

`dev.rics.common_lib.ui.ConfigPanelLayout` — dark bevelled panel metrics, `drawBevelledPanel`, `fitContentWidth`, `buttonWidth`, `wrap`, `noteHeight`, `rowWidth`. Same behaviour as `scripts/config-screen/ConfigPanelLayout.java`.

### WorldConfigSync (common + client)

Each mod keeps its own `CustomPacketPayload` + `StreamCodec`. Call from your **common** `ModInitializer` (before or after this lib's client entry; late client calls are attached too):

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

Behaviour matches `config-sync-to-server.mdc`: operator-only Save, broadcast, JOIN push (not in singleplayer), client apply + reload local file on disconnect.

Not for client-only configs (for example Seamless Loading Screen, Hurt Haptics).

### Not in 0.1.0

Digit-only `EditBox` helpers, Save/Defaults/Cancel row factory, and `JsonConfigFile` are planned for a later 0.x release.

## Consumers (board)

After 0.1.0, each consumer mod should add `"rics_common_lib": ">=0.1.0"` to `depends`, delete its local `ConfigPanelLayout` / keybind glue / config-sync clone, and call the APIs above. This library does not edit those mods.

## Test notes

Headless dedicated server: jar loads, no tick work when idle (library only registers receivers when consumers call `WorldConfigSync.register`).  
MSPT: idle cost of this jar alone is not measurable beyond Fabric's own overhead; no per-tick loops until a consumer registers a keybind (then one `consumeClick` scan over registered keys).

Not measured in this release: a full multi-mod Mod Menu + operator Save round-trip (that belongs to each consumer's release tests after they depend on this jar).

## Build

```text
set JAVA_HOME=...\rics_litematica_cannon\rics_litematica_cannon\build\jdk\jdk-25.0.5.1+2
gradlew.bat build
```

## License

MIT, see LICENSE. Copyright (c) 2026 theRickestRic27.
