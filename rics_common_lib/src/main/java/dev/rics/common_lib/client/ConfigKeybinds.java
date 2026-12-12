package dev.rics.common_lib.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/**
 * Shared config open keybind (SDL numpad scancodes) and screen factory registry
 * for Mod Menu ({@code config-open-keybind.mdc}).
 *
 * <p>Call {@link #registerOpenConfig} from the consumer's client initializer.
 * One client tick in this library consumes every registered key.
 */
@Environment(EnvType.CLIENT)
public final class ConfigKeybinds {
    /** SDL scancodes for KP_1 .. KP_9 (not GLFW 321–329). */
    public static final int KP_1 = 89;
    public static final int KP_2 = 90;
    public static final int KP_3 = 91;
    public static final int KP_4 = 92;
    public static final int KP_5 = 93;
    public static final int KP_6 = 94;
    public static final int KP_7 = 95;
    public static final int KP_8 = 96;
    public static final int KP_9 = 97;

    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();
    private static boolean tickRegistered;

    private ConfigKeybinds() {}

    /**
     * Registers {@code key.<modId>.config} with the given default SDL numpad scancode
     * and stores {@code screenFactory} for the keybind and for Mod Menu.
     *
     * @param modId Fabric mod id (also used for the key category {@code <modId>:main})
     * @param sdlKpScancode one of {@link #KP_1} .. {@link #KP_9}
     * @param screenFactory builds the config screen; argument is the parent screen
     */
    public static void registerOpenConfig(String modId, int sdlKpScancode, Function<Screen, Screen> screenFactory) {
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(screenFactory, "screenFactory");
        if (sdlKpScancode < KP_1 || sdlKpScancode > KP_9) {
            throw new IllegalArgumentException("sdlKpScancode must be SDL KP_1..KP_9 (89..97), got " + sdlKpScancode);
        }
        if (ENTRIES.containsKey(modId)) {
            throw new IllegalStateException("Config keybind already registered for " + modId);
        }

        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + modId + ".config",
            InputConstants.Type.KEYBOARD,
            sdlKpScancode,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(modId, "main"))));

        ENTRIES.put(modId, new Entry(key, screenFactory));
        ensureTick();
    }

    /** Screen factory previously passed to {@link #registerOpenConfig}, or null. */
    public static Function<Screen, Screen> screenFactory(String modId) {
        Entry e = ENTRIES.get(modId);
        return e == null ? null : e.screenFactory;
    }

    /**
     * All registered factories, keyed by mod id, for
     * {@code ModMenuApi.getProvidedConfigScreenFactories()}.
     */
    public static Map<String, Function<Screen, Screen>> allScreenFactories() {
        Map<String, Function<Screen, Screen>> out = new LinkedHashMap<>();
        for (var e : ENTRIES.entrySet()) out.put(e.getKey(), e.getValue().screenFactory);
        return Collections.unmodifiableMap(out);
    }

    private static void ensureTick() {
        if (tickRegistered) return;
        tickRegistered = true;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (Entry entry : ENTRIES.values()) {
                while (entry.key.consumeClick()) {
                    client.gui.setScreen(entry.screenFactory.apply(client.gui.screen()));
                }
            }
        });
    }

    private record Entry(KeyMapping key, Function<Screen, Screen> screenFactory) {}
}
