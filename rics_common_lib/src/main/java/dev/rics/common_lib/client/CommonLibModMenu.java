package dev.rics.common_lib.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;

/**
 * Exposes every screen registered through {@link ConfigKeybinds#registerOpenConfig}
 * to Mod Menu via {@link #getProvidedConfigScreenFactories()}. Consumers do not need
 * their own {@code modmenu} entrypoint when they use that register method.
 *
 * <p>Loaded only when Mod Menu is installed (entrypoint {@code modmenu}).
 */
public final class CommonLibModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        // This library has no own settings screen.
        return null;
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        Map<String, ConfigScreenFactory<?>> map = new HashMap<>();
        for (var e : ConfigKeybinds.allScreenFactories().entrySet()) {
            FunctionScreen factory = new FunctionScreen(e.getValue());
            map.put(e.getKey(), factory);
        }
        return map;
    }

    private record FunctionScreen(java.util.function.Function<Screen, Screen> fn) implements ConfigScreenFactory<Screen> {
        @Override
        public Screen create(Screen parent) {
            return fn.apply(parent);
        }
    }
}
