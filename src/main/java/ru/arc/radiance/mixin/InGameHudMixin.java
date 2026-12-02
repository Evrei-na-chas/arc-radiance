package ru.arc.radiance.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.arc.radiance.graphics.GpuDetector;
import ru.arc.radiance.graphics.RadianceMode;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void arcRadiance$renderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!RadianceMode.isEnabled()) return;
        var client = net.minecraft.client.MinecraftClient.getInstance();
        String arc = GpuDetector.isIntelArc() ? "Intel Arc" : "GPU";
        context.drawText(client.textRenderer,
                "Radiance | " + arc + ": " + GpuDetector.getGpuName(),
                5, 5, 0x66CCFF, true);
    }
}
