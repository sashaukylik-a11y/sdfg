package net.obsidian.obsidian.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.obsidian.obsidian.ObsidianHudText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Рендерит ObsidianHudText поверх HUD (левый верхний угол).
 * Использует DrawContext, который Minecraft уже создал для HUD —
 * это единственный надёжный способ в данной версии MC.
 */
@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void obsidian$renderHudText(DrawContext ctx, RenderTickCounter tickCounter, CallbackInfo ci) {
        String msg = ObsidianHudText.getActiveText();
        if (msg == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null) return;

        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(msg), 4, 4, 0xFFFFFFFF);
    }
}
