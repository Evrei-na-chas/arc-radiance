package ru.arc.radiance;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.arc.radiance.graphics.GpuDetector;
import ru.arc.radiance.graphics.RadianceMode;

public class ArcRadianceClient implements ClientModInitializer {
    public static final String MOD_ID = "arc-radiance";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arc-radiance.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.arc-radiance"
        ));

        ClientTickEvents.START_CLIENT_TICK.register(client -> GpuDetector.detectOnce());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                RadianceMode.toggle(client);
            }
        });
    }
}
