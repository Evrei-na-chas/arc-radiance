package ru.arc.radiance.graphics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

/**
 * «Radiance Mode»: пресет графики под Intel Arc.
 * Включает дальность прорисовки, мягкое освещение, плотные частицы
 * и снимает лимит FPS, чтобы Arc A750 не упиралась в стандартный кап.
 */
public final class RadianceMode {
    private static boolean enabled = false;
    private static final Map<String, Object> saved = new HashMap<>();

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle(MinecraftClient client) {
        GameOptions o = client.options;
        if (!enabled) {
            save(o);
            apply(o);
            enabled = true;
            client.player.sendMessage(
                    Text.literal("[Arc Radiance] Режим включён: " + GpuDetector.getGpuName()), true);
        } else {
            restore(o);
            enabled = false;
            client.player.sendMessage(
                    Text.literal("[Arc Radiance] Режим выключен"), true);
        }
        o.write();
    }

    private static void save(GameOptions o) {
        saved.clear();
        saved.put("viewDistance", o.getViewDistance().getValue());
        saved.put("graphicsMode", o.getGraphicsMode().getValue());
        saved.put("clouds", o.getCloudRenderMode().getValue());
        saved.put("entityDistance", o.getEntityDistanceScaling().getValue());
        saved.put("particles", o.getParticles().getValue());
        saved.put("maxFps", o.getMaxFps().getValue());
    }

    private static void apply(GameOptions o) {
        o.getViewDistance().setValue(20);
        o.getGraphicsMode().setValue(GraphicsMode.FANCY);
        o.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
        o.getEntityDistanceScaling().setValue(1.5);
        o.getParticles().setValue(ParticlesMode.ALL);
        o.getMaxFps().setValue(260); // 260 = без ограничения
    }

    private static void restore(GameOptions o) {
        o.getViewDistance().setValue((Integer) saved.get("viewDistance"));
        o.getGraphicsMode().setValue((GraphicsMode) saved.get("graphicsMode"));
        o.getCloudRenderMode().setValue((CloudRenderMode) saved.get("clouds"));
        o.getEntityDistanceScaling().setValue((Double) saved.get("entityDistance"));
        o.getParticles().setValue((ParticlesMode) saved.get("particles"));
        o.getMaxFps().setValue((Integer) saved.get("maxFps"));
    }
}
